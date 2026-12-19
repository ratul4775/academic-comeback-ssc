package com.academiccomeback.ssc

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.academiccomeback.ssc.alarm.NotificationHelper
import com.academiccomeback.ssc.storage.OfflineStore
import com.academiccomeback.ssc.theme.AcademicComebackTheme
import com.academiccomeback.ssc.theme.AppColors
import com.academiccomeback.ssc.ui.screens.FitnessScreen
import com.academiccomeback.ssc.ui.screens.HomeScreen
import com.academiccomeback.ssc.ui.screens.MethodsScreen
import com.academiccomeback.ssc.ui.screens.RevisionScreen
import com.academiccomeback.ssc.ui.screens.SettingsScreen
import com.academiccomeback.ssc.ui.screens.StudyScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannels(this)

        val store = OfflineStore(this)
        val initialSettings = store.loadSettings()
        NotificationHelper.scheduleDailyAlarms(this, initialSettings)

        setContent {
            AcademicComebackTheme {
                var tab by remember { mutableIntStateOf(0) }
                var settings by remember { mutableStateOf(store.loadSettings()) }
                var progress by remember { mutableStateOf(store.loadProgress()) }
                var revisions by remember { mutableStateOf(store.loadRevisions()) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    Toast.makeText(this, "পারমিশন আপডেট হয়েছে!", Toast.LENGTH_SHORT).show()
                }

                LaunchedEffect(Unit) {
                    val perms = buildList {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        add(Manifest.permission.CAMERA)
                    }
                    permissionLauncher.launch(perms.toTypedArray())
                }

                val tabs = listOf(
                    Triple("হোম", Icons.Default.Home, 0),
                    Triple("পড়াশোনা", Icons.Default.Book, 1),
                    Triple("রিভিশন", Icons.Default.Alarm, 2),
                    Triple("মেথড", Icons.Default.AutoAwesome, 3),
                    Triple("ফিটনেস", Icons.Default.FitnessCenter, 4),
                    Triple("সেটিংস", Icons.Default.Settings, 5)
                )

                Scaffold(
                    containerColor = AppColors.Bg,
                    bottomBar = {
                        NavigationBar(
                            containerColor = AppColors.Surface,
                            modifier = Modifier.border(1.dp, AppColors.Border)
                        ) {
                            tabs.forEach { (label, icon, idx) ->
                                val selected = tab == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { tab = idx },
                                    icon = {
                                        Icon(
                                            icon,
                                            contentDescription = label,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 9.5.sp,
                                            fontFamily = FontFamily.Default,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AppColors.Red,
                                        selectedTextColor = AppColors.Text,
                                        unselectedIconColor = AppColors.TextMuted,
                                        unselectedTextColor = AppColors.TextMuted,
                                        indicatorColor = AppColors.RedSoft
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .background(AppColors.Bg)
                            .padding(innerPadding)
                    ) {
                        when (tab) {
                            0 -> HomeScreen(
                                settings = settings,
                                progress = progress,
                                revisions = revisions,
                                onNavigate = { tab = it }
                            )
                            1 -> StudyScreen(
                                settings = settings,
                                progress = progress,
                                store = store,
                                onProgressChange = {
                                    progress = it
                                    store.saveProgress(it)
                                },
                                onNoteSaved = {
                                    revisions = store.loadRevisions()
                                }
                            )
                            2 -> RevisionScreen(
                                revisions = revisions,
                                onUpdateRevisions = {
                                    revisions = it
                                    store.saveRevisions(it)
                                }
                            )
                            3 -> MethodsScreen()
                            4 -> FitnessScreen(
                                settings = settings,
                                onWorkoutDone = { id ->
                                    val updated = settings.copy(
                                        completedWorkoutsToday = settings.completedWorkoutsToday + id
                                    )
                                    settings = updated
                                    store.saveSettings(updated)
                                    Toast.makeText(this@MainActivity, "ব্যায়াম সম্পন্ন!", Toast.LENGTH_SHORT).show()
                                }
                            )
                            5 -> SettingsScreen(
                                settings = settings,
                                onUpdateSettings = {
                                    settings = it
                                    store.saveSettings(it)
                                },
                                onRequestPermissions = {
                                    val perms = buildList {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            add(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        add(Manifest.permission.CAMERA)
                                    }
                                    permissionLauncher.launch(perms.toTypedArray())
                                },
                                onResetAll = {
                                    store.resetAll()
                                    settings = store.loadSettings()
                                    progress = store.loadProgress()
                                    revisions = store.loadRevisions()
                                    Toast.makeText(this@MainActivity, "সব ডেটা রিসেট হয়েছে", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
