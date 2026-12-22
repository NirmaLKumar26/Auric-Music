package nirmal.auric.music.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

/** How much of the cover dissolves into the page, matching BitChord's release header. */
private const val FADE_FRACTION = 0.42f

/** Title rides up into the dissolve instead of starting under a band of page colour. */
private val TITLE_OVERLAP = 44.dp

/**
 * Edge-to-edge cover that fades into the page colour. Used on album and playlist
 * headers when full-bleed artwork is on.
 */
@Composable
fun FullBleedArtwork(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height - TITLE_OVERLAP.roundToPx()).coerceAtLeast(0)
                layout(placeable.width, height) { placeable.place(0, 0) }
            },
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .size(720)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = 0.08f))
                .artworkBottomFade(),
        )
        overlay()
    }
}

/** Erases the bottom of a cover so the page colour shows through, without a hard line. */
fun Modifier.artworkBottomFade(fraction: Float = FADE_FRACTION): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val stops = 8
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = Array(stops + 1) { index ->
                        val t = index / stops.toFloat()
                        t to Color.Black.copy(alpha = 1f - smootherStep(t))
                    },
                    startY = size.height * (1f - fraction),
                    endY = size.height,
                ),
                blendMode = BlendMode.DstIn,
            )
        }

private fun smootherStep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * x * (x * (x * 6f - 15f) + 10f)
}
