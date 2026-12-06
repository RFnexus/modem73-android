package app.modem73.ui.status

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class WaterfallSpec(
    val minHz: Int = 0,
    val maxHz: Int = 3000,
    val centerHz: Int = 1500,
    val bandwidthHz: Int = 2400
)

private fun waterfallImage(rows: List<FloatArray>, palette: List<Color>): ImageBitmap? {
    if (rows.isEmpty() || palette.isEmpty()) return null
    val bins = rows.first().size
    val argb = IntArray(palette.size) { palette[it].toArgb() }
    val px = IntArray(bins * rows.size)
    rows.forEachIndexed { r, row ->
        val base = r * bins
        for (b in 0 until minOf(bins, row.size)) {
            val v = row[b].coerceIn(0f, 0.999f)
            px[base + b] = argb[(v * argb.size).toInt()]
        }
    }
    return Bitmap.createBitmap(px, bins, rows.size, Bitmap.Config.ARGB_8888).asImageBitmap()
}

@Composable
fun Waterfall(
    rows: List<FloatArray>,
    palette: List<Color>,
    spec: WaterfallSpec,
    markerColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp
) {
    val image = remember(rows, palette) { waterfallImage(rows, palette) }
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val img = image ?: return@Canvas
            drawImage(
                image = img,
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.None
            )
            val span = (spec.maxHz - spec.minHz).toFloat()
            fun xOf(hz: Int) = (hz - spec.minHz) / span * size.width
            val lo = spec.centerHz - spec.bandwidthHz / 2
            val hi = spec.centerHz + spec.bandwidthHz / 2
            drawLine(markerColor, Offset(xOf(lo), 0f), Offset(xOf(lo), size.height), strokeWidth = 2f)
            drawLine(markerColor, Offset(xOf(hi), 0f), Offset(xOf(hi), size.height), strokeWidth = 2f)
            drawLine(markerColor.copy(alpha = 0.6f), Offset(xOf(spec.centerHz), 0f), Offset(xOf(spec.centerHz), size.height), strokeWidth = 1f)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        ) {
            val ticks = 6
            for (i in 0..ticks) {
                val hz = spec.minHz + ((spec.maxHz - spec.minHz) * i / ticks.toFloat()).roundToInt()
                Text(
                    text = if (hz >= 1000) String.format("%.1fk", hz / 1000f) else "$hz",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
