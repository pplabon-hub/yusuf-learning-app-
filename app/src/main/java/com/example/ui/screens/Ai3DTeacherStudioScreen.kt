package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ai.ParallelAgentStatus
import com.example.audio.SpeechTalkBackManager
import com.example.audio.TalkBackListenState
import com.example.audio.VoiceAndMusicEngine
import com.example.data.EvolvedAiLesson
import com.example.data.LearnerProfile
import com.example.data.LocalPreferences
import com.example.data.UiState
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import com.example.viewmodel.AiStreamState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Ai3DTeacherStudioScreen(
    profile: LearnerProfile,
    preferences: LocalPreferences,
    talkBackState: AiStreamState,
    talkBackHistory: List<Pair<String, String>>,
    listenState: TalkBackListenState,
    parallelAgentStatus: ParallelAgentStatus,
    evolvedLessonsState: UiState<List<EvolvedAiLesson>>,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    onSelectVoiceLanguage: (String) -> Unit,
    onSendTalkBack: (String) -> Unit,
    onToggleAutoEvolve: (Boolean) -> Unit,
    onTriggerParallelEvolution: () -> Unit,
    onCompleteEvolvedLesson: (EvolvedAiLesson) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalEditorialColors.current

    var useSpideyDidiAvatar by remember { mutableStateOf(true) }
    var typedInput by remember { mutableStateOf("") }
    var micPermissionError by remember { mutableStateOf<String?>(null) }

    val activeLocaleTag = remember(preferences.voiceLanguage) {
        when (preferences.voiceLanguage) {
            "bn" -> "bn-BD"
            "ar" -> "ar-SA"
            else -> "en-US"
        }
    }

    val startVoiceCapture: () -> Unit = {
        micPermissionError = null
        voiceEngine.stopSpeaking()
        voiceEngine.vibrateGentle(strong = true)
        speechManager.startListening(
            localeTag = activeLocaleTag,
            onFinalTranscript = { spoken ->
                voiceEngine.playTapChime(783.99)
                onSendTalkBack(spoken)
            }
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            micPermissionError = "Microphone permission is required for live voice talk-back. You can also tap any prompt or type below!"
        }
    }

    val onMicTap: () -> Unit = {
        if (listenState is TalkBackListenState.Listening) {
            speechManager.stopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startVoiceCapture()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val evolvedLessons = (evolvedLessonsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "3D AI Teacher & Talk-Back",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "কথা বলো ${profile.childNameBangla} • Self-Evolving Parallel AI Council",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                IconButton(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.playTapChime(659.25)
                        useSpideyDidiAvatar = !useSpideyDidiAvatar
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.surfaceCard)
                        .testTag("switch_3d_avatar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch 3D Character",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Interactive 3D Character Stage with Real-Time Voice Pulse & Parallax Drag
        item {
            Interactive3DTeacherStage(
                useSpideyDidiAvatar = useSpideyDidiAvatar,
                childNameBn = profile.childNameBangla,
                listenState = listenState,
                talkBackState = talkBackState,
                onTapStage = {
                    voiceEngine.vibrateGentle(strong = true)
                    voiceEngine.playTapChime(880.0)
                    voiceEngine.speak(
                        "হ্যালো সোনা ${profile.childNameBangla}! মাইকে ট্যাপ করে আমার সাথে কথা বলো!",
                        "bn-BD"
                    )
                }
            )
        }

        // Real-Time Voice Talk-Back Control Console
        item {
            RealTimeTalkBackConsole(
                voiceLanguage = preferences.voiceLanguage,
                listenState = listenState,
                talkBackState = talkBackState,
                talkBackHistory = talkBackHistory,
                micPermissionError = micPermissionError,
                typedInput = typedInput,
                onTypedInputChange = { typedInput = it },
                onSelectLanguage = {
                    voiceEngine.vibrateGentle()
                    onSelectVoiceLanguage(it)
                },
                onMicTap = onMicTap,
                onSendTyped = {
                    if (typedInput.isNotBlank()) {
                        val msg = typedInput
                        typedInput = ""
                        voiceEngine.vibrateGentle()
                        onSendTalkBack(msg)
                    }
                },
                onQuickPrompt = { prompt ->
                    voiceEngine.vibrateGentle()
                    onSendTalkBack(prompt)
                },
                onReplayVoice = { text ->
                    voiceEngine.speak(text, activeLocaleTag)
                }
            )
        }

        // Parallel Self-Evolving AI Council Panel
        item {
            ParallelAiCouncilCard(
                status = parallelAgentStatus,
                autoEvolveEnabled = preferences.autoEvolveAgents,
                generationCount = evolvedLessons.maxOfOrNull { it.evolutionGeneration }?.toInt() ?: 0,
                onToggleAutoEvolve = {
                    voiceEngine.vibrateGentle()
                    onToggleAutoEvolve(it)
                },
                onTriggerEvolution = {
                    voiceEngine.vibrateGentle(strong = true)
                    voiceEngine.playTapChime(783.99)
                    onTriggerParallelEvolution()
                }
            )
        }

        // Interactive Evolved Micro-Lessons Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evolved AI Micro-Lessons",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF7B2CBF).copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${evolvedLessons.size} Ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF9D4EDD),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (evolvedLessons.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.2.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🚀", fontSize = 40.sp)
                        Text(
                            text = "Launch Your First Self-Evolving Lesson!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap \"Evolve New Technique Now\" above so 3 parallel Gemini AI agents invent a personalized game-lesson just for ${profile.childNameEnglish}!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(evolvedLessons, key = { it.id.ifBlank { "${it.evolutionGeneration}_${it.lessonTitle}" } }) { lesson ->
                EvolvedLessonInteractiveCard(
                    lesson = lesson,
                    childNameBn = profile.childNameBangla,
                    voiceEngine = voiceEngine,
                    onComplete = { onCompleteEvolvedLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun Interactive3DTeacherStage(
    useSpideyDidiAvatar: Boolean,
    childNameBn: String,
    listenState: TalkBackListenState,
    talkBackState: AiStreamState,
    onTapStage: () -> Unit
) {
    val density = LocalDensity.current.density
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }

    val smoothTiltX by animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tilt_x"
    )
    val smoothTiltY by animateFloatAsState(
        targetValue = dragTiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tilt_y"
    )

    val infinite = rememberInfiniteTransition(label = "3d_stage_anim")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "orbit_angle"
    )
    val idleFloatY by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "idle_float"
    )
    val idleYaw by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "idle_yaw"
    )

    val voiceEnergy = when {
        listenState is TalkBackListenState.Listening -> 1f + listenState.rmsLevel * 0.14f
        talkBackState is AiStreamState.Streaming -> 1.07f
        else -> 1f
    }
    val smoothVoiceScale by animateFloatAsState(
        targetValue = voiceEnergy,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "voice_pulse"
    )

    val stageGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1A103D),
            Color(0xFF3A1C71),
            Color(0xFFD76D77),
            Color(0xFFFFAF7B)
        )
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(2.dp, Color(0xFFFFD166).copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(276.dp)
            .testTag("3d_teacher_stage")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        dragTiltX = 0f
                        dragTiltY = 0f
                    },
                    onDragCancel = {
                        dragTiltX = 0f
                        dragTiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragTiltY = (dragTiltY + dragAmount.x * 0.18f).coerceIn(-24f, 24f)
                        dragTiltX = (dragTiltX - dragAmount.y * 0.18f).coerceIn(-20f, 20f)
                    }
                )
            }
            .clickable { onTapStage() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(stageGradient),
            contentAlignment = Alignment.Center
        ) {
            // Animated Multi-Vibrant 3D Orbital Neon Rings & Sparkles
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.48f
                val baseR = size.minDimension * 0.36f * smoothVoiceScale

                // Glowing halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF00F5D4).copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = baseR * 1.45f
                    ),
                    radius = baseR * 1.45f,
                    center = Offset(cx, cy)
                )

                // Dual neon rings
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFFF4D6D),
                            Color(0xFFFFD166),
                            Color(0xFF06D6A0),
                            Color(0xFF118AB2),
                            Color(0xFFFF4D6D)
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = baseR * 1.05f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 5f)
                )

                // Orbiting rainbow energy satellites
                val colors = listOf(
                    Color(0xFFFFD166),
                    Color(0xFF00F5D4),
                    Color(0xFFFF4D6D),
                    Color(0xFF9B5DE5),
                    Color(0xFF00BBF9)
                )
                colors.forEachIndexed { idx, col ->
                    val rad = (orbitAngle + idx * 72f) * PI / 180.0
                    val rx = cx + cos(rad).toFloat() * baseR * 1.24f
                    val ry = cy + sin(rad).toFloat() * baseR * 0.62f
                    drawCircle(color = col.copy(alpha = 0.88f), radius = 9f, center = Offset(rx, ry))
                }
            }

            // 3D Parallax Character Card
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .graphicsLayer {
                        rotationX = smoothTiltX
                        rotationY = smoothTiltY + idleYaw
                        translationY = idleFloatY
                        scaleX = smoothVoiceScale
                        scaleY = smoothVoiceScale
                        cameraDistance = 14f * density
                    }
                    .clip(CircleShape)
                    .border(4.dp, Color.White.copy(alpha = 0.9f), CircleShape)
            ) {
                Image(
                    painter = painterResource(
                        id = if (useSpideyDidiAvatar) R.drawable.img_3d_hero_classroom_1796500517345
                        else R.drawable.img_spider_buddy_card_1796497934738
                    ),
                    contentDescription = "3D Interactive AI Teacher",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Top Live Status Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xCC181715),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val statusColor = when {
                        listenState is TalkBackListenState.Listening -> Color(0xFF06D6A0)
                        talkBackState is AiStreamState.Loading || talkBackState is AiStreamState.Streaming -> Color(0xFFFFD166)
                        else -> Color(0xFFFF6B6B)
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = when {
                            listenState is TalkBackListenState.Listening -> "Listening live..."
                            talkBackState is AiStreamState.Streaming -> "Speaking to $childNameBn..."
                            talkBackState is AiStreamState.Loading -> "Thinking..."
                            else -> if (useSpideyDidiAvatar) "Spidey Didi 3D • Drag to Rotate!" else "Spidey Hero 3D • Drag to Rotate!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun RealTimeTalkBackConsole(
    voiceLanguage: String,
    listenState: TalkBackListenState,
    talkBackState: AiStreamState,
    talkBackHistory: List<Pair<String, String>>,
    micPermissionError: String?,
    typedInput: String,
    onTypedInputChange: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onMicTap: () -> Unit,
    onSendTyped: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onReplayVoice: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val isListening = listenState is TalkBackListenState.Listening
    val micPulse by animateFloatAsState(
        targetValue = if (isListening) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mic_pulse"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.5.dp, if (isListening) Color(0xFF06D6A0) else ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFFFF4D6D))
                    Text("Live Talk-Back Mic", style = MaterialTheme.typography.titleLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("bn" to "বাংলা", "en" to "EN", "ar" to "عربي").forEach { (code, label) ->
                        FilterChip(
                            selected = voiceLanguage == code,
                            onClick = { onSelectLanguage(code) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // Giant Vibrant Talk-Back Microphone Button + Live Waveform
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .scale(micPulse)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isListening) listOf(Color(0xFF06D6A0), Color(0xFF118AB2))
                                else listOf(Color(0xFFFF4D6D), Color(0xFFCC785C))
                            )
                        )
                        .testTag("realtime_talkback_mic")
                        .clickable { onMicTap() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Tap to talk to 3D AI Teacher",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when {
                            isListening -> "Speak now! I'm listening..."
                            talkBackState is AiStreamState.Loading -> "Spidey Didi is thinking..."
                            talkBackState is AiStreamState.Streaming -> "Spidey Didi is talking back!"
                            else -> "Tap the mic & talk to me!"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    if (listenState is TalkBackListenState.Listening) {
                        LiveAudioWaveformBars(rmsLevel = listenState.rmsLevel)
                        if (listenState.partialText.isNotBlank()) {
                            Text(
                                text = "\"${listenState.partialText}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF06D6A0)
                            )
                        }
                    } else {
                        Text(
                            text = "Ask about ABC, বাংলা, Arabic, Numbers, Colors, or a Spider-Hero story!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }

            if (micPermissionError != null) {
                Text(
                    text = micPermissionError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (listenState is TalkBackListenState.Error) {
                Text(
                    text = listenState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Live AI Response Bubble
            val latestReply = when (talkBackState) {
                is AiStreamState.Streaming -> talkBackState.text
                is AiStreamState.Success -> talkBackState.text
                else -> talkBackHistory.lastOrNull()?.second
            }
            AnimatedVisibility(visible = !latestReply.isNullOrBlank() || talkBackState is AiStreamState.Error) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.darkShowcase,
                    border = BorderStroke(1.dp, Color(0xFF06D6A0).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (talkBackState is AiStreamState.Error) {
                            Text(
                                text = talkBackState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFF9B9B)
                            )
                        } else if (!latestReply.isNullOrBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Spidey Didi 3D says:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFD166)
                                )
                                IconButton(
                                    onClick = { onReplayVoice(latestReply) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Replay voice",
                                        tint = Color(0xFF06D6A0)
                                    )
                                }
                            }
                            Text(
                                text = latestReply,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ext.onDarkShowcase
                            )
                        }
                    }
                }
            }

            // Quick Conversation Starter Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val starters = listOf(
                    "🅰️ Teach me ABC!" to "Teach me a fun letter from ABC!",
                    "🐯 বাংলা ছড়া বলো" to "ইউসুফকে একটা মজার বাংলা ছড়া বলো",
                    "🔢 Let's count 1 to 10!" to "Let's count from 1 to 10 like superheroes!",
                    "🕷️ Spidey Story!" to "Tell Yusuf a tiny 2-sentence Spider-Hero learning story!"
                )
                items(starters) { (label, prompt) ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.clickable { onQuickPrompt(prompt) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Text fallback input for quiet rooms or emulators
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = typedInput,
                    onValueChange = onTypedInputChange,
                    placeholder = { Text("Or type to talk back...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onSendTyped,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("send_talkback_text_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send talk-back message", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun LiveAudioWaveformBars(rmsLevel: Float) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "wave_phase"
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val barCount = 14
        val spacing = size.width / barCount
        val barColors = listOf(Color(0xFFFF4D6D), Color(0xFFFFD166), Color(0xFF06D6A0), Color(0xFF118AB2), Color(0xFF9B5DE5))
        for (i in 0 until barCount) {
            val wave = (sin(phase + i * 0.65f) * 0.5f + 0.5f)
            val heightFrac = (0.22f + wave * rmsLevel.coerceIn(0.2f, 1f) * 0.78f).coerceIn(0.2f, 1f)
            val h = size.height * heightFrac
            val x = i * spacing + spacing / 2f
            drawLine(
                color = barColors[i % barColors.size],
                start = Offset(x, (size.height - h) / 2f),
                end = Offset(x, (size.height + h) / 2f),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ParallelAiCouncilCard(
    status: ParallelAgentStatus,
    autoEvolveEnabled: Boolean,
    generationCount: Int,
    onToggleAutoEvolve: (Boolean) -> Unit,
    onTriggerEvolution: () -> Unit
) {
    val ext = LocalEditorialColors.current
    PlasmorphicCard(
        gradientColors = listOf(Color(0xFF180C38), Color(0xFF33156B), Color(0xFF1A1042)),
        cornerRadius = 26.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF00F5D4))
                    Column {
                        Text(
                            text = "Parallel Self-Evolving AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = ext.onDarkShowcase
                        )
                        Text(
                            text = "Generation #$generationCount • 3 Concurrent Gemini Agents",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD166)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Auto", style = MaterialTheme.typography.labelSmall, color = ext.onDarkShowcaseMuted)
                    Switch(
                        checked = autoEvolveEnabled,
                        onCheckedChange = onToggleAutoEvolve,
                        modifier = Modifier.testTag("auto_evolve_studio_switch")
                    )
                }
            }

            // 3 Parallel Agent Status Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AgentLiveRow(
                    title = "Agent 1 • Technique Strategist",
                    statusText = status.strategistStatus,
                    accent = Color(0xFFFF4D6D),
                    isRunning = status.isRunning
                )
                AgentLiveRow(
                    title = "Agent 2 • Micro-Lesson Creator",
                    statusText = status.lessonCreatorStatus,
                    accent = Color(0xFF06D6A0),
                    isRunning = status.isRunning
                )
                AgentLiveRow(
                    title = "Agent 3 • Child Psychology Coach",
                    statusText = status.voiceCoachStatus,
                    accent = Color(0xFFFFD166),
                    isRunning = status.isRunning
                )
            }

            if (status.lastError != null) {
                Text(
                    text = status.lastError,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFF9B9B)
                )
            }

            PlasmorphicBouncyButton(
                onClick = onTriggerEvolution,
                enabled = !status.isRunning,
                gradientColors = listOf(PlasmaViolet, PlasmaPink, PlasmaGold),
                cornerRadius = 18.dp,
                minHeight = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trigger_parallel_evolve_button")
            ) {
                if (status.isRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("3 Parallel Agents Evolving...", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Evolve New Teaching Technique Now", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun AgentLiveRow(
    title: String,
    statusText: String,
    accent: Color,
    isRunning: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF252320),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = Color(0xFFFAF9F5))
                Text(statusText, style = MaterialTheme.typography.bodySmall, color = accent)
            }
            if (isRunning) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = accent, strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun EvolvedLessonInteractiveCard(
    lesson: EvolvedAiLesson,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onComplete: () -> Unit
) {
    val ext = LocalEditorialColors.current
    var selectedIdx by remember(lesson.id) { mutableIntStateOf(-1) }
    var solvedLocally by remember(lesson.id) { mutableStateOf(lesson.completed) }

    LaunchedEffect(lesson.completed) {
        if (lesson.completed) solvedLocally = true
    }

    val accentPalette = listOf(Color(0xFFFF4D6D), Color(0xFF06D6A0), Color(0xFF118AB2), Color(0xFF9B5DE5), Color(0xFFF77F00))
    val cardAccent = accentPalette[(lesson.evolutionGeneration.toInt().coerceAtLeast(1) - 1) % accentPalette.size]

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.surfaceCard,
        border = BorderStroke(1.6.dp, cardAccent.copy(alpha = 0.65f)),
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
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = cardAccent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "GEN #${lesson.evolutionGeneration} • ${lesson.techniqueName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cardAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (solvedLocally) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = ext.success)
                }
            }

            Text(
                text = lesson.lessonTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = lesson.spokenScriptBangla,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = lesson.spokenScriptEnglish,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.speak(lesson.spokenScriptBangla, "bn-BD")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("বাংলা Voice")
                }
                OutlinedButton(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.speak(lesson.spokenScriptEnglish, "en-US")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("English Voice")
                }
            }

            // Interactive 3-Option Mini-Challenge
            Text(
                text = "✨ ${lesson.interactivePrompt}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = cardAccent
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lesson.options.take(3).forEachIndexed { idx, opt ->
                    val isRight = idx == lesson.correctIndex.toInt()
                    val isChosen = selectedIdx == idx
                    val bg by animateColorAsState(
                        targetValue = when {
                            (solvedLocally && isRight) || (isChosen && isRight) -> ext.success.copy(alpha = 0.25f)
                            isChosen && !isRight -> MaterialTheme.colorScheme.error.copy(alpha = 0.20f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        label = "evolved_opt_bg"
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.5.dp, if (isRight && solvedLocally) ext.success else ext.hairline),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clickable(enabled = !solvedLocally) {
                                selectedIdx = idx
                                if (isRight) {
                                    solvedLocally = true
                                    voiceEngine.vibrateGentle(strong = true)
                                    voiceEngine.playSuccessFanfare()
                                    voiceEngine.speak("সাবাশ $childNameBn! দারুণ পেরেছো!", "bn-BD")
                                    onComplete()
                                } else {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playGentleTryAgain()
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (lesson.agentCoachTip.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = ext.accentAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Coach Tip: ${lesson.agentCoachTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }
        }
    }
}
