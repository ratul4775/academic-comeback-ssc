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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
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
import com.academiccomeback.ssc.data.ExercisesData
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.model.ExerciseItem
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.theme.toBanglaDigits
import com.academiccomeback.ssc.ui.components.AnimatedExerciseCanvas
import kotlinx.coroutines.delay

@Composable
fun FitnessScreen(
    settings: AppSettings,
    onWorkoutDone: (String) -> Unit
) {
    var category by remember { mutableStateOf("হোম ওয়ার্কআউট") }
    var selected by remember { mutableStateOf<ExerciseItem?>(null) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning, selected) {
        while (timerRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft == 0) timerRunning = false
        }
    }

    val filtered = ExercisesData.exercises.filter { it.category == category }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "BODY, MIND & JAWLINE",
            color = AppColors.TextMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = "ফিটনেস ও জলাইন টিউটোরিয়াল",
            color = AppColors.Text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("হোম ওয়ার্কআউট", "ইয়োগা", "জলাইন ও ফেস").forEach { cat ->
                val active = category == cat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) AppColors.Primary else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (active) AppColors.Primary else AppColors.Border, RoundedCornerShape(999.dp))
                        .clickable { category = cat }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        color = if (active) Color.Black else AppColors.TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        filtered.forEach { item ->
            val done = settings.completedWorkoutsToday.contains(item.id)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                    .border(1.dp, if (done) AppColors.Primary else AppColors.Border, RoundedCornerShape(18.dp))
                    .clickable {
                        selected = item
                        timeLeft = item.durationSec
                        timerRunning = false
                    }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = AppColors.Text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(item.repsText, color = AppColors.Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Icon(
                        if (done) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (done) AppColors.Primary else AppColors.Text,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(item.benefit, color = AppColors.TextSecondary, fontSize = 12.5.sp)
                Text("NO EQUIPMENT // ${item.noEquipmentNote}", color = AppColors.TextMuted, fontFamily = FontFamily.Monospace, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    selected?.let { item ->
        Dialog(onDismissRequest = {
            timerRunning = false
            selected = null
        }) {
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
                        Text(item.name, color = AppColors.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            timerRunning = false
                            selected = null
                        }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.Text)
                        }
                    }

                    AnimatedExerciseCanvas(animKey = item.animKey)

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Surface, RoundedCornerShape(14.dp))
                            .border(1.dp, if (timerRunning) AppColors.Red else AppColors.Border, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TIMER", fontFamily = FontFamily.Monospace, color = AppColors.TextMuted, fontSize = 10.sp)
                            Text(
                                text = "${toBanglaDigits(timeLeft)} SEC",
                                fontFamily = FontFamily.Monospace,
                                color = if (timerRunning) AppColors.Red else AppColors.Text,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { timerRunning = !timerRunning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerRunning) AppColors.Red else AppColors.Primary,
                                contentColor = if (timerRunning) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (timerRunning) "PAUSE" else "START", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    item.steps.forEachIndexed { idx, s ->
                        Row(modifier = Modifier.padding(bottom = 6.dp)) {
                            Text("0${idx + 1} ", color = AppColors.Red, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(s, color = AppColors.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onWorkoutDone(item.id)
                            timerRunning = false
                            selected = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("আজকের ব্যায়াম সম্পন্ন ✓", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
