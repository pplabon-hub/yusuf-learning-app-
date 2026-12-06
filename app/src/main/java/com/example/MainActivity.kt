package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.PlasmorphicBackdrop
import com.example.ui.components.PlasmorphicSpringNavTab
import com.example.ui.screens.Ai3DTeacherStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.HomeLearnScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaMint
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

        // Mandatory App Check configuration with launch intent BEFORE UI, ViewModels, or Firebase calls.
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
    val talkBackState by viewModel.talkBackState.collectAsStateWithLifecycle()
    val talkBackHistory by viewModel.talkBackHistory.collectAsStateWithLifecycle()
    val parallelAgentStatus by viewModel.parallelAgentStatus.collectAsStateWithLifecycle()
    val listenState by speechManager.listenState.collectAsStateWithLifecycle()
    val planGenState by viewModel.planGenerationState.collectAsStateWithLifecycle()
    val activeIqPuzzle by viewModel.activeIqPuzzle.collectAsStateWithLifecycle()
    val iqAiStatus by viewModel.iqAiStatus.collectAsStateWithLifecycle()
    val celebration by viewModel.celebration.collectAsStateWithLifecycle()
    val badgeStatuses by viewModel.badgeStatuses.collectAsStateWithLifecycle()
    val updateStatus by viewModel.updateStatusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(prefs.musicEnabled, prefs.hapticsEnabled) {
        voiceEngine.musicEnabled = prefs.musicEnabled
        voiceEngine.hapticsEnabled = prefs.hapticsEnabled
    }

    LaunchedEffect(celebration) {
        val cheer = celebration?.voiceCheerText
        if (!cheer.isNullOrBlank()) {
            voiceEngine.vibrateGentle(strong = true)
            voiceEngine.playSuccessFanfare()
            val locale = if (cheer.any { it in '\u0980'..'\u09FF' }) "bn-BD" else "en-US"
            voiceEngine.speak(cheer, locale)
        }
    }

    val profile = (profileState as? UiState.Success)?.data ?: LearnerProfile(userId = currentUserId)
    val activeSkin = remember(profile.selectedSkinId) {
        CurriculumCatalog.spiderHeroSkins.firstOrNull { it.id == profile.selectedSkinId }
            ?: CurriculumCatalog.spiderHeroSkins.first()
    }

    var currentTab by remember { mutableStateOf(AppDestination.HOME) }
    var openQuizSignal by remember { mutableIntStateOf(0) }
    var openBadgesSignal by remember { mutableIntStateOf(0) }

    val startVoiceTour: () -> Unit = {
        val tourScript = "হ্যালো সোনা ${profile.childNameBangla}! আমি তোমার থ্রি-ডি স্পাইডি বন্ধু। " +
            "এখানে তুমি ABC, বাংলা ৫০টি বর্ণ, আরবি, সংখ্যা, রঙ, দেশের পতাকা আর ফল কাটার খেলা খেলবে!"
        voiceEngine.vibrateGentle(strong = true)
        voiceEngine.playSuccessFanfare()
        voiceEngine.speak(tourScript, "bn-BD")
    }

    YusufLearnTheme(darkTheme = prefs.darkMode) {
        val ext = LocalEditorialColors.current

        PlasmorphicBackdrop(isDark = prefs.darkMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                // Streamlined 4-Tab Clean Navigation Architecture
                val navItems = listOf(
                    Triple(AppDestination.HOME, Icons.Default.Home, PlasmaPink),
                    Triple(AppDestination.GAMES, Icons.Default.SportsEsports, PlasmaCyan),
                    Triple(AppDestination.AI_STUDIO, Icons.Default.AutoAwesome, PlasmaViolet),
                    Triple(AppDestination.PARENT, Icons.Default.AdminPanelSettings, PlasmaMint)
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            Surface(
                                color = ext.glassSurface,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(92.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    navItems.forEachIndexed { idx, (dest, icon, accent) ->
                                        PlasmorphicSpringNavTab(
                                            label = dest.label,
                                            icon = icon,
                                            selected = currentTab == dest,
                                            accentColor = accent,
                                            onClick = {
                                                voiceEngine.vibrateGentle()
                                                voiceEngine.playTabPop(0.92 + idx * 0.12)
                                                currentTab = dest
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("nav_${dest.route}")
                                        )
                                    }
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                if (!useNavRail) {
                                    // Floating Glass Spring-Animated 4-Tab Bar (95% press-down, spring-back!)
                                    Surface(
                                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                                        color = ext.glassSurface,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = if (prefs.darkMode) 0.16f else 0.72f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            navItems.forEachIndexed { idx, (dest, icon, accent) ->
                                                PlasmorphicSpringNavTab(
                                                    label = dest.label,
                                                    icon = icon,
                                                    selected = currentTab == dest,
                                                    accentColor = accent,
                                                    onClick = {
                                                        voiceEngine.vibrateGentle()
                                                        voiceEngine.playTabPop(0.92 + idx * 0.12)
                                                        currentTab = dest
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("nav_${dest.route}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    (fadeIn(tween(170)) + scaleIn(
                                        initialScale = 0.97f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )) togetherWith fadeOut(tween(120))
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
                                        speechManager = speechManager,
                                        listenState = listenState,
                                        onToggleDarkMode = viewModel::setDarkMode,
                                        onToggleMusic = viewModel::setMusicEnabled,
                                        onStartAppTour = startVoiceTour,
                                        onOpen3DAiStudio = {
                                            currentTab = AppDestination.AI_STUDIO
                                        },
                                        onOpenReviewQuiz = {
                                            openQuizSignal++
                                            currentTab = AppDestination.GAMES
                                        },
                                        badgeStatuses = badgeStatuses,
                                        onOpenBadgeVault = {
                                            openBadgesSignal++
                                            currentTab = AppDestination.GAMES
                                        },
                                        onCompleteLessonItem = { category, label ->
                                            val firestoreModule = if (category == com.example.data.LearningCategory.FLAGS) "IQ_LAB" else category.code
                                            viewModel.recordMilestone(
                                                moduleCode = firestoreModule,
                                                score = 100,
                                                starsEarned = 5,
                                                durationSeconds = 45,
                                                summary = "${profile.childNameEnglish} learned $label",
                                                incrementMasteryCount = category.code in setOf("ENGLISH", "BANGLA", "ARABIC", "NUMBERS", "COLORS")
                                            )
                                        },
                                        onPronunciationBonus = { category, label ->
                                            val firestoreModule = if (category == com.example.data.LearningCategory.FLAGS) "IQ_LAB" else category.code
                                            viewModel.recordMilestone(
                                                moduleCode = firestoreModule,
                                                score = 100,
                                                starsEarned = 10,
                                                durationSeconds = 40,
                                                summary = "${profile.childNameEnglish} said $label aloud!",
                                                incrementMasteryCount = category.code in setOf("ENGLISH", "BANGLA", "ARABIC", "NUMBERS", "COLORS")
                                            )
                                        }
                                    )

                                    AppDestination.GAMES -> GamesArcadeScreen(
                                        profile = profile,
                                        activeSkin = activeSkin,
                                        activeIqPuzzle = activeIqPuzzle,
                                        iqAiStatus = iqAiStatus,
                                        voiceEngine = voiceEngine,
                                        reviewQueue = prefs.reviewQueue,
                                        openQuizSignal = openQuizSignal,
                                        openBadgesSignal = openBadgesSignal,
                                        badgeStatuses = badgeStatuses,
                                        placedStickersEncoded = prefs.placedStickersEncoded,
                                        playroomThemeId = prefs.playroomThemeId,
                                        onSaveStickerRoomLayout = viewModel::saveStickerRoomLayout,
                                        onQuizItemMissed = viewModel::markQuizItemForReview,
                                        onQuizItemMastered = viewModel::markQuizItemMastered,
                                        onSelectSkin = viewModel::selectSkin,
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

                                    AppDestination.PARENT -> ParentDashboardScreen(
                                        profile = profile,
                                        badgeStatuses = badgeStatuses,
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

                    // Rainbow Confetti Celebration Banner at Top
                    Box(modifier = Modifier.align(Alignment.TopCenter)) {
                        CelebrationOverlay(
                            banner = celebration,
                            onDismiss = viewModel::dismissCelebration
                        )
                    }
                }
            }
        }
    }
}
