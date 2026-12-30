package app.puffling.work

import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.puffling.domain.Kind
import app.puffling.domain.Ph
import app.puffling.domain.Phase
import app.puffling.domain.Practice
import app.puffling.domain.WhPhase
import app.puffling.domain.WimHofEngine
import app.puffling.domain.WimHofLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos

/** What a session is to play: the practice and its options. */
data class Plan(
    val p: Practice, val minutes: Int, val rounds: Int, val breaths: Int,
    val sound: String, val bellKind: String, val volume: Float, val cues: Boolean, val haptics: Boolean,
    val belly: Boolean, val course: String = "", val before: Int = 0, val bell: Long = 0,
    val cycles: Int = 0,             // a fixed number of breaths instead of minutes (the bell: three)
    val level: WimHofLevel? = null, val inhale: Double = WimHofEngine.DEFAULT_INHALE, val exhale: Double = WimHofEngine.DEFAULT_EXHALE,
    val voice: Boolean = false,      // guided steps and affirmations read aloud (#6, #8)
    val cards: List<app.puffling.domain.Aff> = emptyList(), // AFFIRM: the phrases of this session
    val auto: Int = 0,               // AFFIRM: seconds a phrase stays before the next, 0 = by hand
)

/**
 * The clock of a session and everything that follows from it: the breath phase, the step, the bells.
 * It lives outside the screens, so it keeps time (and rings) with the screen off; a foreground
 * service keeps the app awake meanwhile.
 */
object Player {
    var plan by mutableStateOf<Plan?>(null); private set
    /** Seconds of practice so far (pauses not counted). */
    var t by mutableFloatStateOf(0f); private set
    var paused by mutableStateOf(false)
    var done by mutableStateOf(false); private set

    // breath
    var phase by mutableStateOf<Phase?>(null); private set
    var phaseLeft by mutableFloatStateOf(0f); private set
    /** The whole of the current phase, seconds (it changes as the pattern grows). */
    var phaseLen by mutableFloatStateOf(0f); private set
    /** How full the lungs are, 0..1: what the pet's body follows. */
    var lungs by mutableFloatStateOf(0f); private set
    var cycles by mutableIntStateOf(0); private set

    // Wim Hof: the engine from SwissZen; [frame] ticks so the screen redraws with it
    var wh: WimHofEngine? = null; private set
    var frame by mutableIntStateOf(0); private set
    val holds = mutableStateListOf<Int>()
    val round get() = (wh?.round ?: 1) - 1
    val holdT get() = if (wh?.phase == WhPhase.HOLD) wh!!.t.toFloat() else 0f

    // steps and cards
    var step by mutableIntStateOf(0); private set
    var stepT by mutableFloatStateOf(0f); private set
    val notes = mutableStateListOf<String>()
    /** Phrases said aloud this session. */
    val saidTexts = mutableStateListOf<String>()
    val said get() = saidTexts.size
    var card by mutableIntStateOf(0); private set
    /** Seconds this phrase has been up, and seconds since the voice fell silent. */
    var cardT by mutableFloatStateOf(0f); private set
    private var quietT = 0f
    val noted = HashMap<String, Int>()
    var notedN by mutableIntStateOf(0)

    var ending by mutableLongStateOf(0L)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var amb: Ambience? = null
    private var app: Context? = null
    private var cycleStart = 0f
    private var phaseIdx = 0
    private var phaseStart = 0f
    private var lastBell = 0
    private var targetRung = false

    fun start(ctx: Context, pl: Plan) {
        stop(ctx)
        app = ctx.applicationContext
        plan = pl; t = 0f; paused = false; done = false
        phase = null; phaseLeft = 0f; lungs = 0f; cycles = 0; cycleStart = 0f; phaseIdx = -1; phaseStart = 0f
        holds.clear(); wh = if (pl.p.kind == Kind.WIMHOF) WimHofEngine(pl.level ?: WimHofLevel.BEGINNER, pl.rounds, pl.inhale, pl.exhale) else null
        step = 0; stepT = 0f; notes.clear(); saidTexts.clear(); card = 0; cardT = 0f; quietT = 0f; noted.clear(); notedN = 0; lastBell = 0; targetRung = false
        lens = if (pl.p.kind == Kind.BREATH) pl.p.lens(0) else emptyList(); cut = null; warned = false
        Synth.warm(); if (pl.cues && pl.p.kind == Kind.BREATH) Thread {
            // every breath sound the session will need, made before it is
            pl.p.scheduleFor(pl.minutes).take(if (pl.cycles > 0) pl.cycles else 2000).flatMap { l -> pl.p.pattern.indices.filter { pl.p.pattern[it].ph.breathes }.map { pl.p.pattern[it].ph to l[it] } }.distinct()
                .forEach { (ph, secs) -> runCatching { Synth.breath(ph != Ph.OUT, secs) } } }.start()
        amb = Ambience(pl.sound).apply { volume = pl.volume * .55f; start() }
        if (pl.belly) BreathSensor.start(ctx)
        val k = pl.p.kind
        if (k == Kind.SIT || k == Kind.GUIDED) Synth.ring(pl.bellKind, pl.volume)
        if (pl.voice && (k == Kind.GUIDED || k == Kind.AFFIRM)) {
            Voice.warm(ctx)
            say(pl, if (k == Kind.AFFIRM) 900 else 2500)
        }
        if (k != Kind.AFFIRM) SessionService.start(ctx, pl.p.name)
        var last = SystemClock.elapsedRealtime()
        var hushed = false
        job = scope.launch {
            while (!done) {
                delay(33)
                val now = SystemClock.elapsedRealtime(); val dt = (now - last) / 1000f; last = now
                if (paused) { if (!hushed) { hushed = true; Voice.stop() }; continue }
                hushed = false
                t += dt
                tick(dt)
                amb?.breath = if (plan?.p?.kind == Kind.BREATH || plan?.p?.kind == Kind.WIMHOF) lungs else -1f
            }
        }
    }

    private fun tick(dt: Float) {
        val pl = plan ?: return
        when (pl.p.kind) {
            Kind.BREATH -> breathTick(pl)
            Kind.WIMHOF -> wimTick(pl, dt)
            Kind.SIT -> {
                if (pl.belly) lungs = BreathSensor.level
                else lungs = (.5f - .5f * cos(2 * PI.toFloat() * t / 11f))
                val left = pl.minutes * 60 - t
                if (pl.p.bell > 0) { val n = (t / (pl.p.bell * 60)).toInt(); if (n > lastBell && left > 20) { lastBell = n; Synth.ring(pl.bellKind, pl.volume * .7f) } }
                if (left <= 0) finish(true)
            }
            Kind.GUIDED -> {
                stepT += dt
                lungs = if (pl.belly) BreathSensor.level else (.5f - .5f * cos(2 * PI.toFloat() * t / 10f))
                val st = pl.p.steps.getOrNull(step)
                if (st == null) finish(true) else if (stepT >= st.secs && !(pl.voice && stepT < st.secs + 60 && Voice.busy)) next() // the voice finishes its step
            }
            Kind.AFFIRM -> {
                lungs = .5f - .5f * cos(2 * PI.toFloat() * t / 8f)
                if (pl.auto > 0) {
                    cardT += dt
                    quietT = if (pl.voice && cardT < pl.auto + 60 && Voice.busy) 0f else quietT + dt
                    // after the voice there is time to repeat the phrase
                    if (cardT >= pl.auto && (!pl.voice || quietT >= REPEAT)) sayCard()
                }
            }
        }
    }

    /** The phases' seconds in this round: the pattern grows from round to round. */
    var lens by mutableStateOf<List<Double>>(emptyList()); private set
    /** A hold let go early: the phase ends now, at this length. */
    private var cut: Float? = null
    /** The rest before a hold has said «get ready». */
    private var warned = false
    /** Seconds before a hold that the rest says «get ready». */
    const val WARN = 10f

    private fun breathTick(pl: Plan) {
        val pat = pl.p.pattern; if (pat.isEmpty()) return
        fun len(i: Int): Float = if (i == phaseIdx && cut != null) cut!! else lens.getOrElse(i) { pat[i].secs }.toFloat()
        if (phaseIdx < 0) { phaseIdx = 0; phaseStart = 0f; curLen = len(0); enter(pl, pat[0]) }
        while (t - phaseStart >= len(phaseIdx)) {
            val was = len(phaseIdx)
            phaseStart += was
            // a long hold held through counts as a hold: the pet dives, the pufferfish is glad
            if ((pat[phaseIdx].ph == Ph.HOLD || pat[phaseIdx].ph == Ph.EMPTY) && was >= HOLD_COUNTS) holds += was.toInt()
            cut = null; warned = false
            phaseIdx++
            if (phaseIdx >= pat.size) {
                phaseIdx = 0; cycles++
                if (if (pl.cycles > 0) cycles >= pl.cycles else t >= pl.minutes * 60f) { finish(true); return }
                lens = pl.p.lens(cycles)
            }
            curLen = len(phaseIdx); enter(pl, pat[phaseIdx])
        }
        val ph = pat[phaseIdx]; val l = len(phaseIdx); val f = ((t - phaseStart) / l).coerceIn(0f, 1f)
        phaseLeft = l - (t - phaseStart)
        phaseLen = l
        // the rest is nearly over: a soft bell and a word, so the hold does not come as a surprise
        if (ph.ph == Ph.FREE && !warned && phaseLeft <= WARN && l > WARN * 2 && holdAhead() != null) {
            warned = true; if (pl.cues) Synth.ring("chime", pl.volume * .6f); if (pl.haptics) buzz(40) }
        val ease = .5f - .5f * cos(PI.toFloat() * f)
        val topNext = pat.getOrNull(phaseIdx + 1)?.ph == Ph.TOP
        lungs = when (ph.ph) {
            Ph.IN -> (if (topNext) .82f else 1f) * ease
            Ph.TOP -> .82f + .18f * ease
            Ph.HOLD -> 1f
            Ph.OUT -> 1f - ease
            Ph.EMPTY -> 0f
            // rest: easy breathing at its own pace, around half full, settling out before the breath in
            Ph.FREE -> { val el = t - phaseStart; (.3f - .2f * cos(2 * PI.toFloat() * el / 5f)) * (if (phaseLeft < 1.5f) (phaseLeft / 1.5f).coerceIn(0f, 1f) else 1f) }
        }
    }

    /** The hold that comes after this rest, in this round: its index, or null. */
    fun holdAhead(): Int? {
        val pat = plan?.p?.pattern ?: return null
        for (i in phaseIdx + 1 until pat.size) when (pat[i].ph) { Ph.HOLD, Ph.EMPTY -> return i; Ph.FREE -> return null; else -> {} }
        return null
    }
    /** Seconds the hold ahead will last. */
    fun holdAheadLen(): Float = holdAhead()?.let { lens.getOrElse(it) { 0.0 }.toFloat() } ?: 0f
    /** Whether the rest has said «get ready». */
    val ready get() = warned

    /** «Breathe in» during a hold: it ends now and is counted as held; the round goes on. */
    fun breatheNow() {
        val pl = plan ?: return; val ph = phase ?: return
        if (done || paused || pl.p.kind != Kind.BREATH || (ph.ph != Ph.HOLD && ph.ph != Ph.EMPTY)) return
        cut = (t - phaseStart).coerceAtLeast(.1f)
    }

    private var curLen = 4f
    /** Holds this long or longer are kept with the session, as Wim Hof's are. */
    const val HOLD_COUNTS = 30f
    private fun enter(pl: Plan, ph: Phase) {
        phase = ph
        if (pl.cues) when (ph.ph) {
            Ph.IN, Ph.TOP, Ph.OUT -> Synth.play(Synth.breath(ph.ph != Ph.OUT, curLen.toDouble()), pl.volume)
            Ph.FREE -> Synth.ring("chime", pl.volume * .4f)
            else -> Synth.play(Synth.cue('h'), pl.volume * .5f)
        }
        if (pl.haptics) buzz(if (ph.ph == Ph.HOLD || ph.ph == Ph.EMPTY || ph.ph == Ph.FREE) 12 else 25)
    }

    private fun wimTick(pl: Plan, dt: Float) {
        val e = wh ?: return
        for (ph in e.tick(dt.toDouble())) {
            if (pl.cues) when (ph) {
                WhPhase.IN -> Synth.play(Synth.breath(true, e.inhale), pl.volume)
                WhPhase.OUT -> Synth.play(Synth.breath(false, e.exhale), pl.volume)
                WhPhase.LAST_IN, WhPhase.REC_IN -> Synth.play(Synth.breath(true, WimHofEngine.LAST_IN), pl.volume)
                WhPhase.LAST_OUT -> Synth.play(Synth.breath(false, WimHofEngine.LAST_OUT), pl.volume)
                WhPhase.REC_OUT -> Synth.play(Synth.breath(false, WimHofEngine.REC_OUT), pl.volume)
                WhPhase.HOLD -> Synth.ring("chime", pl.volume * .6f)
                else -> {}
            }
            if (pl.haptics && ph != WhPhase.IN && ph != WhPhase.OUT) buzz(30)
            if (ph == WhPhase.HOLD) targetRung = false
            if (ph == WhPhase.DONE) { finish(true); return }
        }
        // the hold reached its target: the bell says so, to hold with eyes closed (rings even with breath sounds off)
        if (e.phase == WhPhase.HOLD && !targetRung && e.t >= e.holdTarget) {
            targetRung = true
            Synth.ring(pl.bellKind, pl.volume * .8f)
            if (pl.haptics) buzz(60)
        }
        lungs = e.lungs(); frame++
    }

    /** «Breathe in»: the hold ends, the recovery breath follows. */
    fun endHold() {
        val e = wh ?: return
        val held = e.t
        if (e.breatheIn()) { holds += held.toInt(); frame++; plan?.let { if (it.cues) Synth.play(Synth.breath(true, WimHofEngine.REC_IN), it.volume); if (it.haptics) buzz(30) } }
    }

    private const val REPEAT = 4f

    /** Turns to phrase [i], forward or back; past the last one the session ends. */
    fun toCard(i: Int) {
        val pl = plan ?: return
        if (done || i == card || i < 0) return
        Voice.stop()
        if (i >= pl.cards.size) { finish(true); return }
        card = i; cardT = 0f; quietT = 0f
        say(pl, 500)
    }

    /** The phrase was said: it counts once, and the next one comes. */
    fun sayCard() {
        val a = plan?.cards?.getOrNull(card) ?: return
        if (a.text !in saidTexts) saidTexts += a.text
        toCard(card + 1)
    }

    /** Reads the current phrase again. */
    fun repeatCard() { val pl = plan ?: return; if (!done) { quietT = 0f; say(pl, 0) } }

    /** The next step of a guided practice (by the clock or a tap). */
    fun next() {
        val pl = plan ?: return
        step++; stepT = 0f
        if (step >= pl.p.steps.size) finish(true) else { Synth.ring("chime", pl.volume * .35f); if (pl.haptics) buzz(15); say(pl, 1200) }
    }

    /** Reads the step aloud after the bell has sounded, if the voice is on. */
    private fun say(pl: Plan, after: Long) {
        if (!pl.voice) return
        val text = (if (pl.p.kind == Kind.AFFIRM) pl.cards.getOrNull(card)?.text else pl.p.steps.getOrNull(step)?.text) ?: return
        val ctx = app ?: return
        val at = step; val on = card
        scope.launch { delay(after); if (plan === pl && step == at && card == on && !done && !paused) Voice.say(ctx, text, pl.volume) }
    }

    fun note(k: String) { noted[k] = (noted[k] ?: 0) + 1; notedN++ }

    /** Ends the session: [natural] when it ran its course, false when ended early. */
    fun finish(natural: Boolean) {
        if (done) return
        done = true
        val pl = plan
        if (pl != null && natural && pl.p.kind != Kind.AFFIRM) Synth.ring(pl.bellKind, pl.volume)
        amb?.stop(); amb = null
        job?.cancel()
        app?.let { SessionService.stop(it) }
        if (pl?.belly == true) BreathSensor.stop()
        Voice.stop()
        ending = System.currentTimeMillis()
    }

    /** Forgets the session (after it was saved or thrown away). */
    fun stop(ctx: Context) {
        job?.cancel(); amb?.stop(); amb = null
        if (plan != null) SessionService.stop(ctx)
        BreathSensor.stop(); Voice.stop()
        plan = null; done = false
    }

    fun setVolume(v: Float) { amb?.volume = v * .55f; plan = plan?.copy(volume = v) }

    private fun buzz(ms: Long) {
        val v = app?.getSystemService(Vibrator::class.java) ?: return
        runCatching { v.vibrate(VibrationEffect.createOneShot(ms, 60)) }
    }
}
