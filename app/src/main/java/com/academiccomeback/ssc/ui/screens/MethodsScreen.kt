package com.academiccomeback.ssc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.academiccomeback.ssc.data.StudyMethodsData
import com.academiccomeback.ssc.model.StudyMethod
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.theme.toBanglaDigits
import com.academiccomeback.ssc.ui.components.AnimatedBoyCanvas
import kotlinx.coroutines.delay

@Composable
fun MethodsScreen() {
    var originFilter by remember { mutableStateOf("সব") }
    var selected by remember { mutableStateOf<StudyMethod?>(null) }

    var timerSec by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && timerSec > 0) {
            delay(1000L)
            timerSec -= 1
            if (timerSec == 0) running = false
        }
    }

    val mins = timerSec / 60
    val secs = timerSec % 60
    val list = StudyMethodsData.methods.filter { originFilter == "সব" || it.origin == originFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Nothing OS Pomodoro Widget
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(22.dp))
                .border(1.dp, if (running) AppColors.Red else AppColors.Border, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "POMODORO // FOCUS",
                    color = if (running) AppColors.Red else AppColors.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${toBanglaDigits(mins.toString().padStart(2, '0'))}:${toBanglaDigits(secs.toString().padStart(2, '0'))}",
                    color = AppColors.Text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 25, 45).forEach { m ->
                        Box(
                            modifier = Modifier
                                .background(AppColors.Surface, RoundedCornerShape(999.dp))
                                .border(1.dp, AppColors.Border, RoundedCornerShape(999.dp))
                                .clickable {
                                    running = false
                                    timerSec = m * 60
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${toBanglaDigits(m)}M",
                                color = AppColors.TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(if (running) AppColors.Red else AppColors.Primary, CircleShape)
                        .clickable { running = !running },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (running) Color.White else Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(AppColors.Surface, CircleShape)
                        .border(1.dp, AppColors.Border, CircleShape)
                        .clickable {
                            running = false
                            timerSec = 25 * 60
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Filter Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("সব", "জাপানি", "চাইনিজ", "বিশ্বব্যাপী").forEach { f ->
                val active = originFilter == f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) AppColors.Primary else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (active) AppColors.Primary else AppColors.Border, RoundedCornerShape(999.dp))
                        .clickable { originFilter = f }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = f,
                        color = if (active) Color.Black else AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        list.forEach { method ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                    .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                    .clickable { selected = method }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = method.origin.uppercase(),
                        color = AppColors.Red,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = method.durationHint,
                        color = AppColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(method.name, color = AppColors.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(method.tagline, color = AppColors.TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("🎯 ${method.bestFor}", color = AppColors.TextMuted, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                    Text("WATCH →", color = AppColors.Primary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    selected?.let { method ->
        Dialog(onDismissRequest = { selected = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AppColors.Card,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AppColors.BorderBright, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(method.name, color = AppColors.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { selected = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.Text)
                        }
                    }

                    AnimatedBoyCanvas(animKey = method.animKey)

                    Spacer(Modifier.height(12.dp))
                    Text(method.tagline, color = AppColors.Red, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    method.steps.forEachIndexed { idx, step ->
                        Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
                            Text(
                                text = "0${idx + 1}",
                                color = AppColors.Red,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp, end = 8.dp)
                            )
                            Text(step, color = AppColors.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "SSC TIP // ${method.sscTip}",
                        color = AppColors.Text,
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Surface, RoundedCornerShape(12.dp))
                            .border(1.dp, AppColors.Border, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    )

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { selected = null },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("বুঝেছি — শুরু করছি", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
