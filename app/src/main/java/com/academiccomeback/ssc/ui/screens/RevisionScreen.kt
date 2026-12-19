package com.academiccomeback.ssc.ui.screens

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.academiccomeback.ssc.alarm.NotificationHelper
import com.academiccomeback.ssc.model.RevisionTask
import com.academiccomeback.ssc.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RevisionScreen(
    revisions: List<RevisionTask>,
    onUpdateRevisions: (List<RevisionTask>) -> Unit
) {
    val context = LocalContext.current
    var showDone by remember { mutableStateOf(false) }
    var fullImagePath by remember { mutableStateOf<String?>(null) }

    val nowMs = System.currentTimeMillis()
    val filtered = revisions
        .filter { if (showDone) it.completed else !it.completed }
        .sortedBy { it.dueAtMs }

    val fmt = remember { SimpleDateFormat("dd/MM • HH:mm", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (!showDone) AppColors.Primary else AppColors.Card, RoundedCornerShape(999.dp))
                    .border(1.dp, if (!showDone) AppColors.Primary else AppColors.Border, RoundedCornerShape(999.dp))
                    .clickable { showDone = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PENDING (${revisions.count { !it.completed }})",
                    color = if (!showDone) Color.Black else AppColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (showDone) AppColors.Primary else AppColors.Card, RoundedCornerShape(999.dp))
                    .border(1.dp, if (showDone) AppColors.Primary else AppColors.Border, RoundedCornerShape(999.dp))
                    .clickable { showDone = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DONE (${revisions.count { it.completed }})",
                    color = if (showDone) Color.Black else AppColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp)
                        .background(AppColors.Card, RoundedCornerShape(20.dp))
                        .border(1.dp, AppColors.Border, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (showDone) "কোনো রিভিশন এখনো শেষ হয়নি" else "সব রিভিশন সম্পন্ন!",
                        color = AppColors.Text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "পড়াশোনা ট্যাব থেকে যেকোনো অধ্যায়ে ব্লাটিং নোট বা খাতার ছবি দিলে ১৫ মিনিট এবং ১-৩-৭-৩০ দিনের রিভিশন এখানে দেখাবে।",
                        color = AppColors.TextMuted,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                filtered.forEach { task ->
                    val isDue = !task.completed && task.dueAtMs <= nowMs
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .background(AppColors.Card, RoundedCornerShape(18.dp))
                            .border(1.dp, if (isDue) AppColors.Red else AppColors.Border, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(if (isDue) AppColors.RedSoft else AppColors.Surface, RoundedCornerShape(999.dp))
                                    .border(1.dp, if (isDue) AppColors.Red else AppColors.Border, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = task.intervalLabel.uppercase(),
                                    color = if (isDue) AppColors.Red else AppColors.TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isDue) "DUE NOW" else fmt.format(Date(task.dueAtMs)),
                                color = if (isDue) AppColors.Red else AppColors.TextMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(task.subjectName, color = AppColors.TextMuted, fontSize = 12.sp)
                        Text(
                            text = "${task.chapterTitle} • ${task.partLabel}",
                            color = AppColors.Text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (task.blurtingSummary.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = task.blurtingSummary,
                                color = AppColors.TextSecondary,
                                fontSize = 12.5.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppColors.Surface, RoundedCornerShape(10.dp))
                                    .padding(9.dp)
                            )
                        }
                        if (task.missedPoints.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "বাদ পড়া পয়েন্ট: ${task.missedPoints}",
                                color = AppColors.Red,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppColors.RedSoft, RoundedCornerShape(10.dp))
                                    .padding(9.dp)
                            )
                        }

                        task.imagePath?.let { path ->
                            val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                            if (bmp != null) {
                                Spacer(Modifier.height(8.dp))
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Handwritten note",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { fullImagePath = path }
                                )
                            }
                        }

                        if (!task.completed) {
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val updated = revisions.map {
                                            if (it.id == task.id) it.copy(completed = true) else it
                                        }
                                        onUpdateRevisions(updated)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AppColors.Primary,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Text("রিভাইজ শেষ ✓", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .background(AppColors.Surface, RoundedCornerShape(12.dp))
                                        .border(1.dp, AppColors.BorderBright, RoundedCornerShape(12.dp))
                                        .clickable {
                                            val newDue = System.currentTimeMillis() + 15 * 60_000L
                                            val updated = revisions.map {
                                                if (it.id == task.id) it.copy(dueAtMs = newDue) else it
                                            }
                                            onUpdateRevisions(updated)
                                            NotificationHelper.scheduleQuickReminder(context, task.subjectName, task.chapterTitle, 15)
                                            Toast.makeText(context, "১৫ মিনিট পর আবার অ্যালার্ম বাজবে!", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Alarm, contentDescription = null, tint = AppColors.Text, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("+15M", fontFamily = FontFamily.Monospace, color = AppColors.Text, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    fullImagePath?.let { path ->
        val bmp = remember(path) { BitmapFactory.decodeFile(path) }
        if (bmp != null) {
            Dialog(onDismissRequest = { fullImagePath = null }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black, RoundedCornerShape(16.dp))
                        .border(1.dp, AppColors.BorderBright, RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Full Note",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    )
                    IconButton(
                        onClick = { fullImagePath = null },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}
