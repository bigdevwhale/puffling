package app.puffling.ui.practice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.puffling.domain.Element
import app.puffling.domain.Practice
import app.puffling.ui.art.Art
import app.puffling.ui.components.Icon
import app.puffling.ui.theme.C

/**
 * The pictures beyond the pets: an emblem for every practice («prac_<id>», own ones share «prac_own»), a banner for
 * every course («course_<id>»), a quiet backdrop for every family («bg_<family>») and a few spot pictures («spot_<name>»).
 * Any of them may be missing: the screens then fall back to the plain icons they had.
 */
object Pics {
    fun practice(ctx: android.content.Context, p: Practice): ImageBitmap? = Art.get(ctx, "prac_" + (if (p.own) "own" else p.id))
    fun course(ctx: android.content.Context, id: String): ImageBitmap? = Art.get(ctx, "course_$id")
    fun backdrop(ctx: android.content.Context, el: Element): ImageBitmap? = Art.get(ctx, "bg_${el.id}")
    fun spot(ctx: android.content.Context, name: String): ImageBitmap? = Art.get(ctx, "spot_$name")
}

/** A picture drawn as it is: pixel art kept crisp. */
@Composable
fun Pic(img: ImageBitmap, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Fit, alpha: Float = 1f) =
    Image(img, null, modifier, contentScale = scale, alpha = alpha, filterQuality = FilterQuality.Low)

/** A practice's emblem on a soft tile of its family's colour; its kind's icon if there is no emblem. */
@Composable
fun Emblem(p: Practice, size: Dp, modifier: Modifier = Modifier, tile: Boolean = true) {
    val ctx = LocalContext.current
    val col = Color(p.el.color)
    val img = Pics.practice(ctx, p)
    Box(modifier.size(size).then(if (tile) Modifier.clip(RoundedCornerShape(size * .28f)).background(col.copy(alpha = if (C.dark) .22f else .14f)) else Modifier),
        contentAlignment = Alignment.Center) {
        if (img != null) Pic(img, Modifier.fillMaxSize().padding(if (tile) size * .1f else 0.dp))
        else Icon(kindIcon(p.kind), col, size * .5f)
    }
}

/** A page's picture: a spot illustration on a soft band of [color]. Nothing if the picture is missing. */
@Composable
fun SpotHeader(name: String, color: Color, modifier: Modifier = Modifier) {
    val img = Pics.spot(LocalContext.current, name) ?: return
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(color.copy(alpha = .28f), color.copy(alpha = .06f)))).padding(vertical = 14.dp),
        contentAlignment = Alignment.Center) { Pic(img, Modifier.size(112.dp)) }
}
