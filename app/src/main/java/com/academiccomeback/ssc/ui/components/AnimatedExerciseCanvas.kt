package com.academiccomeback.ssc.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.academiccomeback.ssc.theme.AppColors

@Composable
fun AnimatedExerciseCanvas(animKey: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "exercise")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (animKey == "pranayama") 2200 else 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "motion"
    )

    val isFace = animKey in listOf("mewing", "chin_tuck", "jaw_clench", "cheek_lift", "neck_stretch")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(AppColors.Surface, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(184.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Dot-matrix background
            var gx = 14f
            while (gx < size.width - 10f) {
                var gy = 14f
                while (gy < size.height - 10f) {
                    drawCircle(Color(0xFF222222), radius = 1.5f, center = Offset(gx, gy))
                    gy += 22f
                }
                gx += 22f
            }

            if (isFace) {
                val shiftX = if (animKey == "chin_tuck") -12f * progress else 0f
                val pulse = 1f + 0.06f * progress

                // Shoulders
                val shoulders = Path().apply {
                    moveTo(cx - 56f, cy + 78f)
                    cubicTo(cx - 46f, cy + 44f, cx + 46f, cy + 44f, cx + 56f, cy + 78f)
                }
                drawPath(shoulders, color = Color.White, style = Stroke(width = 3.5f, cap = StrokeCap.Round))

                // Neck
                drawRect(Color.White, topLeft = Offset(cx - 14f + shiftX * 0.4f, cy + 20f), size = Size(28f, 32f), style = Stroke(3f))

                if (animKey == "mewing" || animKey == "chin_tuck") {
                    // Side profile head
                    val head = Path().apply {
                        moveTo(cx - 32f + shiftX, cy + 6f)
                        cubicTo(cx - 34f + shiftX, cy - 52f, cx + 28f + shiftX, cy - 56f, cx + 38f + shiftX, cy - 18f)
                        lineTo(cx + 46f + shiftX, cy - 2f)
                        lineTo(cx + 38f + shiftX, cy + 8f)
                        lineTo(cx + 42f + shiftX, cy + 18f)
                        lineTo(cx + 28f + shiftX, cy + 32f)
                        cubicTo(cx + 10f + shiftX, cy + 38f, cx - 18f + shiftX, cy + 32f, cx - 32f + shiftX, cy + 6f)
                    }
                    drawPath(head, color = AppColors.Bg)
                    drawPath(head, color = Color.White, style = Stroke(3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Sharp Signal Red Jawline Highlight!
                    val jaw = Path().apply {
                        moveTo(cx - 16f + shiftX, cy + 18f)
                        lineTo(cx + 12f + shiftX, cy + 30f)
                        lineTo(cx + 34f + shiftX, cy + 24f)
                    }
                    drawPath(jaw, color = AppColors.Red, style = Stroke(5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Eye
                    drawCircle(Color.White, radius = 3.5f, center = Offset(cx + 22f + shiftX, cy - 10f))
                    // Mewing tongue arrow
                    if (animKey == "mewing") {
                        drawLine(
                            AppColors.Red,
                            Offset(cx + 14f + shiftX, cy + 12f),
                            Offset(cx + 26f + shiftX, cy + 2f - progress * 6f),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Chin tuck arrow
                    if (animKey == "chin_tuck") {
                        drawLine(
                            AppColors.Red,
                            Offset(cx + 76f, cy + 14f),
                            Offset(cx + 50f, cy + 14f),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    // Front Face
                    val head = Path().apply {
                        moveTo(cx - 42f, cy - 16f)
                        cubicTo(cx - 42f, cy - 62f, cx + 42f, cy - 62f, cx + 42f, cy - 16f)
                        lineTo(cx + 36f, cy + 14f)
                        lineTo(cx, cy + 38f * pulse / 1.03f)
                        lineTo(cx - 36f, cy + 14f)
                        close()
                    }
                    drawPath(head, color = AppColors.Bg)
                    drawPath(head, color = Color.White, style = Stroke(3.2f))

                    // Red Jawline Highlight V-Shape
                    val jaw = Path().apply {
                        moveTo(cx - 36f, cy + 14f)
                        lineTo(cx, cy + 38f)
                        lineTo(cx + 36f, cy + 14f)
                    }
                    drawPath(jaw, color = AppColors.Red, style = Stroke(5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Eyes
                    drawCircle(Color.White, radius = 4f, center = Offset(cx - 17f, cy - 14f))
                    drawCircle(Color.White, radius = 4f, center = Offset(cx + 17f, cy - 14f))
                }
            } else {
                // Ground mat line
                drawRoundRect(
                    color = AppColors.BorderBright,
                    topLeft = Offset(cx - 95f, cy + 64f),
                    size = Size(190f, 6f),
                    cornerRadius = CornerRadius(3f)
                )

                val shiftY = progress * 16f
                when (animKey) {
                    "pushup" -> {
                        drawCircle(Color.White, radius = 14f, center = Offset(cx + 52f, cy + 14f + shiftY))
                        drawLine(Color.White, Offset(cx + 40f, cy + 24f + shiftY), Offset(cx - 38f, cy + 44f + shiftY * 0.4f), strokeWidth = 10f, cap = StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx - 38f, cy + 44f + shiftY * 0.4f), Offset(cx - 72f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 34f, cy + 28f + shiftY), Offset(cx + 42f, cy + 62f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }
                    "plank" -> {
                        drawCircle(Color.White, radius = 13f, center = Offset(cx + 54f, cy + 26f))
                        drawLine(Color.White, Offset(cx + 42f, cy + 32f), Offset(cx - 46f, cy + 42f), strokeWidth = 10f, cap = StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx - 46f, cy + 42f), Offset(cx - 72f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 34f, cy + 34f), Offset(cx + 34f, cy + 60f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }
                    "squat" -> {
                        drawCircle(Color.White, radius = 15f, center = Offset(cx, cy - 38f + shiftY))
                        drawLine(Color.White, Offset(cx, cy - 22f + shiftY), Offset(cx, cy + 16f + shiftY), strokeWidth = 11f, cap = StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx, cy - 12f + shiftY), Offset(cx + 38f, cy - 14f + shiftY), strokeWidth = 6f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx - 6f, cy + 16f + shiftY), Offset(cx - 26f, cy + 38f + shiftY * 0.4f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx - 26f, cy + 38f + shiftY * 0.4f), Offset(cx - 18f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 6f, cy + 16f + shiftY), Offset(cx + 26f, cy + 38f + shiftY * 0.4f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 26f, cy + 38f + shiftY * 0.4f), Offset(cx + 18f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                    }
                    "pranayama" -> {
                        val r = 34f + progress * 28f
                        drawCircle(AppColors.Red.copy(alpha = 0.25f), radius = r, center = Offset(cx, cy))
                        drawCircle(Color.White, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(2.5f))
                        drawCircle(Color.White, radius = 16f, center = Offset(cx, cy - 24f))
                        val body = Path().apply {
                            moveTo(cx - 32f, cy + 44f)
                            cubicTo(cx - 32f, cy - 6f, cx + 32f, cy - 6f, cx + 32f, cy + 44f)
                            close()
                        }
                        drawPath(body, color = Color.White, style = Stroke(3.5f))
                    }
                    else -> {
                        // Jumping jack / Yoga pose minimalist silhouette
                        drawCircle(Color.White, radius = 15f, center = Offset(cx, cy - 42f + shiftY * 0.5f))
                        drawLine(Color.White, Offset(cx, cy - 26f + shiftY * 0.5f), Offset(cx, cy + 20f + shiftY * 0.3f), strokeWidth = 11f, cap = StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx, cy - 16f), Offset(cx - 38f, cy - 46f + progress * 24f), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawLine(AppColors.Red, Offset(cx, cy - 16f), Offset(cx + 38f, cy - 46f + progress * 24f), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx - 4f, cy + 20f), Offset(cx - 28f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(cx + 4f, cy + 20f), Offset(cx + 28f, cy + 62f), strokeWidth = 8f, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}
