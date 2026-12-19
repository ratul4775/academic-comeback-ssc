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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academiccomeback.ssc.theme.AppColors

@Composable
fun AnimatedBoyCanvas(animKey: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "boy")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val penMove by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pen"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val label = when (animKey) {
        "blurting" -> "BLURTING // না দেখে লেখো"
        "spaced_rep" -> "1 • 3 • 7 • 30 DAY CYCLE"
        "kaizen" -> "KAIZEN // +1% DAILY"
        "pomodoro" -> "POMODORO // 25:00 FOCUS"
        "feynman" -> "FEYNMAN // সহজ করে শেখাও"
        "three_pass" -> "3-PASS READING // SQ3R"
        "active_recall" -> "ACTIVE RECALL // মনে করো"
        "ikigai" -> "IKIGAI // স্পষ্ট লক্ষ্য"
        "shokunin" -> "SHOKUNIN // DEEP FOCUS"
        "leitner" -> "LEITNER // BOX 1→2→3"
        "cornell" -> "CORNELL // 3-PART NOTE"
        else -> "INTERLEAVING // মিশিয়ে অনুশীলন"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.Surface, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Subtle Nothing OS Dot Matrix Grid Background
                val step = 22f
                var gx = 16f
                while (gx < size.width - 10f) {
                    var gy = 16f
                    while (gy < size.height - 10f) {
                        drawCircle(
                            color = Color(0xFF222222),
                            radius = 1.6f,
                            center = Offset(gx, gy)
                        )
                        gy += step
                    }
                    gx += step
                }

                // Signal Red ambient glyph ring
                drawCircle(
                    color = AppColors.Red.copy(alpha = 0.14f),
                    radius = 68f * pulse,
                    center = Offset(cx, cy - 8f)
                )

                // Method Prop on top right
                when (animKey) {
                    "pomodoro" -> {
                        drawCircle(AppColors.Red, radius = 20f, center = Offset(cx + 88f, cy - 54f))
                        drawLine(
                            Color.White,
                            Offset(cx + 88f, cy - 54f),
                            Offset(cx + 88f, cy - 66f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            Color.White,
                            Offset(cx + 88f, cy - 54f),
                            Offset(cx + 98f, cy - 54f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    "kaizen" -> {
                        drawRoundRect(
                            Color.White.copy(alpha = 0.6f),
                            Offset(cx + 68f, cy - 42f),
                            Size(12f, 20f),
                            CornerRadius(3f)
                        )
                        drawRoundRect(
                            Color.White,
                            Offset(cx + 84f, cy - 54f),
                            Size(12f, 32f),
                            CornerRadius(3f)
                        )
                        drawRoundRect(
                            AppColors.Red,
                            Offset(cx + 100f, cy - 68f),
                            Size(12f, 46f),
                            CornerRadius(3f)
                        )
                    }
                    else -> {
                        drawCircle(
                            AppColors.Red,
                            radius = 8f * pulse,
                            center = Offset(cx + 90f, cy - 54f)
                        )
                        drawCircle(
                            Color.White,
                            radius = 18f,
                            center = Offset(cx + 90f, cy - 54f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }

                // Study Desk (stark minimalist white line)
                drawRoundRect(
                    color = AppColors.BorderBright,
                    topLeft = Offset(cx - 88f, cy + 54f),
                    size = Size(176f, 10f),
                    cornerRadius = CornerRadius(5f)
                )

                // Cartoon Boy Torso (monochrome white outline + dark fill)
                val bodyY = cy + 12f - bob * 0.6f
                val torso = Path().apply {
                    moveTo(cx - 42f, cy + 54f)
                    cubicTo(cx - 42f, bodyY, cx + 42f, bodyY, cx + 42f, cy + 54f)
                    close()
                }
                drawPath(torso, color = AppColors.CardAlt)
                drawPath(torso, color = Color.White, style = Stroke(width = 3f))

                // Neck
                drawRect(
                    color = Color.White,
                    topLeft = Offset(cx - 7f, bodyY - 12f),
                    size = Size(14f, 16f)
                )

                // Head
                val headCenter = Offset(cx, bodyY - 38f)
                drawCircle(color = AppColors.Bg, radius = 30f, center = headCenter)
                drawCircle(
                    color = Color.White,
                    radius = 30f,
                    center = headCenter,
                    style = Stroke(width = 3.2f)
                )

                // Hair arc
                val hair = Path().apply {
                    moveTo(headCenter.x - 29f, headCenter.y - 4f)
                    cubicTo(
                        headCenter.x - 26f, headCenter.y - 38f,
                        headCenter.x + 26f, headCenter.y - 38f,
                        headCenter.x + 29f, headCenter.y - 4f
                    )
                }
                drawPath(hair, color = Color.White, style = Stroke(width = 6f, cap = StrokeCap.Round))

                // Focused Eyes (Nothing red dot glints!)
                drawCircle(Color.White, radius = 3.8f, center = Offset(headCenter.x - 11f, headCenter.y + 1f))
                drawCircle(Color.White, radius = 3.8f, center = Offset(headCenter.x + 11f, headCenter.y + 1f))
                drawCircle(AppColors.Red, radius = 1.6f, center = Offset(headCenter.x - 11f, headCenter.y + 1f))
                drawCircle(AppColors.Red, radius = 1.6f, center = Offset(headCenter.x + 11f, headCenter.y + 1f))

                // Calm smile
                val smile = Path().apply {
                    moveTo(headCenter.x - 9f, headCenter.y + 14f)
                    quadraticTo(headCenter.x, headCenter.y + 22f, headCenter.x + 9f, headCenter.y + 14f)
                }
                drawPath(smile, color = Color.White, style = Stroke(width = 2.6f, cap = StrokeCap.Round))

                // Open Notebook
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - 38f, cy + 44f),
                    size = Size(76f, 10f),
                    cornerRadius = CornerRadius(3f)
                )

                // Animated Pen Writing in Red
                val px = cx + 14f + penMove
                drawLine(
                    color = AppColors.Red,
                    start = Offset(px, cy + 42f),
                    end = Offset(px + 22f, cy + 16f - bob * 0.4f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White,
                    radius = 7f,
                    center = Offset(px + 12f, cy + 28f - bob * 0.25f)
                )
            }
        }

        Box(
            modifier = Modifier
                .background(AppColors.CardAlt, RoundedCornerShape(999.dp))
                .border(1.dp, AppColors.Border, RoundedCornerShape(999.dp))
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                color = AppColors.Text,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
    }
}
