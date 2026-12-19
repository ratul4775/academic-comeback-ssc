package com.academiccomeback.ssc.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academiccomeback.ssc.alarm.NotificationHelper
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.theme.toBanglaDigits

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onRequestPermissions: () -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    var customDays by remember(settings.totalCountdownDays) {
        mutableStateOf(settings.totalCountdownDays.toString())
    }

    fun applyDays(days: Int) {
        val safe = days.coerceIn(1, 365)
        val updated = settings.copy(
            totalCountdownDays = safe,
            examTargetMs = System.currentTimeMillis() + safe.toLong() * 86_400_000L
        )
        onUpdateSettings(updated)
        Toast.makeText(context, "${toBanglaDigits(safe)} দিনের কাউনডাউন সেট হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text("SYSTEM // CONFIG", fontFamily = FontFamily.Monospace, color = AppColors.TextMuted, fontSize = 11.sp, letterSpacing = 1.sp)
        Text("সেটিংস ও অ্যালার্ম", color = AppColors.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))

        // Countdown Target
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text("COUNTDOWN DAYS", fontFamily = FontFamily.Monospace, color = AppColors.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(90, 60, 40, 30).forEach { d ->
                    val active = settings.totalCountdownDays == d
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (active) AppColors.Red else AppColors.Surface, RoundedCornerShape(10.dp))
                            .border(1.dp, if (active) AppColors.Red else AppColors.Border, RoundedCornerShape(10.dp))
                            .clickable { applyDays(d) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${toBanglaDigits(d)}D", fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customDays,
                    onValueChange = { customDays = it.filter { ch -> ch.isDigit() } },
                    label = { Text("কাস্টম দিন") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Primary,
                        unfocusedBorderColor = AppColors.Border,
                        focusedTextColor = AppColors.Text,
                        unfocusedTextColor = AppColors.Text
                    )
                )
                Button(
                    onClick = { applyDays(customDays.toIntOrNull() ?: 90) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SET", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Quick Revision Delay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text("QUICK REVISION DELAY", fontFamily = FontFamily.Monospace, color = AppColors.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("আগের নোট কত মিনিট পর নোটিফাই করবে", color = AppColors.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 10, 15, 20, 30).forEach { m ->
                    val sel = settings.quickRevisionMinutes == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (sel) AppColors.Primary else AppColors.Surface, RoundedCornerShape(10.dp))
                            .border(1.dp, if (sel) AppColors.Primary else AppColors.Border, RoundedCornerShape(10.dp))
                            .clickable { onUpdateSettings(settings.copy(quickRevisionMinutes = m)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${toBanglaDigits(m)}M", fontFamily = FontFamily.Monospace, color = if (sel) Color.Black else AppColors.Text, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Daily Alarms
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text("OFFLINE ALARMS", fontFamily = FontFamily.Monospace, color = AppColors.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("সকালের পড়াশোনা অ্যালার্ম", color = AppColors.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("প্রতিদিন সকাল ০৬:৩০", color = AppColors.TextMuted, fontSize = 11.5.sp)
                }
                Switch(
                    checked = settings.dailyStudyAlarmEnabled,
                    onCheckedChange = {
                        val u = settings.copy(dailyStudyAlarmEnabled = it)
                        onUpdateSettings(u)
                        NotificationHelper.scheduleDailyAlarms(context, u)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Red)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ব্যায়াম ও জলাইন অ্যালার্ম", color = AppColors.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("প্রতিদিন বিকাল ০৫:০০", color = AppColors.TextMuted, fontSize = 11.5.sp)
                }
                Switch(
                    checked = settings.dailyWorkoutAlarmEnabled,
                    onCheckedChange = {
                        val u = settings.copy(dailyWorkoutAlarmEnabled = it)
                        onUpdateSettings(u)
                        NotificationHelper.scheduleDailyAlarms(context, u)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Red)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onRequestPermissions,
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("নোটিফিকেশন ও ক্যামেরা পারমিশন চালু করো", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.RedSoft, RoundedCornerShape(12.dp))
                .border(1.dp, AppColors.Red, RoundedCornerShape(12.dp))
                .clickable(onClick = onResetAll)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("RESET ALL DATA", fontFamily = FontFamily.Monospace, color = AppColors.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}
