package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.unit.sp
import com.example.data.AdaptiveLessonPlan
import com.example.data.BadgeStatus
import com.example.data.EvolvedAiLesson
import com.example.data.LearnerProfile
import com.example.data.LearningSessionLog
import com.example.data.LocalPreferences
import com.example.data.UiState
import com.example.data.heroRankForEarnedBadges
import com.example.notifications.StudyReminderManager
import com.example.ui.theme.LocalEditorialColors
import com.example.viewmodel.AiStreamState
import java.util.Locale

internal fun formatReminderTime12h(hour24: Int, minute: Int): String {
    val safeHour = hour24.coerceIn(0, 23)
    val safeMin = minute.coerceIn(0, 59)
    val period = if (safeHour >= 12) "PM" else "AM"
    val hour12 = when {
        safeHour == 0 -> 12
        safeHour > 12 -> safeHour - 12
        else -> safeHour
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, safeMin, period)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    profile: LearnerProfile,
    badgeStatuses: List<BadgeStatus> = emptyList(),
    sessionsState: UiState<List<LearningSessionLog>>,
    aiPlansState: UiState<List<AdaptiveLessonPlan>>,
    evolvedLessonsState: UiState<List<EvolvedAiLesson>>,
    preferences: LocalPreferences,
    planGenState: AiStreamState,
    updateStatusMessage: String?,
    onGenerateAdaptivePlan: () -> Unit,
    onTriggerParallelEvolution: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSaveChildNames: (String, String) -> Unit,
    onSelectVoiceLanguage: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAutoEvolve: (Boolean) -> Unit,
    onToggleReminder: (Boolean, Int, Int) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalEditorialColors.current

    var englishNameInput by remember(profile.childNameEnglish) { mutableStateOf(profile.childNameEnglish) }
    var banglaNameInput by remember(profile.childNameBangla) { mutableStateOf(profile.childNameBangla) }
    var reminderNotice by remember { mutableStateOf<String?>(null) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    val formattedReminderTime = remember(preferences.reminderHour, preferences.reminderMinute) {
        formatReminderTime12h(preferences.reminderHour, preferences.reminderMinute)
    }

    val applyReminderTime: (Int, Int) -> Unit = { hour, minute ->
        onToggleReminder(preferences.reminderEnabled, hour, minute)
        if (preferences.reminderEnabled) {
            StudyReminderManager.scheduleDailyReminder(context, hour, minute)
        }
        val pretty = formatReminderTime12h(hour, minute)
        reminderNotice = if (preferences.reminderEnabled) {
            "Daily study reminder updated to $pretty!"
        } else {
            "Reminder time set to $pretty. Turn the switch on to schedule alerts."
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleReminder(true, preferences.reminderHour, preferences.reminderMinute)
            StudyReminderManager.scheduleDailyReminder(context, preferences.reminderHour, preferences.reminderMinute)
            reminderNotice = "Daily study reminder enabled for $formattedReminderTime!"
        } else {
            reminderNotice = "Notification permission denied. Enable it in Android settings to receive reminders."
        }
    }

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = preferences.reminderHour,
            initialMinute = preferences.reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Choose Study Reminder Time") },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTimePickerDialog = false
                        applyReminderTime(timePickerState.hour, timePickerState.minute)
                    },
                    modifier = Modifier.testTag("confirm_reminder_time_button")
                ) {
                    Text("Save Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val sessions = (sessionsState as? UiState.Success)?.data ?: emptyList()
    val aiPlans = (aiPlansState as? UiState.Success)?.data ?: emptyList()
    val evolvedLessons = (evolvedLessonsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Cloud Sync Status
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Parent Analytics",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${profile.childNameEnglish} (${profile.childNameBangla}) • Cloud Synced",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.accentTeal
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ext.pastelMint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = ext.accentTeal, modifier = Modifier.size(16.dp))
                        Text("Synced", style = MaterialTheme.typography.labelSmall, color = ext.accentTeal)
                    }
                }
            }
        }

        // Animated Multi-Subject Mastery Chart Card
        item {
            SubjectMasteryAnimatedChartCard(profile = profile)
        }

        // Digital Badges Earned Showcase for Parents
        if (badgeStatuses.isNotEmpty()) {
            item {
                val earnedBadges = badgeStatuses.filter { it.isEarned }
                val (rankEn, _) = heroRankForEarnedBadges(earnedBadges.size)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "🏅 Digital Badges Earned",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$rankEn • ${earnedBadges.size} of ${badgeStatuses.size} unlocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.pastelMint
                            ) {
                                Text(
                                    text = "${earnedBadges.size}/${badgeStatuses.size}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ext.accentTeal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(badgeStatuses.sortedByDescending { it.isEarned }, key = { it.badge.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (item.isEarned) item.badge.primaryColor.copy(alpha = 0.16f) else ext.hairline.copy(alpha = 0.25f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (item.isEarned) item.badge.primaryColor.copy(alpha = 0.65f) else ext.hairline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(item.badge.emoji, fontSize = 18.sp)
                                        Column {
                                            Text(
                                                text = item.badge.titleEnglish,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (item.isEarned) MaterialTheme.colorScheme.onSurface else ext.mutedText
                                            )
                                            Text(
                                                text = if (item.isEarned) "Earned ✓" else "${item.currentValue}/${item.badge.targetValue}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (item.isEarned) ext.accentTeal else ext.mutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity Animated Bar Chart
        item {
            RecentSessionsTrendCard(sessions = sessions)
        }

        // Gemini AI Adaptive Lesson Planner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ext.darkShowcase,
                border = BorderStroke(1.2.dp, ext.accentTeal.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ext.accentAmber)
                        Text(
                            text = "Gemini Adaptive Lesson Plan",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ext.onDarkShowcase
                        )
                    }
                    Text(
                        text = "Analyzes ${profile.childNameEnglish}'s real-time speed, stars & recent quiz scores to craft a tailored bilingual plan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onDarkShowcaseMuted
                    )

                    Button(
                        onClick = onGenerateAdaptivePlan,
                        enabled = planGenState !is AiStreamState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_adaptive_plan_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (planGenState is AiStreamState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing Yusuf's Progress...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate New Adaptive Plan")
                        }
                    }

                    if (planGenState is AiStreamState.Error) {
                        Text(
                            text = planGenState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF9B9B)
                        )
                    }

                    val latestPlan = aiPlans.firstOrNull()
                    if (latestPlan != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ext.darkShowcaseElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${latestPlan.title} (${latestPlan.paceLevel})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ext.accentAmber
                                )
                                Text(
                                    text = latestPlan.summaryBangla,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.onDarkShowcase
                                )
                                Text(
                                    text = latestPlan.summaryEnglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onDarkShowcaseMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                latestPlan.recommendedSteps.forEachIndexed { i, step ->
                                    Text(
                                        text = "${i + 1}. $step",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.accentTeal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Autonomous Parallel Self-Evolving AI Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.2.dp, Color(0xFF9B5DE5).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Parallel Self-Evolving AI Council",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "3 concurrent Gemini agents automatically invent fresh early-childhood teaching techniques every 3 milestones and sync them to the 3D AI Studio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    SettingSwitchRow(
                        title = "Autonomous Self-Evolution",
                        subtitle = "Auto-generate new teaching techniques as Yusuf progresses",
                        checked = preferences.autoEvolveAgents,
                        onCheckedChange = onToggleAutoEvolve
                    )
                    OutlinedButton(
                        onClick = onTriggerParallelEvolution,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("parent_trigger_evolution_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run Parallel AI Evolution Now (${evolvedLessons.size} evolved)")
                    }
                    val latestEvolved = evolvedLessons.firstOrNull()
                    if (latestEvolved != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Latest Gen #${latestEvolved.evolutionGeneration}: ${latestEvolved.techniqueName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF9B5DE5)
                                )
                                Text(
                                    text = latestEvolved.agentCoachTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Study Reminders & Content Updates
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Reminders, Updates & Accessibility",
                        style = MaterialTheme.typography.titleLarge
                    )

                    // Study Notification Toggle + Dynamic Clock Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Study Reminder ($formattedReminderTime)", style = MaterialTheme.typography.titleSmall)
                            Text("Gentle push reminder for Yusuf's streak", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Switch(
                            checked = preferences.reminderEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleReminder(true, preferences.reminderHour, preferences.reminderMinute)
                                        StudyReminderManager.scheduleDailyReminder(
                                            context,
                                            preferences.reminderHour,
                                            preferences.reminderMinute
                                        )
                                        reminderNotice = "Daily study reminder enabled for $formattedReminderTime!"
                                    }
                                } else {
                                    onToggleReminder(false, preferences.reminderHour, preferences.reminderMinute)
                                    StudyReminderManager.cancelDailyReminder(context)
                                    reminderNotice = "Daily study reminder turned off."
                                }
                            },
                            modifier = Modifier.testTag("reminder_switch")
                        )
                    }

                    // Quick Time Presets + Interactive Material 3 TimePicker Dialog CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(16, 30, "4:30 PM"),
                            Triple(18, 0, "6:00 PM"),
                            Triple(19, 30, "7:30 PM")
                        ).forEach { (h, m, label) ->
                            FilterChip(
                                selected = preferences.reminderHour == h && preferences.reminderMinute == m,
                                onClick = { applyReminderTime(h, m) },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showTimePickerDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pick_reminder_time_button")
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick Reminder Clock Time ($formattedReminderTime)")
                    }

                    if (preferences.reminderEnabled) {
                        OutlinedButton(
                            onClick = { StudyReminderManager.showReminderNotification(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview Study Notification Now")
                        }
                    }
                    if (reminderNotice != null) {
                        Text(reminderNotice ?: "", style = MaterialTheme.typography.bodySmall, color = ext.accentTeal)
                    }

                    // Sensory Toggles (Night Mode, Music, Haptics)
                    SettingSwitchRow(
                        title = "Night Dark Mode",
                        subtitle = "Warm low-glare obsidian theme for bedtime",
                        checked = preferences.darkMode,
                        onCheckedChange = onToggleDarkMode
                    )
                    SettingSwitchRow(
                        title = "Background Music & Chimes",
                        subtitle = "Gentle music-box melodies & celebration chimes",
                        checked = preferences.musicEnabled,
                        onCheckedChange = onToggleMusic
                    )
                    SettingSwitchRow(
                        title = "Sensory Haptic Feedback",
                        subtitle = "Soft tactile vibration on touch & drag",
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = onToggleHaptics
                    )

                    // Curriculum Update Check
                    OutlinedButton(
                        onClick = onCheckUpdates,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("check_content_updates_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Fresh Content Updates (v${profile.contentVersion})")
                    }
                    if (updateStatusMessage != null) {
                        Text(
                            text = updateStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Child Profile & Voice Persona
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Child Name & Soft Female Voice", style = MaterialTheme.typography.titleLarge)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("bn" to "বাংলা Voice", "en" to "English Voice", "ar" to "العربية").forEach { (code, label) ->
                            FilterChip(
                                selected = preferences.voiceLanguage == code,
                                onClick = { onSelectVoiceLanguage(code) },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = englishNameInput,
                        onValueChange = { englishNameInput = it },
                        label = { Text("Child Name (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = banglaNameInput,
                        onValueChange = { banglaNameInput = it },
                        label = { Text("Child Name (বাংলা)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveChildNames(englishNameInput, banglaNameInput) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Profile to Cloud")
                    }
                }
            }
        }

        // Recent Learning Milestones List
        if (sessions.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Synced Milestones",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(sessions.take(6), key = { it.id.ifBlank { "${it.module}_${it.summary}_${it.starsEarned}" } }) { log ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.summary, style = MaterialTheme.typography.titleSmall)
                            Text("${log.module} • Score ${log.score}%", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Text(
                            text = "+${log.starsEarned} ⭐",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.accentAmber
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("parent_sign_out_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out of Parent Account")
            }
        }
    }
}

@Composable
private fun SubjectMasteryAnimatedChartCard(profile: LearnerProfile) {
    val ext = LocalEditorialColors.current
    var animateTrigger by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateTrigger = true }

    val bars = listOf(
        Triple("ABC", (profile.englishMastered.toFloat() / 26f).coerceIn(0.06f, 1f), Color(0xFFCC785C)),
        Triple("বাংলা", (profile.banglaMastered.toFloat() / 50f).coerceIn(0.06f, 1f), Color(0xFF5DB8A6)),
        Triple("عربي", (profile.arabicMastered.toFloat() / 28f).coerceIn(0.06f, 1f), Color(0xFF4A89C7)),
        Triple("123", (profile.numbersMastered.toFloat() / 20f).coerceIn(0.06f, 1f), Color(0xFFE8A55A)),
        Triple("Color", (profile.colorsMastered.toFloat() / 12f).coerceIn(0.06f, 1f), Color(0xFF9C89B8))
    )

    val animatedValues = bars.map { (_, target, _) ->
        animateFloatAsState(
            targetValue = if (animateTrigger) target else 0f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            label = "bar_fill"
        ).value
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Mastery Progress Chart", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${profile.streakDays}d Streak • ${profile.totalStars} ⭐",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val count = bars.size
                val slotW = size.width / count
                val barW = slotW * 0.48f
                val maxH = size.height - 16f

                // Subtle horizontal guide lines
                for (g in 0..2) {
                    val y = 12f + g * (maxH / 2f)
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.16f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                }

                bars.forEachIndexed { idx, (_, _, color) ->
                    val frac = animatedValues[idx]
                    val h = (maxH * frac).coerceAtLeast(14f)
                    val left = idx * slotW + (slotW - barW) / 2f
                    // Track
                    drawRoundRect(
                        color = color.copy(alpha = 0.14f),
                        topLeft = Offset(left, 8f),
                        size = Size(barW, maxH),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    // Animated Bar
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, 8f + maxH - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                bars.forEach { (label, _, color) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSessionsTrendCard(sessions: List<LearningSessionLog>) {
    val ext = LocalEditorialColors.current
    val recent = sessions.take(7).reversed()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Recent Session Scores", style = MaterialTheme.typography.titleMedium)
            if (recent.isEmpty()) {
                Text(
                    text = "Complete your first letter, quiz, or game with Yusuf to see live animated session charts here!",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val step = size.width / recent.size.coerceAtLeast(1)
                    recent.forEachIndexed { idx, s ->
                        val frac = (s.score.toFloat() / 100f).coerceIn(0.12f, 1f)
                        val barH = size.height * frac
                        drawRoundRect(
                            color = Color(0xFF5DB8A6),
                            topLeft = Offset(idx * step + step * 0.25f, size.height - barH),
                            size = Size(step * 0.5f, barH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val ext = LocalEditorialColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
