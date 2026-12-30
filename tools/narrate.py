"""
Records the voice of every stock step of the guided practices (#6) and every stock affirmation (#8) with open neural voices:
Silero (Russian) and Kokoro (English), the same voices and settings as Serene's narrator.
Output: app/src/main/assets/voice/<lang>/<hash>.webm, Opus in WebM. The hash must match Voice.key() in
the app: the first 16 hex digits of SHA-1 over the trimmed UTF-8 text. Russian lines with gender marks
{м|ж} are recorded in both forms.

Lines already recorded are skipped; --prune removes recordings whose text is gone.

    python tools/narrate.py [--lang ru|en] [--only "substring"] [--prune]

Needs: torch, kokoro, soundfile, imageio-ffmpeg, omegaconf.
"""
import argparse
import hashlib
import os
import re
import subprocess
import sys
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PRACTICES = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'app', 'puffling', 'domain', 'Practices.kt')
AFFIRMATIONS = os.path.join(os.path.dirname(PRACTICES), 'Affirmations.kt')
OUT = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'voice')

RU_SPEAKER = os.environ.get('VOICE_RU_SPEAKER', 'xenia')
RU_PITCH = os.environ.get('VOICE_RU_PITCH', 'medium')
RU_SEMITONES = float(os.environ.get('VOICE_RU_SEMITONES', '0'))
EN_VOICE = os.environ.get('VOICE_EN_VOICE', 'af_heart')
EN_SPEED = float(os.environ.get('VOICE_EN_SPEED', '0.8'))
TEMPO = float(os.environ.get('VOICE_TEMPO', '0.9'))
BREATH_MS = int(os.environ.get('VOICE_BREATH_MS', '1000'))
BITRATE = '24k'

STRING = r'"((?:[^"\\]|\\.)*)"'
MARK = re.compile(r'\{([^|{}]*)\|([^|{}]*)\}')


def unescape(s):
    return s.encode('utf-8').decode('unicode_escape').encode('latin-1').decode('utf-8')


def lines(lang):
    """Every stock step and affirmation in one language; a Russian line with {м|ж} marks gives both forms."""
    src = open(PRACTICES, encoding='utf-8').read()
    out, seen = [], set()
    pairs = re.findall(r'Step\(' + STRING + r',\s*' + STRING, src)
    pairs += re.findall(STRING + r' to ' + STRING, open(AFFIRMATIONS, encoding='utf-8').read())
    for ru, en in pairs:
        t = unescape(ru if lang == 'ru' else en).strip()
        forms = [MARK.sub(lambda m: m.group(1), t), MARK.sub(lambda m: m.group(2), t)] if lang == 'ru' else [t]
        for f in forms:
            if f and f not in seen:
                seen.add(f)
                out.append(f)
    return out


def key(text):
    return hashlib.sha1(text.strip().encode('utf-8')).hexdigest()[:16]


class Ru:
    def __init__(self):
        import torch
        self.torch = torch
        self.model, _ = torch.hub.load('snakers4/silero-models', 'silero_tts', language='ru', speaker='v4_ru', trust_repo=True)
        self.model.to(torch.device('cuda' if torch.cuda.is_available() else 'cpu'))
        self.rate = 48000

    def __call__(self, text, speaker=RU_SPEAKER):
        # Silero reads SSML: a slower, softer delivery and a breath between sentences.
        body = re.sub(r'([.!?…])\s+', rf'\1 <break time="{BREATH_MS}ms"/> ', escape(text))
        ssml = f'<speak><prosody rate="slow" pitch="{RU_PITCH}">{body}</prosody></speak>'
        audio = self.model.apply_tts(ssml_text=ssml, speaker=speaker, sample_rate=self.rate, put_accent=True, put_yo=True)
        return audio.cpu().numpy(), self.rate


class En:
    def __init__(self):
        from kokoro import KPipeline
        self.pipe = KPipeline(lang_code='a' if EN_VOICE.startswith('a') else 'b')
        self.rate = 24000

    def __call__(self, text, voice=EN_VOICE):
        import numpy as np
        parts = []
        for _, _, audio in self.pipe(text, voice=voice, speed=EN_SPEED, split_pattern=r'(?<=[.!?…])\s+'):
            parts.append(audio.numpy() if hasattr(audio, 'numpy') else audio)
            parts.append(np.zeros(int(self.rate * BREATH_MS / 1000), dtype='float32'))
        return np.concatenate(parts[:-1]) if parts else np.zeros(1, dtype='float32'), self.rate


def voice_filter(rate, semitones):
    """Slow-down and pitch shift without changing each other: resample for pitch, atempo for pace."""
    f = 2 ** (semitones / 12)
    shift = f'asetrate={int(rate * f)},aresample={rate},' if semitones else ''
    tempo = TEMPO / f if semitones else TEMPO
    return f'{shift}atempo={tempo:.4f},loudnorm=I=-19:TP=-1.5:LRA=11'


def escape(t):
    return t.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')


def encode(samples, rate, path, semitones=0.0):
    """Float PCM to mono Opus/WebM, with soft edges so lines never click."""
    import numpy as np
    import soundfile as sf
    import imageio_ffmpeg
    x = np.asarray(samples, dtype='float32')
    fade = min(len(x) // 4, int(rate * 0.015))
    if fade:
        x[:fade] *= np.linspace(0, 1, fade)
        x[-fade:] *= np.linspace(1, 0, fade)
    peak = float(np.max(np.abs(x))) or 1.0
    x = x * min(1.0, 0.89 / peak)
    with tempfile.NamedTemporaryFile(suffix='.wav', delete=False) as tmp:
        sf.write(tmp.name, x, rate)
    try:
        subprocess.run([imageio_ffmpeg.get_ffmpeg_exe(), '-y', '-loglevel', 'error', '-i', tmp.name,
                        '-ac', '1', '-af', voice_filter(rate, semitones), '-ar', '48000', '-c:a', 'libopus', '-b:a', BITRATE, '-application', 'voip', path], check=True)
    finally:
        os.unlink(tmp.name)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--lang', choices=['ru', 'en'], action='append')
    ap.add_argument('--only', help='record only lines containing this text')
    ap.add_argument('--prune', action='store_true', help='delete recordings of lines that no longer exist')
    args = ap.parse_args()
    for lang in args.lang or ['ru', 'en']:
        todo = lines(lang)
        folder = os.path.join(OUT, lang)
        os.makedirs(folder, exist_ok=True)
        if args.prune:
            wanted = {key(t) + '.webm' for t in todo}
            for f in os.listdir(folder):
                if f not in wanted:
                    os.remove(os.path.join(folder, f))
        if args.only:
            todo = [t for t in todo if args.only in t]
        missing = [t for t in todo if not os.path.exists(os.path.join(folder, key(t) + '.webm'))]
        print(f'{lang}: {len(todo)} lines, {len(missing)} to record', flush=True)
        if not missing:
            continue
        engine = Ru() if lang == 'ru' else En()
        for i, t in enumerate(missing, 1):
            try:
                encode(*engine(t), os.path.join(folder, key(t) + '.webm'), RU_SEMITONES if lang == 'ru' else 0.0)
            except Exception as e:  # one odd line must not stop the batch
                print(f'  ! {t[:60]}: {e}', file=sys.stderr, flush=True)
            if i % 25 == 0:
                print(f'  {i}/{len(missing)}', flush=True)


if __name__ == '__main__':
    main()
