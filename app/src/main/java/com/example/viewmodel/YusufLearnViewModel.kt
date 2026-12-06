package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiLearningEngine
import com.example.ai.ParallelAgentStatus
import com.example.ai.ParallelAiAgentEngine
import com.example.data.AdaptiveLessonPlan
import com.example.data.BadgeStatus
import com.example.data.CurriculumCatalog
import com.example.data.EvolvedAiLesson
import com.example.data.IqPuzzleItem
import com.example.data.LearnerProfile
import com.example.data.LearningRepository
import com.example.data.LearningSessionLog
import com.example.data.LocalPreferences
import com.example.data.PreferencesRepository
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "YusufLearnVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class CelebrationBanner(
    val title: String,
    val subtitle: String,
    val starsAdded: Int,
    val badgeEmoji: String? = null,
    val voiceCheerText: String? = null
)

class YusufLearnViewModel(
    private val repository: LearningRepository,
    private val prefsRepository: PreferencesRepository,
    private val geminiEngine: GeminiLearningEngine,
    private val parallelAgentEngine: ParallelAiAgentEngine,
    private val currentUserId: String
) : ViewModel() {

    val preferences: StateFlow<LocalPreferences> = prefsRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = LocalPreferences()
        )

    val profileState: StateFlow<UiState<LearnerProfile>> = repository.observeProfile(currentUserId)
        .map<LearnerProfile?, UiState<LearnerProfile>> { profile ->
            UiState.Success(profile ?: LearnerProfile(userId = currentUserId))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to sync Yusuf's profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val sessionsState: StateFlow<UiState<List<LearningSessionLog>>> = repository.observeSessions(currentUserId)
        .map<List<LearningSessionLog>, UiState<List<LearningSessionLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing sessions", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load learning timeline"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val aiPlansState: StateFlow<UiState<List<AdaptiveLessonPlan>>> = repository.observeAiPlans(currentUserId)
        .map<List<AdaptiveLessonPlan>, UiState<List<AdaptiveLessonPlan>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing AI plans", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load AI plans"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val evolvedLessonsState: StateFlow<UiState<List<EvolvedAiLesson>>> = repository.observeEvolvedLessons(currentUserId)
        .map<List<EvolvedAiLesson>, UiState<List<EvolvedAiLesson>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing evolved lessons", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load self-evolving AI lessons"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private val _companionState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val companionState: StateFlow<AiStreamState> = _companionState.asStateFlow()

    private val _talkBackState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val talkBackState: StateFlow<AiStreamState> = _talkBackState.asStateFlow()

    private val _talkBackHistory = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val talkBackHistory: StateFlow<List<Pair<String, String>>> = _talkBackHistory.asStateFlow()

    private val _parallelAgentStatus = MutableStateFlow(ParallelAgentStatus())
    val parallelAgentStatus: StateFlow<ParallelAgentStatus> = _parallelAgentStatus.asStateFlow()

    private val _planGenerationState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val planGenerationState: StateFlow<AiStreamState> = _planGenerationState.asStateFlow()

    private val _activeIqPuzzle = MutableStateFlow(CurriculumCatalog.offlineIqPuzzles.first())
    val activeIqPuzzle: StateFlow<IqPuzzleItem> = _activeIqPuzzle.asStateFlow()

    private val _iqAiStatus = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val iqAiStatus: StateFlow<AiStreamState> = _iqAiStatus.asStateFlow()

    private val _celebration = MutableStateFlow<CelebrationBanner?>(null)
    val celebration: StateFlow<CelebrationBanner?> = _celebration.asStateFlow()

    private val _updateStatusMessage = MutableStateFlow<String?>(null)
    val updateStatusMessage: StateFlow<String?> = _updateStatusMessage.asStateFlow()

    val badgeStatuses: StateFlow<List<BadgeStatus>> = combine(
        profileState,
        sessionsState
    ) { profState, sessState ->
        val prof = (profState as? UiState.Success)?.data ?: LearnerProfile(userId = currentUserId)
        val sess = (sessState as? UiState.Success)?.data ?: emptyList()
        CurriculumCatalog.evaluateDigitalBadges(prof, sess)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = CurriculumCatalog.evaluateDigitalBadges(LearnerProfile(userId = currentUserId), emptyList())
    )

    private var offlinePuzzleCursor = 0
    private var milestonesSinceEvolution = 0
    private var talkBackJob: Job? = null
    private var companionJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(currentUserId)
        }
        // Automatically detect & celebrate freshly earned digital badges from Firestore syncs
        viewModelScope.launch {
            combine(badgeStatuses, preferences) { statuses, prefs ->
                statuses.filter { it.isEarned && it.badge.id !in prefs.seenBadgeIds }
            }.collect { newlyEarned ->
                if (newlyEarned.isNotEmpty()) {
                    val featured = newlyEarned.first().badge
                    prefsRepository.markBadgesSeen(newlyEarned.map { it.badge.id })
                    _celebration.value = CelebrationBanner(
                        title = "🏅 New Badge: ${featured.titleEnglish}!",
                        subtitle = "${featured.titleBangla} • ${featured.requirementText}",
                        starsAdded = 0,
                        badgeEmoji = featured.emoji,
                        voiceCheerText = featured.celebrationSpeech
                    )
                }
            }
        }
    }

    fun currentProfile(): LearnerProfile {
        return (profileState.value as? UiState.Success)?.data ?: LearnerProfile(userId = currentUserId)
    }

    fun currentSessions(): List<LearningSessionLog> {
        return (sessionsState.value as? UiState.Success)?.data ?: emptyList()
    }

    fun currentEvolvedLessons(): List<EvolvedAiLesson> {
        return (evolvedLessonsState.value as? UiState.Success)?.data ?: emptyList()
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDarkMode(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setHapticsEnabled(enabled) }
    }

    fun setAutoEvolveAgents(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAutoEvolveAgents(enabled) }
    }

    fun markQuizItemForReview(reviewKey: String) {
        if (reviewKey.isBlank()) return
        viewModelScope.launch { prefsRepository.addReviewItem(reviewKey) }
    }

    fun markQuizItemMastered(reviewKey: String) {
        if (reviewKey.isBlank()) return
        viewModelScope.launch { prefsRepository.removeReviewItem(reviewKey) }
    }

    fun setVoiceLanguage(lang: String) {
        viewModelScope.launch {
            prefsRepository.setVoiceLanguage(lang)
            val profile = currentProfile()
            repository.updateChildNamesAndVoice(
                userId = currentUserId,
                englishName = profile.childNameEnglish,
                banglaName = profile.childNameBangla,
                voiceLanguage = lang
            )
        }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { prefsRepository.setReminder(enabled, hour, minute) }
    }

    fun saveStickerRoomLayout(encodedStickers: String, themeId: String) {
        viewModelScope.launch { prefsRepository.saveStickerRoomLayout(encodedStickers, themeId) }
    }

    fun updateChildNames(englishName: String, banglaName: String) {
        viewModelScope.launch {
            repository.updateChildNamesAndVoice(
                userId = currentUserId,
                englishName = englishName,
                banglaName = banglaName,
                voiceLanguage = preferences.value.voiceLanguage
            )
        }
    }

    fun selectSkin(skinId: String) {
        viewModelScope.launch {
            repository.selectSpiderSkin(currentUserId, skinId)
        }
    }

    fun recordMilestone(
        moduleCode: String,
        score: Int,
        starsEarned: Int,
        durationSeconds: Int,
        summary: String,
        incrementMasteryCount: Boolean = false,
        incrementIqLevel: Boolean = false,
        showBanner: Boolean = true
    ) {
        viewModelScope.launch {
            val result = repository.recordLearningMilestone(
                userId = currentUserId,
                currentProfile = currentProfile(),
                moduleCode = moduleCode,
                score = score,
                starsEarned = starsEarned,
                durationSeconds = durationSeconds,
                summary = summary,
                incrementMasteryCount = incrementMasteryCount,
                incrementIqLevel = incrementIqLevel
            )
            result.onSuccess { newlyUnlocked ->
                if (showBanner) {
                    val subtitle = if (newlyUnlocked.isNotEmpty()) {
                        val skin = CurriculumCatalog.spiderHeroSkins.firstOrNull { it.id == newlyUnlocked.first() }
                        "New Suit Unlocked: ${skin?.name ?: "Hero Suit"}!"
                    } else {
                        summary
                    }
                    _celebration.value = CelebrationBanner(
                        title = "সাবাশ ইউসুফ! +$starsEarned Stars!",
                        subtitle = subtitle,
                        starsAdded = starsEarned
                    )
                }
                // Autonomous Self-Evolving Parallel Agents trigger automatically every 3 milestones!
                milestonesSinceEvolution++
                if (preferences.value.autoEvolveAgents && milestonesSinceEvolution >= 3 && !_parallelAgentStatus.value.isRunning) {
                    milestonesSinceEvolution = 0
                    triggerParallelSelfEvolution(silentBackground = true)
                }
            }
        }
    }

    fun sendLiveTalkBackMessage(spokenText: String, onSpeakReply: (String) -> Unit) {
        val clean = spokenText.trim()
        if (clean.isBlank()) return
        talkBackJob?.cancel()
        talkBackJob = viewModelScope.launch {
            _talkBackState.value = AiStreamState.Loading
            try {
                var latest = ""
                parallelAgentEngine.streamLiveTalkBack(
                    spokenByYusuf = clean,
                    historyTurns = _talkBackHistory.value,
                    profile = currentProfile(),
                    languageCode = preferences.value.voiceLanguage
                ).collect { partial ->
                    latest = partial
                    _talkBackState.value = AiStreamState.Streaming(partial)
                }
                if (latest.isNotBlank()) {
                    _talkBackHistory.value = (_talkBackHistory.value + (clean to latest)).takeLast(10)
                    _talkBackState.value = AiStreamState.Success(latest)
                    onSpeakReply(latest)
                } else {
                    _talkBackState.value = AiStreamState.Error("3D Teacher didn't receive a reply. Tap the mic to try again!")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Talk-back timed out", e)
                _talkBackState.value = AiStreamState.Error("Voice talk-back timed out. Tap to retry!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Talk-back failed", e)
                _talkBackState.value = AiStreamState.Error(e.localizedMessage ?: "Talk-back unavailable right now.")
            }
        }
    }

    fun triggerParallelSelfEvolution(silentBackground: Boolean = false) {
        if (_parallelAgentStatus.value.isRunning) return
        viewModelScope.launch {
            _parallelAgentStatus.value = ParallelAgentStatus(
                strategistStatus = "Waking Agent 1...",
                lessonCreatorStatus = "Waking Agent 2...",
                voiceCoachStatus = "Waking Agent 3...",
                isRunning = true,
                lastError = null
            )
            try {
                val evolved = parallelAgentEngine.runParallelSelfEvolution(
                    profile = currentProfile(),
                    recentSessions = currentSessions(),
                    previousLessons = currentEvolvedLessons(),
                    onAgentProgress = { status -> _parallelAgentStatus.value = status }
                )
                repository.saveEvolvedLesson(
                    userId = currentUserId,
                    evolutionGeneration = evolved.evolutionGeneration,
                    techniqueName = evolved.techniqueName,
                    targetModule = evolved.targetModule,
                    lessonTitle = evolved.lessonTitle,
                    spokenScriptBangla = evolved.spokenScriptBangla,
                    spokenScriptEnglish = evolved.spokenScriptEnglish,
                    interactivePrompt = evolved.interactivePrompt,
                    options = evolved.options,
                    correctIndex = evolved.correctIndex,
                    agentCoachTip = evolved.agentCoachTip
                )
                if (!silentBackground) {
                    _celebration.value = CelebrationBanner(
                        title = "AI Evolved! Gen #${evolved.evolutionGeneration}",
                        subtitle = "New Technique: ${evolved.techniqueName}",
                        starsAdded = 5
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Parallel agent evolution timed out", e)
                _parallelAgentStatus.value = ParallelAgentStatus(
                    isRunning = false,
                    lastError = "Parallel agents timed out. Tap Evolve to retry!"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Parallel agent evolution failed", e)
                _parallelAgentStatus.value = ParallelAgentStatus(
                    isRunning = false,
                    lastError = e.localizedMessage ?: "Parallel evolution paused while offline."
                )
            }
        }
    }

    fun completeEvolvedLesson(lesson: EvolvedAiLesson) {
        viewModelScope.launch {
            if (!lesson.completed && lesson.id.isNotBlank()) {
                repository.markEvolvedLessonCompleted(currentUserId, lesson.id)
            }
            recordMilestone(
                moduleCode = lesson.targetModule,
                score = 100,
                starsEarned = 15,
                durationSeconds = 75,
                summary = "Mastered AI Gen #${lesson.evolutionGeneration} (${lesson.techniqueName})",
                incrementMasteryCount = true
            )
        }
    }

    fun askSpideyCompanion(prompt: String, onFinalReply: (String) -> Unit = {}) {
        companionJob?.cancel()
        companionJob = viewModelScope.launch {
            _companionState.value = AiStreamState.Loading
            try {
                var latest = ""
                geminiEngine.streamCompanionGuidance(
                    userPrompt = prompt,
                    profile = currentProfile(),
                    languageCode = preferences.value.voiceLanguage
                ).collect { partial ->
                    latest = partial
                    _companionState.value = AiStreamState.Streaming(partial)
                }
                if (latest.isNotBlank()) {
                    _companionState.value = AiStreamState.Success(latest)
                    onFinalReply(latest)
                } else {
                    _companionState.value = AiStreamState.Error("Spidey didn't hear back yet. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Companion stream timed out", e)
                _companionState.value = AiStreamState.Error("Connection took too long. Try again when online!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Companion stream failed", e)
                _companionState.value = AiStreamState.Error(e.localizedMessage ?: "AI companion unavailable right now.")
            }
        }
    }

    fun generateAdaptiveLessonPlan() {
        viewModelScope.launch {
            _planGenerationState.value = AiStreamState.Loading
            try {
                val plan = geminiEngine.generateAdaptiveLessonPlan(
                    profile = currentProfile(),
                    recentSessions = currentSessions()
                )
                repository.saveAdaptiveLessonPlan(
                    userId = currentUserId,
                    title = plan.title,
                    focusModule = plan.focusModule,
                    summaryBangla = plan.summaryBangla,
                    summaryEnglish = plan.summaryEnglish,
                    recommendedSteps = plan.recommendedSteps,
                    paceLevel = plan.paceLevel
                )
                _planGenerationState.value = AiStreamState.Success(plan.title)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Adaptive plan timed out", e)
                _planGenerationState.value = AiStreamState.Error("AI plan generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Adaptive plan failed", e)
                _planGenerationState.value = AiStreamState.Error(e.localizedMessage ?: "Could not generate adaptive plan.")
            }
        }
    }

    fun loadNextOfflineIqPuzzle() {
        offlinePuzzleCursor = (offlinePuzzleCursor + 1) % CurriculumCatalog.offlineIqPuzzles.size
        _activeIqPuzzle.value = CurriculumCatalog.offlineIqPuzzles[offlinePuzzleCursor]
        _iqAiStatus.value = AiStreamState.Idle
    }

    fun generateAiIqPuzzle() {
        viewModelScope.launch {
            _iqAiStatus.value = AiStreamState.Loading
            try {
                val profile = currentProfile()
                val puzzle = geminiEngine.generateAdaptiveIqPuzzle(
                    profile = profile,
                    iqLevel = profile.iqLevel.toInt().coerceAtLeast(1)
                )
                _activeIqPuzzle.value = puzzle
                _iqAiStatus.value = AiStreamState.Success("Fresh Gemini IQ Puzzle ready!")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "IQ puzzle timed out", e)
                _iqAiStatus.value = AiStreamState.Error("Timed out generating AI puzzle. Offline puzzles are ready!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "IQ puzzle generation failed", e)
                _iqAiStatus.value = AiStreamState.Error(e.localizedMessage ?: "AI puzzle failed; try offline puzzles.")
            }
        }
    }

    fun checkAndRefreshContentModules() {
        viewModelScope.launch {
            _updateStatusMessage.value = "Running parallel self-evolving AI curriculum update..."
            try {
                val profile = currentProfile()
                val nextVersion = if (profile.contentVersion == "1.0.0") "2.0.0" else "2.1.0"
                triggerParallelSelfEvolution(silentBackground = true)
                val plan = geminiEngine.generateAdaptiveLessonPlan(profile, currentSessions())
                repository.saveAdaptiveLessonPlan(
                    userId = currentUserId,
                    title = plan.title,
                    focusModule = plan.focusModule,
                    summaryBangla = plan.summaryBangla,
                    summaryEnglish = plan.summaryEnglish,
                    recommendedSteps = plan.recommendedSteps,
                    paceLevel = plan.paceLevel
                )
                repository.updateContentVersion(currentUserId, nextVersion)
                _updateStatusMessage.value = "Autonomously evolved to Curriculum v$nextVersion with fresh AI techniques!"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Content refresh failed", e)
                _updateStatusMessage.value = "Offline mode active (v${currentProfile().contentVersion}): ${e.localizedMessage ?: "Connect to fetch fresh AI updates."}"
            }
        }
    }
}
