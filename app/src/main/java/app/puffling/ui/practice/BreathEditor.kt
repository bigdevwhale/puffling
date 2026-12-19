package app.puffling.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import app.puffling.domain.Element
import app.puffling.domain.Grow
import app.puffling.domain.Kind
import app.puffling.domain.Ph
import app.puffling.domain.Phase
import app.puffling.domain.Practice
import app.puffling.domain.Practices
import app.puffling.domain.fmt1
import app.puffling.domain.tr
import app.puffling.ui.components.Chip
import app.puffling.ui.components.Icon
import app.puffling.ui.components.Icons
import app.puffling.ui.components.Line
import app.puffling.ui.components.Section
import app.puffling.ui.components.Segments
import app.puffling.ui.components.card
import app.puffling.ui.theme.C
import app.puffling.ui.theme.T
import kotlin.math.abs

/**
 * The breathing part of an own practice while it is built: the phases, each in seconds or tied to another phase,
 * and what grows. Ties are kept sound as phases come and go: a phase is tied only to a phase in seconds.
 */
class BreathDraft(pattern: List<Phase>, g: Grow?) {
    val phases = mutableStateListOf<Phase>()
    var what by mutableIntStateOf(Grow.NONE)
    var up by mutableStateOf(true)
    var step by mutableDoubleStateOf(.5)
    var every by mutableIntStateOf(1)
    var limit by mutableDoubleStateOf(0.0)
    var ladder by mutableStateOf(false)
    var rounds by mutableIntStateOf(0)

    init { load(pattern, g) }

    fun load(pattern: List<Phase>, g: Grow?) {
        phases.clear(); phases.addAll(pattern)
        what = g?.takeIf { it.on }?.what ?: Grow.NONE; up = (g?.step ?: 1.0) >= 0; step = abs(g?.step ?: 0.0).takeIf { it > 0 } ?: .5
        every = g?.every ?: 1; limit = g?.limit ?: 0.0; ladder = g?.ladder ?: false; rounds = g?.rounds ?: 0
    }

    val grow: Grow? get() = Grow(what, if (up) step else -step, every, limit, ladder && limit > 0, rounds).takeIf { it.on || rounds > 0 }

    fun practice(name: String, el: Element, minutes: Int) = Practice("draft", name, name, Kind.BREATH, el, "", "", minutes, phases.toList(), grow)

    /** Seconds of each phase in the first round. */
    fun now(): List<Double> = practice("", Element.AIR, 5).lens(0)

    /** Phases a phase can be tied to: those in seconds, other than itself. */
    fun anchors(i: Int) = phases.indices.filter { it != i && !phases[it].tied }

    fun tie(i: Int, ref: Int) {
        val secs = now()
        // whoever was tied to this phase keeps its length in seconds
        for (j in phases.indices) if (phases[j].ref == i) phases[j] = phases[j].copy(ref = -1, secs = secs[j])
        phases[i] = phases[i].copy(ref = ref, k = (Math.round(secs[i] / secs[ref] * 2) / 2.0).coerceIn(.5, 20.0))
        if (what == i) what = Grow.NONE
    }

    fun untie(i: Int) { phases[i] = phases[i].copy(ref = -1, secs = now()[i]) }

    fun remove(i: Int) {
        if (phases.size <= 1) return
        val secs = now()
        for (j in phases.indices) if (phases[j].ref == i) phases[j] = phases[j].copy(ref = -1, secs = secs[j])
        phases.removeAt(i)
        for (j in phases.indices) if (phases[j].ref > i) phases[j] = phases[j].copy(ref = phases[j].ref - 1)
        if (what == i) what = Grow.NONE else if (what > i) what--
    }

    /** A short name for phase [i], told apart from its namesakes by number. */
    fun name(i: Int): String { val p = phases[i].ph; val l = p.full.lowercase(); return if (phases.count { it.ph == p } > 1) "$l ${phases.take(i + 1).count { it.ph == p }}" else l }
}

/** A starting point for an own breathing practice. */
private class Template(val ru: String, val en: String, val code: String, val el: Element = Element.AIR) {
    val label get() = tr(ru, en)
}

private fun templates(max: Int) = listOf(
    Template("Свои секунды", "Plain seconds", "i4,h2,o6"),
    Template("Выдох вдвое длиннее", "Out twice the in", "i4,h4,o2@0"),
    Template("Растущий круг", "A growing round", "i3,o2@0;ga;s0.5;n2;m6"),
    Template("Растёт одна фаза", "One phase grows", "i4,h1@0,o6;g0;s0.5;n2;m8"),
    Template("Лестница", "A ladder", "i4,h1@0,o1@0,e1@0;g0;s1;n2;m8;l"),
    Template("Таблица CO₂", "CO₂ table", Practices.table("co2", max).let { Practices.code(it.pattern, it.grow) }, Element.DEEP),
    Template("Таблица O₂", "O₂ table", Practices.table("o2", max).let { Practices.code(it.pattern, it.grow) }, Element.DEEP),
)

/** Building a breathing practice: templates, the phases, how it grows, how long, and how it will go. */
@Composable
fun BreathEditor(dr: BreathDraft, fresh: Boolean, max: Int, el: Element, minutes: Int, onEl: (Element) -> Unit, onMinutes: (Int) -> Unit) {
    // a starting point: a new practice starts from one, an older one can be swapped for one (nothing is kept until saved)
    Section(if (fresh) tr("С чего начать", "Start from") else tr("Заменить шаблоном", "Swap for a template"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        templates(max).forEach { t -> Chip(t.label, false) { val g = Practices.parseGrow(t.code); dr.load(Practices.parse(t.code), g); onEl(t.el) } }
    }

    Section(tr("Один круг дыхания", "One round of breath"))
    val now = dr.now()
    dr.phases.forEachIndexed { i, ph ->
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).card(14.dp).padding(horizontal = 10.dp, vertical = 8.dp)) {
            val anchors = dr.anchors(i)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Pick(ph.ph.full, phColor(ph.ph), listOf(Ph.IN, Ph.HOLD, Ph.OUT, Ph.EMPTY, Ph.TOP, Ph.FREE).map { it.full to phColor(it) }) { dr.phases[i] = ph.copy(ph = listOf(Ph.IN, Ph.HOLD, Ph.OUT, Ph.EMPTY, Ph.TOP, Ph.FREE)[it]) }
                Spacer(Modifier.weight(1f))
                // seconds, or a share of another phase: «2 × in» keeps the ratio as that phase changes
                if (anchors.isNotEmpty()) Segments(listOf(tr("сек", "sec"), "×"), if (ph.tied) 1 else 0, Modifier.width(96.dp)) {
                    if (it == 1 && !ph.tied) dr.tie(i, anchors.firstOrNull { a -> dr.phases[a].ph == Ph.IN } ?: anchors[0]) else if (it == 0 && ph.tied) dr.untie(i) }
                Box(Modifier.size(32.dp).clip(CircleShape).clickable { dr.remove(i) }, contentAlignment = Alignment.Center) { Icon(Icons.CLOSE, C.mute, 16.dp) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (ph.tied) {
                    Stepper(ph.k, { dr.phases[i] = ph.copy(k = it.coerceIn(.5, 20.0)) })
                    Text(" × ", style = T.body)
                    val a = dr.anchors(i)
                    Pick(dr.name(ph.ref), phColor(dr.phases[ph.ref].ph), a.map { dr.name(it) to phColor(dr.phases[it].ph) }) { dr.phases[i] = ph.copy(ref = a[it]) }
                    Spacer(Modifier.weight(1f))
                    Text(tr("= ${fmt1(now[i])} с", "= ${fmt1(now[i])} s"), style = T.small)
                } else {
                    Stepper(ph.secs, { dr.phases[i] = ph.copy(secs = it.coerceIn(.5, 600.0)) }, step = secsStep(ph.secs))
                    Text(tr(" с", " s"), style = T.small)
                    Spacer(Modifier.weight(1f))
                    val tiedHere = dr.phases.indices.filter { dr.phases[it].ref == i }
                    if (tiedHere.size == 1) Text(tr("ведёт: ", "leads: ") + dr.name(tiedHere[0]), style = T.tiny)
                    else if (tiedHere.size > 1) Text(tr("ведёт ", "leads ") + app.puffling.domain.count(tiedHere.size, "фазу", "фазы", "фаз", "phase", "phases"), style = T.tiny)
                }
            }
        }
    }
    Text(tr("+ фаза", "+ phase"), style = T.smallB.copy(color = C.acc), modifier = Modifier.clickable { dr.phases += Phase(Ph.OUT, 4.0) }.padding(vertical = 6.dp))

    Section(tr("Рост", "Growth"))
    val leaders = dr.phases.indices.filter { !dr.phases[it].tied }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Chip(tr("не растёт", "stays"), dr.what == Grow.NONE) { dr.what = Grow.NONE }
        Chip(tr("весь круг", "the whole round"), dr.what == Grow.WHOLE) { dr.what = Grow.WHOLE }
        leaders.forEach { i -> Chip(dr.name(i), dr.what == i, color = phColor(dr.phases[i].ph)) { dr.what = i } }
    }
    if (dr.what != Grow.NONE) {
        val lead = if (dr.what >= 0) dr.what else leaders.firstOrNull() ?: 0
        val start = dr.phases.getOrNull(lead)?.secs ?: 4.0
        Text(if (dr.what == Grow.WHOLE) tr("Все фазы растут в той же пропорции; шаг и предел – для фазы «${dr.name(lead)}».", "All phases grow in proportion; the step and the limit are for «${dr.name(lead)}».")
            else tr("Растёт «${dr.name(lead)}»; фазы, привязанные к этой фазе, растут вместе с ней, остальные стоят.", "«${dr.name(lead)}» grows; phases tied to it grow along, the others stay."),
            style = T.small, modifier = Modifier.padding(top = 8.dp))
        LabeledRow(tr("Как", "How")) { Segments(listOf(tr("длиннее", "longer"), tr("короче", "shorter")), if (dr.up) 0 else 1, Modifier.width(200.dp)) {
            // a limit that now lies behind the start turns round with the direction
            dr.up = it == 0; if (dr.limit > 0 && (dr.limit - start) * (if (dr.up) 1 else -1) <= 0) dr.limit = (if (dr.up) start * 2 else start / 2).coerceIn(.5, 600.0) } }
        LabeledRow(tr("Шаг", "Step")) { Stepper(dr.step, { dr.step = it.coerceIn(.5, 60.0) }, step = if (start >= 20) 5.0 else .5); Text(tr(" с", " s"), style = T.small) }
        LabeledRow(tr("Каждые", "Every")) { Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf(1, 2, 3, 5, 10).forEach { n -> Chip("$n", dr.every == n) { dr.every = n } } }; Text(tr("  кругов", "  rounds"), style = T.small) }
        LabeledRow(tr("До", "Up to")) {
            Chip(tr("без предела", "no limit"), dr.limit <= 0) { dr.limit = 0.0 }
            Spacer(Modifier.width(8.dp))
            if (dr.limit > 0) { Stepper(dr.limit, { dr.limit = it.coerceIn(.5, 600.0) }, step = secsStep(dr.limit)); Text(tr(" с", " s"), style = T.small) }
            else Chip(tr("задать", "set one"), false) { dr.limit = (if (dr.up) start * 2 else start / 2).coerceIn(.5, 600.0) }
        }
        if (dr.limit > 0 && (dr.limit - start) * (if (dr.up) 1 else -1) <= 0)
            Text(tr("Предел должен быть ${if (dr.up) "больше" else "меньше"} начальных ${fmt1(start)} с – пока его нет.", "The limit must be ${if (dr.up) "above" else "below"} the starting ${fmt1(start)} s – for now there is none."), style = T.small.copy(color = C.bad))
        if (dr.limit > 0) Row(Modifier.padding(top = 4.dp).clickable { dr.ladder = !dr.ladder }, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp).clip(CircleShape).background(if (dr.ladder) C.acc else C.track), contentAlignment = Alignment.Center) { if (dr.ladder) Icon(Icons.CHECK, Color.White, 13.dp) }
            Text(tr("  Лестница: дойдя до предела, обратно", "  A ladder: at the limit, back again"), style = T.body) }
    }

    Section(tr("Сколько кругов", "How many rounds"))
    FlowChips(listOf("0" to tr("по минутам", "by the minutes")) + listOf(3, 5, 8, 10, 12, 15, 20, 30).map { "$it" to "$it" }, "${dr.rounds}") { dr.rounds = it.toInt() }
    val prev = dr.practice("", el, minutes)
    if (prev.rounds0 == 0) MinutesRow(minutes, onMinutes)
    else if (dr.rounds == 0) Text(tr("Лестница кончается сама, вернувшись назад: ${prev.rounds0} кругов.", "The ladder ends by itself, back where it began: ${prev.rounds0} rounds."), style = T.small, modifier = Modifier.padding(top = 6.dp))

    // what it will be like, round by round
    val sch = prev.schedule
    if (sch.isNotEmpty()) {
        Section(tr("Как пойдёт", "How it will go"))
        if (sch.map { it.sum() }.distinct().size > 1) Line(sch.mapIndexed { i, l -> (i + 1).toDouble() to l.sum() }, h = 90.dp, dots = sch.size <= 30)
        val total = prev.secsFor(minutes)
        Text(tr("Круг ${prev.shape} с · ${fmt1(prev.bpm)} вдохов в минуту в среднем · ", "A round of ${prev.shape} s · ${fmt1(prev.bpm)} breaths a minute on average · ") +
            (if (prev.rounds0 > 0) tr("${prev.rounds0} кругов, ~${Math.round(total / 60)} мин", "${prev.rounds0} rounds, ~${Math.round(total / 60)} min") else tr("$minutes мин", "$minutes min")),
            style = T.small, modifier = Modifier.padding(top = 6.dp))
    }
}

/** A coloured pill that opens a short list to choose from. */
@Composable
private fun Pick(text: String, color: Color, items: List<Pair<String, Color>>, onPick: (Int) -> Unit) {
    var open by androidx.compose.runtime.remember { mutableStateOf(false) }
    Box {
        Row(Modifier.clip(RoundedCornerShape(50)).background(color).clickable { open = true }.padding(start = 13.dp, end = 9.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = T.smallB.copy(color = Color.White), maxLines = 1)
            Text("  ▾", style = T.smallB.copy(color = Color.White.copy(alpha = .8f)))
        }
        androidx.compose.material3.DropdownMenu(open, { open = false }, containerColor = C.card) {
            items.forEachIndexed { k, (l, c) ->
                androidx.compose.material3.DropdownMenuItem({ Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(c)); Text("  $l", style = T.body) } }, { open = false; onPick(k) })
            }
        }
    }
}
