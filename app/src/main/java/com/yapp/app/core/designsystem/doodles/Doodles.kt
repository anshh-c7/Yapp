package com.yapp.app.core.designsystem.doodles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AsteriskDoodle(
    modifier: Modifier = Modifier.size(36.dp),
    color: Color = YappColors.Blue
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.42f
        val strokeInk = 6.dp.toPx()
        val strokeFill = 3.5.dp.toPx()

        for (i in 0 until 3) {
            val angle = Math.toRadians((i * 60).toDouble())
            val dx = (radius * cos(angle)).toFloat()
            val dy = (radius * sin(angle)).toFloat()
            drawLine(YappColors.Ink, center - Offset(dx, dy), center + Offset(dx, dy), strokeInk, StrokeCap.Round)
        }
        for (i in 0 until 3) {
            val angle = Math.toRadians((i * 60).toDouble())
            val dx = (radius * cos(angle)).toFloat()
            val dy = (radius * sin(angle)).toFloat()
            drawLine(color, center - Offset(dx, dy), center + Offset(dx, dy), strokeFill, StrokeCap.Round)
        }
    }
}

@Composable
fun StarDoodle(
    modifier: Modifier = Modifier.size(36.dp),
    color: Color = YappColors.Yellow
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.44f
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = color)
        drawPath(path, color = YappColors.Ink, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun SquiggleDoodle(
    modifier: Modifier = Modifier.size(width = 64.dp, height = 28.dp),
    color: Color = YappColors.SquiggleGreen
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            val h = size.height
            val w = size.width
            moveTo(w * 0.08f, h * 0.65f)
            cubicTo(w * 0.22f, h * 0.1f, w * 0.35f, h * 0.9f, w * 0.5f, h * 0.45f)
            cubicTo(w * 0.65f, h * 0.05f, w * 0.78f, h * 0.9f, w * 0.92f, h * 0.35f)
        }
        drawPath(path, color = YappColors.Ink, style = Stroke(7.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, color = color, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun SparkleDoodle(
    modifier: Modifier = Modifier.size(32.dp),
    color: Color = YappColors.Pink
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx, cy, cx + r, cy)
            quadraticTo(cx, cy, cx, cy + r)
            quadraticTo(cx, cy, cx - r, cy)
            quadraticTo(cx, cy, cx, cy - r)
            close()
        }
        drawPath(path, color = color)
        drawPath(path, color = YappColors.Ink, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun SpeechBubbleDoodle(
    modifier: Modifier = Modifier.size(56.dp),
    color: Color = YappColors.Yellow
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.14f)
            lineTo(w * 0.82f, h * 0.14f)
            quadraticTo(w * 0.94f, h * 0.14f, w * 0.94f, h * 0.28f)
            lineTo(w * 0.94f, h * 0.64f)
            quadraticTo(w * 0.94f, h * 0.78f, w * 0.82f, h * 0.78f)
            lineTo(w * 0.42f, h * 0.78f)
            lineTo(w * 0.24f, h * 0.92f)
            lineTo(w * 0.26f, h * 0.78f)
            lineTo(w * 0.18f, h * 0.78f)
            quadraticTo(w * 0.06f, h * 0.78f, w * 0.06f, h * 0.64f)
            lineTo(w * 0.06f, h * 0.28f)
            quadraticTo(w * 0.06f, h * 0.14f, w * 0.18f, h * 0.14f)
            close()
        }
        drawPath(path, color = color)
        drawPath(path, color = YappColors.Ink, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
        // Three yap lines
        val y = h * 0.46f
        drawCircle(YappColors.Ink, 2.5.dp.toPx(), Offset(w * 0.34f, y))
        drawCircle(YappColors.Ink, 2.5.dp.toPx(), Offset(w * 0.50f, y))
        drawCircle(YappColors.Ink, 2.5.dp.toPx(), Offset(w * 0.66f, y))
    }
}

@Composable
fun PhoneMascotDoodle(
    modifier: Modifier = Modifier.size(84.dp),
    bodyColor: Color = YappColors.Orange
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyLeft = w * 0.2f
        val bodyTop = h * 0.08f
        val bodyW = w * 0.6f
        val bodyH = h * 0.84f
        val corner = 12.dp.toPx()

        // Hard shadow
        drawRoundRect(
            color = YappColors.Ink,
            topLeft = Offset(bodyLeft + 4.dp.toPx(), bodyTop + 4.dp.toPx()),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Phone body
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(corner, corner)
        )
        drawRoundRect(
            color = YappColors.Ink,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(2.5.dp.toPx())
        )
        // Screen face
        drawRoundRect(
            color = YappColors.Cream,
            topLeft = Offset(bodyLeft + 6.dp.toPx(), bodyTop + 10.dp.toPx()),
            size = Size(bodyW - 12.dp.toPx(), bodyH - 22.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        // Eyes
        drawCircle(YappColors.Ink, 3.dp.toPx(), Offset(w * 0.41f, h * 0.36f))
        drawCircle(YappColors.Ink, 3.dp.toPx(), Offset(w * 0.59f, h * 0.36f))
        // Open mouth (yapping)
        drawOval(
            color = YappColors.Ink,
            topLeft = Offset(w * 0.41f, h * 0.48f),
            size = Size(w * 0.18f, h * 0.16f)
        )
        drawOval(
            color = YappColors.Pink,
            topLeft = Offset(w * 0.44f, h * 0.55f),
            size = Size(w * 0.12f, h * 0.07f)
        )
    }
}

@Composable
fun OnboardingCharacterDoodle(
    variant: Int,
    modifier: Modifier = Modifier.size(96.dp)
) {
    val headColor = if (variant % 2 == 0) YappColors.Lavender else YappColors.SoftYellow
    val shirtColor = if (variant % 2 == 0) YappColors.Orange else YappColors.Lime

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round)

        // Shoulders
        val torso = Path().apply {
            moveTo(w * 0.22f, h * 0.92f)
            quadraticTo(w * 0.24f, h * 0.56f, w * 0.50f, h * 0.56f)
            quadraticTo(w * 0.76f, h * 0.56f, w * 0.78f, h * 0.92f)
            close()
        }
        drawPath(torso, shirtColor)
        drawPath(torso, YappColors.Ink, style = stroke)

        // Head
        val headCenter = Offset(w * 0.5f, h * 0.34f)
        val headR = w * 0.22f
        drawCircle(headColor, headR, headCenter)
        drawCircle(YappColors.Ink, headR, headCenter, style = stroke)

        // Eyes & smile
        drawCircle(YappColors.Ink, 2.8.dp.toPx(), Offset(w * 0.43f, h * 0.32f))
        drawCircle(YappColors.Ink, 2.8.dp.toPx(), Offset(w * 0.57f, h * 0.32f))
        val smile = Path().apply {
            moveTo(w * 0.43f, h * 0.39f)
            quadraticTo(w * 0.50f, h * 0.46f, w * 0.57f, h * 0.39f)
        }
        drawPath(smile, YappColors.Ink, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun DoodlesPreview() {
    YappTheme {
        Row(
            modifier = Modifier.padding(YappSpacing.Base),
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            AsteriskDoodle()
            StarDoodle()
            SquiggleDoodle()
            SparkleDoodle()
            SpeechBubbleDoodle()
            PhoneMascotDoodle()
            OnboardingCharacterDoodle(variant = 0)
        }
    }
}
