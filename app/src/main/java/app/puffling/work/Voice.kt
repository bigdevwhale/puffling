package app.puffling.work

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import app.puffling.domain.Lang
import java.security.MessageDigest
import java.util.Locale

/**
 * The voice of guided practices (#6). Every stock step was recorded ahead of time by a calm neural voice
 * (tools/narrate.py) into assets/voice/<lang>/<hash>.webm, the hash taken from the exact text. A step with no
 * recording – the user's own words, or a line edited since – is read by the phone's own voice.
 */
object Voice {
    private var player: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val index = HashMap<String, Set<String>>()

    private fun lang() = if (Lang.ru) "ru" else "en"

    private fun has(ctx: Context, name: String): Boolean = synchronized(index) {
        index.getOrPut(lang()) { runCatching { ctx.assets.list("voice/${lang()}")?.toSet() }.getOrNull().orEmpty() }
    }.contains(name)

    /** Something is being said. */
    val busy: Boolean get() = player != null || runCatching { tts?.isSpeaking == true }.getOrDefault(false)

    /** Wakes the phone's voice early, so a step of one's own isn't read late. */
    fun warm(ctx: Context) {
        if (tts != null) return
        tts = TextToSpeech(ctx.applicationContext) { ok ->
            ttsReady = ok == TextToSpeech.SUCCESS
            if (ttsReady) tts?.let { t ->
                t.language = if (Lang.ru) Locale("ru", "RU") else Locale.UK
                t.setSpeechRate(.85f)
            }
        }
    }

    fun say(ctx: Context, text: String, volume: Float) {
        stop()
        val name = key(text) + ".webm"
        if (has(ctx, name)) {
            val fd = runCatching { ctx.assets.openFd("voice/${lang()}/$name") }.getOrNull()
            if (fd != null && play(volume) { it.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length); fd.close() }) return
        }
        phone(ctx, text, volume)
    }

    private fun play(volume: Float, source: (MediaPlayer) -> Unit): Boolean {
        val mp = MediaPlayer()
        val ok = runCatching {
            mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            source(mp)
            mp.prepare()
            val v = (.35f + volume * .65f).coerceIn(0f, 1f)
            mp.setVolume(v, v)
            mp.setOnCompletionListener { runCatching { it.release() }; if (player === it) player = null }
            mp.setOnErrorListener { m, _, _ -> runCatching { m.release() }; if (player === m) player = null; true }
            mp.start()
        }.isSuccess
        if (ok) player = mp else runCatching { mp.release() }
        return ok
    }

    private fun phone(ctx: Context, text: String, volume: Float) {
        warm(ctx)
        if (!ttsReady) return
        val b = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, (.35f + volume * .65f).coerceIn(0f, 1f)) }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, b, "step")
    }

    fun stop() {
        player?.let { runCatching { it.stop(); it.release() } }
        player = null
        tts?.stop()
    }

    /** Must match tools/narrate.py: the first 16 hex digits of SHA-1 over the trimmed UTF-8 text. */
    fun key(text: String): String =
        MessageDigest.getInstance("SHA-1").digest(text.trim().toByteArray()).joinToString("") { "%02x".format(it) }.take(16)
}
