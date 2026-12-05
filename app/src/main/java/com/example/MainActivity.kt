package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.GeminiLearningEngine
import com.example.ai.ParallelAiAgentEngine
import com.example.audio.SpeechTalkBackManager
import com.example.audio.VoiceAndMusicEngine
import com.example.data.AppDestination
import com.example.data.CurriculumCatalog
import com.example.data.LearnerProfile
import com.example.data.LearningRepository
import com.example.data.PreferencesRepository
import com.example.data.UiState
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutGoogle
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.FloatingSpiderCompanionOverlay
import com.example.ui.components.PlasmorphicBackdrop
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.SpiderAiCompanionDialog
import com.example.ui.screens.Ai3DTeacherStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.HomeLearnScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.QuizSkinsScreen
import com.example.ui.screens.SongsRhymesScreen
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import com.example.ui.theme.YusufLearnTheme
import com.example.viewmodel.YusufLearnViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration with launch intent BEFORE UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            YusufLearnAppRoot()
        }
    }
}

@Composable
private fun YusufLearnAppRoot() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        YusufLearnTheme(darkTheme = false) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AuthScreen(onAuthSuccess = {})
            }
        }
    } else {
        key(user.uid) {
            AuthenticatedLearningShell(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedLearningShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: YusufLearnViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                YusufLearnViewModel(
                    repository = LearningRepository(db),
                    prefsRepository = PreferencesRepository(app),
                    geminiEngine = GeminiLearningEngine(),
                    parallelAgentEngine = ParallelAiAgentEngine(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val voiceEngine = remember(context) { VoiceAndMusicEngine(context) }
    val speechManager = remember(context) { SpeechTalkBackManager(context) }
    DisposableEffect(voiceEngine, speechManager) {
        onDispose {
            speechManager.release()
            voiceEngine.release()
        }
    }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val aiPlansState by viewModel.aiPlansState.collectAsStateWithLifecycle()
    val evolvedLessonsState by viewModel.evolvedLessonsState.collectAsStateWithLifecycle()
    val companionState by viewModel.companionState.collectAsStateWithLifecycle()
    val talkBackState by viewModel.talkBackState.collectAsStateWithLifecycle()
    val talkBackHistory by viewModel.talkBackHistory.collectAsStateWithLifecycle()
    val parallelAgentStatus by viewModel.parallelAgentStatus.collectAsStateWithLifecycle()
    val listenState by speechManager.listenState.collectAsStateWithLifecycle()
    val planGenState by viewModel.planGenerationState.collectAsStateWithLifecycle()
    val activeIqPuzzle by viewModel.activeIqPuzzle.collectAsStateWithLifecycle()
    val iqAiStatus by viewModel.iqAiStatus.collectAsStateWithLifecycle()
    val celebration by viewModel.celebration.collectAsStateWithLifecycle()
    val updateStatus by viewModel.updateStatusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(prefs.musicEnabled, prefs.hapticsEnabled) {
        voiceEngine.musicEnabled = prefs.musicEnabled
        voiceEngine.hapticsEnabled = prefs.hapticsEnabled
    }

    val profile = (profileState as? UiState.Success)?.data ?: LearnerProfile(userId = currentUserId)
    val activeSkin = remember(profile.selectedSkinId) {
        CurriculumCatalog.spiderHeroSkins.firstOrNull { it.id == profile.selectedSkinId }
            ?: CurriculumCatalog.spiderHeroSkins.first()
    }

    var currentTab by remember { mutableStateOf(AppDestination.HOME) }
    var funSubTab by remember { mutableIntStateOf(0) } // 0 = Songs & Rhymes, 1 = Quiz & Hero Suits
    var showCompanionDialog by remember { mutableStateOf(false) }

    val startVoiceTour: () -> Unit = {
        val tourScript = "হ্যালো সোনা ${profile.childNameBangla}! আমি তোমার থ্রি-ডি স্পাইডি বন্ধু। " +
            "এখানে তুমি ABC, বাংলা বর্ণমালা, আরবি হরফ, সংখ্যা আর রঙের নাম শিখবে এবং আঙুল দিয়ে রংধনু অক্ষর আঁকতে পারবে! " +
            "থ্রি-ডি এ-আই ট্যাবে আমার সাথে সরাসরি কথা বলো, আর আর্কেড ট্যাবে খেলো থ্রি-ডি রেসার আর ওয়েব ব্লাস্টার!"
        voiceEngine.vibrateGentle(strong = true)
        voiceEngine.playSuccessFanfare()
        voiceEngine.speak(tourScript, "bn-BD")
    }

    YusufLearnTheme(darkTheme = prefs.darkMode) {
        val ext = LocalEditorialColors.current

        PlasmorphicBackdrop(isDark = prefs.darkMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                val navItems = listOf(
                    Triple(AppDestination.HOME, Icons.Default.Home, PlasmaPink),
                    Triple(AppDestination.AI_STUDIO, Icons.Default.AutoAwesome, PlasmaViolet),
                    Triple(AppDestination.GAMES, Icons.Default.SportsEsports, PlasmaCyan),
                    Triple(AppDestination.FUN, Icons.Default.MusicNote, PlasmaOrange),
                    Triple(AppDestination.PARENT, Icons.Default.AdminPanelSettings, PlasmaMint)
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = ext.glassSurface
                            ) {
                                navItems.forEach { (dest, icon, accent) ->
                                    val isSelected = currentTab == dest
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.2f else 1f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
                                        label = "rail_scale_${dest.route}"
                                    )
                                    NavigationRailItem(
                                        selected = isSelected,
                                        onClick = {
                                            voiceEngine.vibrateGentle()
                                            voiceEngine.playTapChime(560.0 + dest.ordinal * 65.0)
                                            currentTab = dest
                                        },
                                        icon = {
                                            Icon(
                                                icon,
                                                contentDescription = dest.label,
                                                tint = if (isSelected) accent else ext.mutedText,
                                                modifier = Modifier.scale(iconScale)
                                            )
                                        },
                                        label = { Text(dest.label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) }
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                if (!useNavRail) {
                                    NavigationBar(
                                        containerColor = ext.glassSurface,
                                        tonalElevation = 0.dp,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        navItems.forEach { (dest, icon, accent) ->
                                            val isSelected = currentTab == dest
                                            val iconScale by animateFloatAsState(
                                                targetValue = if (isSelected) 1.24f else 1f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
                                                label = "nav_scale_${dest.route}"
                                            )
                                            NavigationBarItem(
                                                selected = isSelected,
                                                onClick = {
                                                    voiceEngine.vibrateGentle()
                                                    voiceEngine.playTapChime(560.0 + dest.ordinal * 65.0)
                                                    currentTab = dest
                                                },
                                                icon = {
                                                    Icon(
                                                        icon,
                                                        contentDescription = dest.label,
                                                        modifier = Modifier.scale(iconScale)
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        dest.label,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                                        )
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = Color.White,
                                                    selectedTextColor = accent,
                                                    indicatorColor = accent,
                                                    unselectedIconColor = ext.mutedText,
                                                    unselectedTextColor = ext.mutedText
                                                ),
                                                modifier = Modifier.testTag("nav_${dest.route}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.94f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    )) togetherWith fadeOut(tween(150))
                                },
                                label = "main_tab_transition",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) { tab ->
                                when (tab) {
                                    AppDestination.HOME -> HomeLearnScreen(
                                        profile = profile,
                                        preferences = prefs,
                                        activeSkin = activeSkin,
                                        voiceEngine = voiceEngine,
                                        onToggleDarkMode = viewModel::setDarkMode,
                                        onToggleMusic = viewModel::setMusicEnabled,
                                        onStartAppTour = {
                                            startVoiceTour()
                                            showCompanionDialog = true
                                        },
                                        onOpen3DAiStudio = {
                                            currentTab = AppDestination.AI_STUDIO
                                        },
                                        onCompleteLessonItem = { category, label ->
                                            viewModel.recordMilestone(
                                                moduleCode = category.code,
                                                score = 100,
                                                starsEarned = 5,
                                                durationSeconds = 45,
                                                summary = "${profile.childNameEnglish} learned $label",
                                                incrementMasteryCount = true
                                            )
                                        }
                                    )

                                    AppDestination.AI_STUDIO -> Ai3DTeacherStudioScreen(
                                        profile = profile,
                                        preferences = prefs,
                                        talkBackState = talkBackState,
                                        talkBackHistory = talkBackHistory,
                                        listenState = listenState,
                                        parallelAgentStatus = parallelAgentStatus,
                                        evolvedLessonsState = evolvedLessonsState,
                                        voiceEngine = voiceEngine,
                                        speechManager = speechManager,
                                        onSelectVoiceLanguage = viewModel::setVoiceLanguage,
                                        onSendTalkBack = { spokenText ->
                                            viewModel.sendLiveTalkBackMessage(spokenText) { reply ->
                                                val localeTag = when (prefs.voiceLanguage) {
                                                    "bn" -> "bn-BD"
                                                    "ar" -> "ar-SA"
                                                    else -> "en-US"
                                                }
                                                voiceEngine.speak(reply, localeTag)
                                            }
                                        },
                                        onToggleAutoEvolve = viewModel::setAutoEvolveAgents,
                                        onTriggerParallelEvolution = {
                                            viewModel.triggerParallelSelfEvolution(silentBackground = false)
                                        },
                                        onCompleteEvolvedLesson = viewModel::completeEvolvedLesson
                                    )

                                    AppDestination.GAMES -> GamesArcadeScreen(
                                        profile = profile,
                                        activeSkin = activeSkin,
                                        activeIqPuzzle = activeIqPuzzle,
                                        iqAiStatus = iqAiStatus,
                                        voiceEngine = voiceEngine,
                                        onRequestAiIqPuzzle = viewModel::generateAiIqPuzzle,
                                        onNextOfflineIqPuzzle = viewModel::loadNextOfflineIqPuzzle,
                                        onRecordGameWin = { mod, score, stars, summary, levelUpIq ->
                                            viewModel.recordMilestone(
                                                moduleCode = mod,
                                                score = score,
                                                starsEarned = stars,
                                                durationSeconds = 90,
                                                summary = summary,
                                                incrementIqLevel = levelUpIq
                                            )
                                        }
                                    )

                                    AppDestination.FUN -> Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 18.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            PlasmorphicBouncyButton(
                                                onClick = {
                                                    voiceEngine.vibrateGentle()
                                                    voiceEngine.playTapChime(659.25)
                                                    funSubTab = 0
                                                },
                                                gradientColors = if (funSubTab == 0) listOf(PlasmaPink, PlasmaOrange, PlasmaGold)
                                                else listOf(Color(0xFF4A3D6B), Color(0xFF33294F)),
                                                minHeight = 48.dp,
                                                cornerRadius = 16.dp,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("fun_subtab_songs")
                                            ) {
                                                Text(
                                                    "🎵 Songs & Poems",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White
                                                )
                                            }
                                            PlasmorphicBouncyButton(
                                                onClick = {
                                                    voiceEngine.vibrateGentle()
                                                    voiceEngine.playTapChime(783.99)
                                                    funSubTab = 1
                                                },
                                                gradientColors = if (funSubTab == 1) listOf(PlasmaViolet, PlasmaMagenta, PlasmaCyan)
                                                else listOf(Color(0xFF4A3D6B), Color(0xFF33294F)),
                                                minHeight = 48.dp,
                                                cornerRadius = 16.dp,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("fun_subtab_quiz")
                                            ) {
                                                Text(
                                                    "🏆 Quiz & Suits",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (funSubTab == 0) {
                                                SongsRhymesScreen(
                                                    childNameBn = profile.childNameBangla,
                                                    voiceEngine = voiceEngine,
                                                    onSongCompleted = { summary ->
                                                        viewModel.recordMilestone(
                                                            moduleCode = "RHYMES",
                                                            score = 100,
                                                            starsEarned = 10,
                                                            durationSeconds = 75,
                                                            summary = summary
                                                        )
                                                    }
                                                )
                                            } else {
                                                QuizSkinsScreen(
                                                    profile = profile,
                                                    voiceEngine = voiceEngine,
                                                    onQuizCompleted = { pct, stars, summary ->
                                                        viewModel.recordMilestone(
                                                            moduleCode = "QUIZ",
                                                            score = pct,
                                                            starsEarned = stars,
                                                            durationSeconds = 120,
                                                            summary = summary
                                                        )
                                                    },
                                                    onSelectSkin = viewModel::selectSkin
                                                )
                                            }
                                        }
                                    }

                                    AppDestination.PARENT -> ParentDashboardScreen(
                                        profile = profile,
                                        sessionsState = sessionsState,
                                        aiPlansState = aiPlansState,
                                        evolvedLessonsState = evolvedLessonsState,
                                        preferences = prefs,
                                        planGenState = planGenState,
                                        updateStatusMessage = updateStatus,
                                        onGenerateAdaptivePlan = viewModel::generateAdaptiveLessonPlan,
                                        onTriggerParallelEvolution = {
                                            viewModel.triggerParallelSelfEvolution(silentBackground = false)
                                        },
                                        onCheckUpdates = viewModel::checkAndRefreshContentModules,
                                        onSaveChildNames = viewModel::updateChildNames,
                                        onSelectVoiceLanguage = viewModel::setVoiceLanguage,
                                        onToggleDarkMode = viewModel::setDarkMode,
                                        onToggleMusic = viewModel::setMusicEnabled,
                                        onToggleHaptics = viewModel::setHapticsEnabled,
                                        onToggleAutoEvolve = viewModel::setAutoEvolveAgents,
                                        onToggleReminder = viewModel::setReminder,
                                        onSignOut = {
                                            speechManager.stopListening()
                                            voiceEngine.stopMelody()
                                            voiceEngine.stopSpeaking()
                                            signOutGoogle(credentialManager, scope)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3D Floating, hovering, draggable Spider-Hero AI companion across learning & arcade screens
                    if (currentTab != AppDestination.PARENT && currentTab != AppDestination.AI_STUDIO) {
                        FloatingSpiderCompanionOverlay(
                            skin = activeSkin,
                            onTapCompanion = {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playTapChime(783.99)
                                showCompanionDialog = true
                            },
                            onDragStart = {
                                voiceEngine.vibrateGentle()
                            }
                        )
                    }

                    // Rainbow Confetti Celebration Banner at Top
                    Box(modifier = Modifier.align(Alignment.TopCenter)) {
                        CelebrationOverlay(
                            banner = celebration,
                            onDismiss = viewModel::dismissCelebration
                        )
                    }

                    // Plasmorphic Gemini AI Companion Modal
                    if (showCompanionDialog) {
                        SpiderAiCompanionDialog(
                            childNameEn = profile.childNameEnglish,
                            childNameBn = profile.childNameBangla,
                            skin = activeSkin,
                            aiState = companionState,
                            onAskPrompt = { prompt ->
                                voiceEngine.vibrateGentle()
                                viewModel.askSpideyCompanion(prompt) { reply ->
                                    val localeTag = when (prefs.voiceLanguage) {
                                        "bn" -> "bn-BD"
                                        "ar" -> "ar-SA"
                                        else -> "en-US"
                                    }
                                    voiceEngine.speak(reply, localeTag)
                                }
                            },
                            onSpeakText = { text ->
                                val localeTag = when (prefs.voiceLanguage) {
                                    "bn" -> "bn-BD"
                                    "ar" -> "ar-SA"
                                    else -> "en-US"
                                }
                                voiceEngine.speak(text, localeTag)
                            },
                            onStartAppTour = startVoiceTour,
                            onDismiss = { showCompanionDialog = false }
                        )
                    }
                }
            }
        }
    }
}
