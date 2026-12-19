package com.academiccomeback.ssc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academiccomeback.ssc.data.SscData
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.model.ChapterProgress
import com.academiccomeback.ssc.model.RevisionTask
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.theme.toBanglaDigits
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    settings: AppSettings,
    progress: Map<String, ChapterProgress>,
    revisions: List<RevisionTask>,
    onNavigate: (Int) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val diffMs = (settings.examTargetMs - nowMs).coerceAtLeast(0L)
    val daysLeft = (diffMs / 86_400_000L).toInt()
    val hoursLeft = ((diffMs / 3_600_000L) % 24).toInt()
    val minsLeft = ((diffMs / 60_000L) % 60).toInt()
    val secsLeft = ((diffMs / 1000L) % 60).toInt()

    val totalDays = settings.totalCountdownDays.coerceAtLeast(1)
    val elapsedDays = (totalDays - daysLeft).coerceAtLeast(0)
    val gridDays = totalDays.coerceAtMost(90)

    val dueCount = revisions.count { !it.completed && it.dueAtMs <= nowMs }
    val pendingCount = revisions.count { !it.completed }

    val totalStages = SscData.subjects.sumOf { it.chapters.size * 4 }
    val doneStages = progress.values.sumOf { it.completedCount() }
    val overallPct = if (totalStages > 0) (doneStages * 100) / totalStages else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Nothing OS Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(AppColors.Red, CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "OFFLINE // SSC MISSION",
                        color = AppColors.TextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "COMEBACK",
                    color = AppColors.Text,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    letterSpacing = 1.5.sp
                )
            }

            // Streak Pill
            Row(
                modifier = Modifier
                    .background(AppColors.Card, RoundedCornerShape(999.dp))
                    .border(1.dp, AppColors.Border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = AppColors.Red,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "${toBanglaDigits(settings.studyStreak)} দিন",
                    color = AppColors.Text,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Real-time Countdown Widget Card (Nothing OS style)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(22.dp))
                .border(1.dp, AppColors.Border, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${settings.examTitle} COUNTDOWN",
                    color = AppColors.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "SET DAYS →",
                    color = AppColors.Red,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigate(5) }
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClockBlock(toBanglaDigits(daysLeft), "দিন", false, Modifier.weight(1f))
                ClockBlock(toBanglaDigits(hoursLeft.toString().padStart(2, '0')), "ঘণ্টা", false, Modifier.weight(1f))
                ClockBlock(toBanglaDigits(minsLeft.toString().padStart(2, '0')), "মিনিট", false, Modifier.weight(1f))
                ClockBlock(toBanglaDigits(secsLeft.toString().padStart(2, '0')), "সেঃ", true, Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CALENDAR MATRIX // ${toBanglaDigits(totalDays)}D",
                    color = AppColors.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "${toBanglaDigits(elapsedDays)} শেষ • ${toBanglaDigits(daysLeft)} বাকি",
                    color = AppColors.TextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            // Nothing OS Dot-Matrix Calendar Grid
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 10,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (i in 0 until gridDays) {
                    val isPassed = i < elapsedDays
                    val isToday = i == elapsedDays
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(
                                when {
                                    isToday -> AppColors.Red
                                    isPassed -> AppColors.Surface
                                    else -> AppColors.CardAlt
                                },
                                RoundedCornerShape(6.dp)
                            )
                            .border(
                                1.dp,
                                when {
                                    isToday -> AppColors.Red
                                    isPassed -> AppColors.Border
                                    else -> AppColors.BorderBright
                                },
                                RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${totalDays - i}",
                            color = when {
                                isToday -> Color.White
                                isPassed -> AppColors.Dim
                                else -> AppColors.TextSecondary
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            textDecoration = if (isPassed) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 3 Minimal Widget Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WidgetStatCard(
                value = "${toBanglaDigits(overallPct)}%",
                label = "SYLLABUS",
                highlight = false,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(1) }
            )
            WidgetStatCard(
                value = "${toBanglaDigits(dueCount)}/${toBanglaDigits(pendingCount)}",
                label = "REVISION",
                highlight = dueCount > 0,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(2) }
            )
            WidgetStatCard(
                value = toBanglaDigits(settings.completedWorkoutsToday.size),
                label = "WORKOUT",
                highlight = false,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(4) }
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "DAILY PROTOCOL",
            color = AppColors.TextMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp
        )

        Spacer(Modifier.height(10.dp))

        ProtocolRow(
            icon = Icons.Default.CameraAlt,
            title = "ব্লাটিং নোট & খাতার ছবি সেভ",
            subtitle = "বেসিক → ক,খ → অনুধাবন → গ,ঘ শেষ করে ${toBanglaDigits(settings.quickRevisionMinutes)} মিঃ ও ১-৩-৭-৩০ দিনের অ্যালার্ম।",
            accentRed = true,
            onClick = { onNavigate(1) }
        )
        Spacer(Modifier.height(10.dp))
        ProtocolRow(
            icon = Icons.Default.AutoAwesome,
            title = "জাপানি ও চাইনিজ মেথড টিউটোরিয়াল",
            subtitle = "কার্টুন বালকের অ্যানিমেশন + লাইভ পোমোডোরো ফোকাস টাইমার।",
            accentRed = false,
            onClick = { onNavigate(3) }
        )
        Spacer(Modifier.height(10.dp))
        ProtocolRow(
            icon = Icons.Default.FitnessCenter,
            title = "ইয়োগা, হোম ওয়ার্কআউট & জলাইন",
            subtitle = "যন্ত্রপাতি ছাড়াই অ্যানিমেটেড টিউটোরিয়াল ও কাউনডাউন টাইমার।",
            accentRed = false,
            onClick = { onNavigate(4) }
        )
        Spacer(Modifier.height(10.dp))
        ProtocolRow(
            icon = Icons.Default.Alarm,
            title = "স্পেসড রিপিটিশন রিভিশন কিউ",
            subtitle = "আগের পড়া ভুলে যাওয়ার আগেই নোটিফিকেশন দেখে রিভাইজ দাও।",
            accentRed = dueCount > 0,
            onClick = { onNavigate(2) }
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ClockBlock(value: String, unit: String, isRed: Boolean, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(if (isRed) AppColors.RedSoft else AppColors.Bg, RoundedCornerShape(14.dp))
            .border(1.dp, if (isRed) AppColors.Red else AppColors.Border, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = if (isRed) AppColors.Red else AppColors.Text,
            fontFamily = FontFamily.Monospace,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = unit,
            color = AppColors.TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun WidgetStatCard(
    value: String,
    label: String,
    highlight: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(if (highlight) AppColors.RedSoft else AppColors.Card, RoundedCornerShape(16.dp))
            .border(1.dp, if (highlight) AppColors.Red else AppColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = if (highlight) AppColors.Red else AppColors.Text,
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = AppColors.TextMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.5.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun ProtocolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentRed: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(16.dp))
            .border(1.dp, if (accentRed) AppColors.Red.copy(alpha = 0.6f) else AppColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(if (accentRed) AppColors.RedSoft else AppColors.CardAlt, CircleShape)
                .border(1.dp, if (accentRed) AppColors.Red else AppColors.BorderBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (accentRed) AppColors.Red else AppColors.Text,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AppColors.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = AppColors.TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AppColors.TextMuted)
    }
}
