package com.onlysex.app.games.intimatesignals

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale

internal enum class SignalGlyph { HEART, CHECK, DOWN, UP, CHANGE, TALK, PAUSE, STOP, SUN, PULSE, BACK, NEXT, SETTINGS, SHIELD }

@Composable
internal fun SignalIcon(glyph: SignalGlyph, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            fun line(vararg points: Pair<Float, Float>) {
                val path = Path().apply {
                    moveTo(points.first().first, points.first().second)
                    points.drop(1).forEach { lineTo(it.first, it.second) }
                }
                drawPath(path, tint, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            fun circle(x: Float, y: Float, r: Float) = drawCircle(tint, r, Offset(x, y), style = Stroke(1.8f))
            when (glyph) {
                SignalGlyph.HEART -> {
                    val path = Path().apply { moveTo(12f, 21f); cubicTo(9f, 18f, 2f, 13f, 2f, 8f); cubicTo(2f, 2f, 9f, 2f, 12f, 7f); cubicTo(15f, 2f, 22f, 2f, 22f, 8f); cubicTo(22f, 13f, 15f, 18f, 12f, 21f); close() }
                    drawPath(path, tint, style = Stroke(1.8f, join = StrokeJoin.Round))
                }
                SignalGlyph.CHECK -> line(4f to 12f, 9f to 17f, 20f to 6f)
                SignalGlyph.DOWN -> { line(5f to 5f, 12f to 12f, 19f to 5f); line(5f to 12f, 12f to 19f, 19f to 12f) }
                SignalGlyph.UP -> { line(5f to 12f, 12f to 5f, 19f to 12f); line(5f to 19f, 12f to 12f, 19f to 19f) }
                SignalGlyph.CHANGE -> { line(3f to 8f, 20f to 8f, 16f to 4f); line(20f to 16f, 4f to 16f, 8f to 20f) }
                SignalGlyph.TALK -> line(3f to 4f, 21f to 4f, 21f to 17f, 10f to 17f, 5f to 21f, 5f to 17f, 3f to 17f, 3f to 4f)
                SignalGlyph.PAUSE -> { line(9f to 5f, 9f to 19f); line(15f to 5f, 15f to 19f) }
                SignalGlyph.STOP -> line(5f to 5f, 19f to 5f, 19f to 19f, 5f to 19f, 5f to 5f)
                SignalGlyph.SUN -> { line(2f to 19f, 22f to 19f); line(6f to 16f, 6f to 13f, 9f to 10f, 15f to 10f, 18f to 13f, 18f to 16f); line(12f to 2f, 12f to 6f); line(3f to 6f, 6f to 9f); line(21f to 6f, 18f to 9f) }
                SignalGlyph.PULSE -> line(2f to 12f, 7f to 12f, 10f to 5f, 14f to 19f, 17f to 12f, 22f to 12f)
                SignalGlyph.BACK -> line(15f to 5f, 8f to 12f, 15f to 19f)
                SignalGlyph.NEXT -> line(9f to 5f, 16f to 12f, 9f to 19f)
                SignalGlyph.SETTINGS -> { circle(12f, 12f, 3f); circle(12f, 12f, 8f); line(12f to 1f, 12f to 4f); line(12f to 20f, 12f to 23f); line(1f to 12f, 4f to 12f); line(20f to 12f, 23f to 12f) }
                SignalGlyph.SHIELD -> { line(12f to 2f, 21f to 6f, 20f to 15f, 12f to 22f, 4f to 15f, 3f to 6f, 12f to 2f); line(8f to 12f, 11f to 15f, 16f to 9f) }
            }
        }
    }
}
