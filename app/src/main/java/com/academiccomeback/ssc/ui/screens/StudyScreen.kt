package com.academiccomeback.ssc.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.academiccomeback.ssc.alarm.NotificationHelper
import com.academiccomeback.ssc.data.SscData
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.model.Chapter
import com.academiccomeback.ssc.model.ChapterProgress
import com.academiccomeback.ssc.model.StageKey
import com.academiccomeback.ssc.model.StudyNote
import com.academiccomeback.ssc.storage.OfflineStore
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.theme.toBanglaDigits
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyScreen(
    settings: AppSettings,
    progress: Map<String, ChapterProgress>,
    store: OfflineStore,
    onProgressChange: (Map<String, ChapterProgress>) -> Unit,
    onNoteSaved: (StudyNote) -> Unit
) {
    val context = LocalContext.current
    var selectedSubject by remember { mutableStateOf(SscData.subjects.first()) }
    var activeChapter by remember { mutableStateOf<Chapter?>(null) }

    var partLabel by remember { mutableStateOf("অংশ ১ (নতুন)") }
    var blurtingSummary by remember { mutableStateOf("") }
    var missedPoints by remember { mutableStateOf("") }
    var capturedImagePath by remember { mutableStateOf<String?>(null) }
    var quickMinutes by remember { mutableIntStateOf(settings.quickRevisionMinutes) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            capturedImagePath = store.copyUriToOfflineNotes(it)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            capturedImagePath = store.copyUriToOfflineNotes(pendingCameraUri!!)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        // Horizontal Subject Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SscData.subjects.forEach { sub ->
                val active = sub.id == selectedSubject.id
                Box(
                    modifier = Modifier
                        .background(
                            if (active) AppColors.Primary else AppColors.Card,
                            RoundedCornerShape(999.dp)
                        )
                        .border(
                            1.dp,
                            if (active) AppColors.Primary else AppColors.Border,
                            RoundedCornerShape(999.dp)
                        )
                        .clickable { selectedSubject = sub }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sub.shortName,
                        color = if (active) Color.Black else AppColors.TextSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = selectedSubject.name,
                color = AppColors.Text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "SEQUENCE // বেসিক → ক, খ → অনুধাবন → গ, ঘ",
                color = AppColors.TextMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            selectedSubject.chapters.forEach { ch ->
                val cp = progress[ch.id] ?: ChapterProgress()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(AppColors.Card, RoundedCornerShape(18.dp))
                        .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(AppColors.Bg, RoundedCornerShape(10.dp))
                                .border(1.dp, AppColors.BorderBright, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch.number,
                                color = AppColors.Red,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.title,
                                color = AppColors.Text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "~${toBanglaDigits(ch.estimatedMinutes)} মিঃ • ${toBanglaDigits(cp.completedCount())}/৪ সম্পন্ন",
                                color = AppColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = ch.tips,
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Surface, RoundedCornerShape(10.dp))
                            .padding(9.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StageKey.entries.forEach { st ->
                            val done = when (st) {
                                StageKey.BASIC -> cp.basic
                                StageKey.SHORT_KQ -> cp.shortKq
                                StageKey.COMPREHENSION -> cp.comprehension
                                StageKey.CREATIVE_GD -> cp.creativeGd
                            }
                            Row(
                                modifier = Modifier
                                    .background(
                                        if (done) AppColors.Primary else AppColors.Surface,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (done) AppColors.Primary else AppColors.Border,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        val updated = when (st) {
                                            StageKey.BASIC -> cp.copy(basic = !cp.basic)
                                            StageKey.SHORT_KQ -> cp.copy(shortKq = !cp.shortKq)
                                            StageKey.COMPREHENSION -> cp.copy(comprehension = !cp.comprehension)
                                            StageKey.CREATIVE_GD -> cp.copy(creativeGd = !cp.creativeGd)
                                        }
                                        val newMap = progress.toMutableMap().apply { put(ch.id, updated) }
                                        onProgressChange(newMap)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (done) Color.Black else AppColors.TextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = st.shortLabel,
                                    color = if (done) Color.Black else AppColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                activeChapter = ch
                                partLabel = "অংশ ১ (নতুন)"
                                blurtingSummary = ""
                                missedPoints = ""
                                capturedImagePath = null
                                quickMinutes = settings.quickRevisionMinutes
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Primary,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("নোট & ছবি", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(AppColors.RedSoft, RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.Red, RoundedCornerShape(12.dp))
                                .clickable {
                                    NotificationHelper.scheduleQuickReminder(
                                        context,
                                        selectedSubject.name,
                                        ch.title,
                                        settings.quickRevisionMinutes
                                    )
                                    Toast.makeText(
                                        context,
                                        "${toBanglaDigits(settings.quickRevisionMinutes)} মিনিট পর রিভিশন অ্যালার্ম সেট হয়েছে!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = AppColors.Red, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${toBanglaDigits(settings.quickRevisionMinutes)}M ALERT",
                                    color = AppColors.Red,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    // Blurting + Photo Dialog
    activeChapter?.let { ch ->
        Dialog(onDismissRequest = { activeChapter = null }) {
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
                        Text(
                            text = "BLURTING NOTE",
                            fontFamily = FontFamily.Monospace,
                            color = AppColors.Text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { activeChapter = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.Text)
                        }
                    }

                    Text(
                        text = "${selectedSubject.name} • ${ch.title}",
                        color = AppColors.Red,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = partLabel,
                        onValueChange = { partLabel = it },
                        label = { Text("অংশের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            unfocusedBorderColor = AppColors.Border,
                            focusedTextColor = AppColors.Text,
                            unfocusedTextColor = AppColors.Text
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = blurtingSummary,
                        onValueChange = { blurtingSummary = it },
                        label = { Text("না দেখে খাতায় যা লিখেছ") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            unfocusedBorderColor = AppColors.Border,
                            focusedTextColor = AppColors.Text,
                            unfocusedTextColor = AppColors.Text
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = missedPoints,
                        onValueChange = { missedPoints = it },
                        label = { Text("যে পয়েন্টগুলো বাদ পড়েছে") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Red,
                            unfocusedBorderColor = AppColors.Border,
                            focusedTextColor = AppColors.Text,
                            unfocusedTextColor = AppColors.Text
                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(AppColors.Surface, RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.BorderBright, RoundedCornerShape(12.dp))
                                .clickable {
                                    val tempFile = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        tempFile
                                    )
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AppColors.Text, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("ক্যামেরা", color = AppColors.Text, fontSize = 12.5.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(AppColors.Surface, RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.BorderBright, RoundedCornerShape(12.dp))
                                .clickable { galleryLauncher.launch("image/*") }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = AppColors.Text, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("গ্যালারি", color = AppColors.Text, fontSize = 12.5.sp)
                            }
                        }
                    }

                    capturedImagePath?.let { path ->
                        val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                        if (bmp != null) {
                            Spacer(Modifier.height(10.dp))
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Note preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "QUICK REVISION DELAY (মিনিট)",
                        fontFamily = FontFamily.Monospace,
                        color = AppColors.TextMuted,
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { m ->
                            val sel = quickMinutes == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (sel) AppColors.Red else AppColors.Surface,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (sel) AppColors.Red else AppColors.Border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { quickMinutes = m }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${toBanglaDigits(m)}",
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (blurtingSummary.isBlank() && capturedImagePath == null) {
                                Toast.makeText(context, "নোট লেখো বা ছবি যুক্ত করো!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val note = StudyNote(
                                id = "note_${System.currentTimeMillis()}",
                                subjectName = selectedSubject.name,
                                chapterTitle = ch.title,
                                partLabel = partLabel.ifBlank { "অংশ ১" },
                                blurtingSummary = blurtingSummary.trim(),
                                missedPoints = missedPoints.trim(),
                                imagePath = capturedImagePath
                            )
                            val newTasks = NotificationHelper.scheduleSpacedRepetitionForNote(context, note, quickMinutes)
                            store.saveNotes(listOf(note) + store.loadNotes())
                            store.saveRevisions(newTasks + store.loadRevisions())
                            onNoteSaved(note)
                            Toast.makeText(
                                context,
                                "সেভ হয়েছে! ${toBanglaDigits(quickMinutes)} মিঃ ও ১-৩-৭-৩০ দিনের অ্যালার্ম চালু।",
                                Toast.LENGTH_LONG
                            ).show()
                            activeChapter = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Primary,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("সেভ ও অ্যালার্ম চালু করো", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
