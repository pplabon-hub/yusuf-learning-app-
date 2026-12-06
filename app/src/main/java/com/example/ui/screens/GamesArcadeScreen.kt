package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.BadgeStatus
import com.example.data.IqPuzzleItem
import com.example.data.LearnerProfile
import com.example.data.SpiderHeroSkin
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.StaggeredPlasmaAppear
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import com.example.viewmodel.AiStreamState
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class MiniGameMode { HUB, FRUIT_SLICE, STICKER_ROOM, BADGE_VAULT, HERO_QUIZ, WEB_RACER, WEB_BLASTER, IQ_LAB, MEMORY_MATCH }

@Composable
fun GamesArcadeScreen(
    profile: LearnerProfile,
    activeSkin: SpiderHeroSkin,
    activeIqPuzzle: IqPuzzleItem,
    iqAiStatus: AiStreamState,
    voiceEngine: VoiceAndMusicEngine,
    reviewQueue: Set<String> = emptySet(),
    openQuizSignal: Int = 0,
    openBadgesSignal: Int = 0,
    badgeStatuses: List<BadgeStatus> = emptyList(),
    placedStickersEncoded: String = "",
    playroomThemeId: String = "cozy_room",
    onSaveStickerRoomLayout: (String, String) -> Unit = { _, _ -> },
    onQuizItemMissed: (String) -> Unit = {},
    onQuizItemMastered: (String) -> Unit = {},
    onSelectSkin: (String) -> Unit = {},
    onRequestAiIqPuzzle: () -> Unit,
    onNextOfflineIqPuzzle: () -> Unit,
    onRecordGameWin: (moduleCode: String, score: Int, stars: Int, summary: String, levelUpIq: Boolean) -> Unit
) {
    var mode by remember { mutableStateOf(MiniGameMode.HUB) }

    LaunchedEffect(openQuizSignal) {
        if (openQuizSignal > 0) {
            mode = MiniGameMode.HERO_QUIZ
        }
    }

    LaunchedEffect(openBadgesSignal) {
        if (openBadgesSignal > 0) {
            mode = MiniGameMode.BADGE_VAULT
        }
    }

    if (mode != MiniGameMode.HUB) {
        BackHandler {
            voiceEngine.stopSpeaking()
            mode = MiniGameMode.HUB
        }
    }

    when (mode) {
        MiniGameMode.HUB -> GamesHubContent(
            profile = profile,
            reviewCount = reviewQueue.size,
            earnedBadgesCount = badgeStatuses.count { it.isEarned },
            totalBadgesCount = badgeStatuses.size.coerceAtLeast(16),
            voiceEngine = voiceEngine,
            onSelectGame = { mode = it }
        )
        MiniGameMode.FRUIT_SLICE -> FruitSliceLearnGameScreen(
            childNameBn = profile.childNameBangla,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB },
            onWin = { score, learnedCount ->
                onRecordGameWin(
                    "RACER",
                    score,
                    20,
                    "${profile.childNameEnglish} sliced & learned $learnedCount fruits ($score pts)!",
                    false
                )
            }
        )
        MiniGameMode.STICKER_ROOM -> StickerRewardRoomScreen(
            childNameBn = profile.childNameBangla,
            totalStars = profile.totalStars,
            initialEncodedStickers = placedStickersEncoded,
            initialThemeId = playroomThemeId,
            voiceEngine = voiceEngine,
            onSaveRoomLayout = onSaveStickerRoomLayout,
            onBack = { mode = MiniGameMode.HUB }
        )
        MiniGameMode.BADGE_VAULT -> BadgeVaultScreen(
            childNameBn = profile.childNameBangla,
            badgeStatuses = badgeStatuses,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB }
        )
        MiniGameMode.HERO_QUIZ -> Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        voiceEngine.stopSpeaking()
                        mode = MiniGameMode.HUB
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(LocalEditorialColors.current.surfaceCard)
                        .testTag("quiz_back_to_play_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play Hub")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Back to Play Hub",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                QuizSkinsScreen(
                    profile = profile,
                    voiceEngine = voiceEngine,
                    reviewQueue = reviewQueue,
                    onQuizItemMissed = onQuizItemMissed,
                    onQuizItemMastered = onQuizItemMastered,
                    onQuizCompleted = { pct, stars, summary ->
                        onRecordGameWin("QUIZ", pct, stars, summary, false)
                    },
                    onSelectSkin = onSelectSkin
                )
            }
        }
        MiniGameMode.WEB_RACER -> WebRacer3DTurboScreen(
            childNameBn = profile.childNameBangla,
            skin = activeSkin,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB },
            onWin = { score ->
                onRecordGameWin("RACER", score, 25, "Yusuf conquered 3D Turbo Web-Racer ($score pts)!", false)
            }
        )
        MiniGameMode.WEB_BLASTER -> WebBlasterPopArcadeScreen(
            childNameBn = profile.childNameBangla,
            skin = activeSkin,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB },
            onWin = { score ->
                onRecordGameWin("RACER", score, 20, "Yusuf blasted all cosmic orbs in Web-Blaster ($score pts)!", false)
            }
        )
        MiniGameMode.IQ_LAB -> DailyIqLabScreen(
            childNameBn = profile.childNameBangla,
            iqLevel = profile.iqLevel.toInt(),
            puzzle = activeIqPuzzle,
            aiStatus = iqAiStatus,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB },
            onGenerateAiPuzzle = onRequestAiIqPuzzle,
            onNextOfflinePuzzle = onNextOfflineIqPuzzle,
            onSolved = { summary ->
                onRecordGameWin("IQ_LAB", 100, 15, summary, true)
            }
        )
        MiniGameMode.MEMORY_MATCH -> MemoryMatchGameScreen(
            childNameBn = profile.childNameBangla,
            voiceEngine = voiceEngine,
            onBack = { mode = MiniGameMode.HUB },
            onWin = {
                onRecordGameWin("RACER", 100, 15, "Yusuf matched all multilingual Memory Cards!", false)
            }
        )
    }
}

@Composable
private fun GamesHubContent(
    profile: LearnerProfile,
    reviewCount: Int,
    earnedBadgesCount: Int,
    totalBadgesCount: Int,
    voiceEngine: VoiceAndMusicEngine,
    onSelectGame: (MiniGameMode) -> Unit
) {
    val ext = LocalEditorialColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Spidey's Turbo Arcade",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "খেলতে খেলতে শেখো ${profile.childNameBangla} • ${profile.gamesPlayed} games played • $earnedBadgesCount/$totalBadgesCount Badges",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 25) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.AutoAwesome,
                    badge = "SWIPE & LEARN FRUITS",
                    title = "🍉 Fruit Slice & Learn",
                    subtitle = "Swipe flying mangoes, apples & watermelons with a neon blade to splash juice and learn fruit names in English, বাংলা & Arabic!",
                    gradientColors = listOf(Color(0xFF4A0E2E), Color(0xFFD90429), Color(0xFFFF9F1C)),
                    accentColor = PlasmaGold,
                    buttonGradient = listOf(Color(0xFF06D6A0), PlasmaCyan),
                    testTag = "open_fruit_slice_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playFruitSliceSound()
                        onSelectGame(MiniGameMode.FRUIT_SLICE)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 40) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.Star,
                    badge = "EARNED $earnedBadgesCount / $totalBadgesCount MEDALS",
                    title = "🏅 Hero Digital Badge Vault",
                    subtitle = "Collect shiny digital medals for finishing lessons, games, quizzes & daily streaks — tap any badge to spin and cheer!",
                    gradientColors = listOf(Color(0xFF1D0F42), Color(0xFF5A189A), Color(0xFFE09F3E)),
                    accentColor = PlasmaGold,
                    buttonGradient = listOf(PlasmaGold, PlasmaOrange, PlasmaPink),
                    testTag = "open_badge_vault_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playSuccessFanfare()
                        onSelectGame(MiniGameMode.BADGE_VAULT)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 45) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.AutoAwesome,
                    badge = "NEW • 20 ANIMATED STICKERS",
                    title = "🎨 Sticker & Reward Playroom",
                    subtitle = "Use your earned stars to unlock animated animals, rockets, fruits & flags and decorate Yusuf's cozy 3D playroom, garden, or space sky!",
                    gradientColors = listOf(Color(0xFF3A0CA3), Color(0xFFFF4D8D), Color(0xFFFF9F1C)),
                    accentColor = Color(0xFFFFF3B0),
                    buttonGradient = listOf(PlasmaGold, PlasmaOrange, PlasmaPink),
                    testTag = "open_sticker_room_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playStickerPopSound(1.08)
                        onSelectGame(MiniGameMode.STICKER_ROOM)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 55) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.Star,
                    badge = if (reviewCount > 0) "SMART REVIEW ($reviewCount) • HERO SUITS" else "QUIZ & 3D SPIDER SUITS",
                    title = "🏆 Hero Quiz & Collectible Suits",
                    subtitle = "Win multilingual quizzes with Spidey Smart Review and unlock glowing Spider-Hero suits!",
                    gradientColors = listOf(Color(0xFF240B52), Color(0xFF6A1B9A), Color(0xFF00BBF9)),
                    accentColor = PlasmaGold,
                    buttonGradient = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                    testTag = "open_hero_quiz_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(783.99)
                        onSelectGame(MiniGameMode.HERO_QUIZ)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 85) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.Speed,
                    badge = "3D TURBO RACING • NITRO + GEARS",
                    title = "Web-Racer 3D Turbo Highway",
                    subtitle = "Zoom down a 3D neon synthwave highway! Swipe lanes, fire Nitro Boost, dodge meteors, and catch ABC, বাংলা & Arabic tokens!",
                    gradientColors = listOf(Color(0xFF1A103D), Color(0xFF5A189A), Color(0xFFFF2E93)),
                    accentColor = Color(0xFFFFD166),
                    buttonGradient = listOf(PlasmaOrange, PlasmaPink, PlasmaGold),
                    testTag = "open_web_racer_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(659.25)
                        onSelectGame(MiniGameMode.WEB_RACER)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 100) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.RocketLaunch,
                    badge = "NEW COSMIC ARCADE • COMBO LASER",
                    title = "Web-Blaster Pop Arcade",
                    subtitle = "Tap glowing multilingual balloons to fire Spidey's neon web-laser beam with rainbow explosions and x3 combos!",
                    gradientColors = listOf(Color(0xFF0B1F3A), Color(0xFF005F99), Color(0xFF00C2FF)),
                    accentColor = Color(0xFF00F5D4),
                    buttonGradient = listOf(PlasmaCyan, PlasmaViolet),
                    testTag = "open_web_blaster_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(783.99)
                        onSelectGame(MiniGameMode.WEB_BLASTER)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 160) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.Psychology,
                    badge = "ADAPTIVE AI • IQ TIER ${profile.iqLevel}",
                    title = "Daily IQ Logic Lab",
                    subtitle = "Visual pattern puzzles & brain boosters powered by Gemini AI and instant offline challenges!",
                    gradientColors = listOf(Color(0xFF0D4F4F), Color(0xFF06A77D), Color(0xFF00D68F)),
                    accentColor = Color(0xFFFFF3B0),
                    buttonGradient = listOf(Color(0xFF00C896), PlasmaCyan),
                    testTag = "open_iq_lab_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(880.0)
                        onSelectGame(MiniGameMode.IQ_LAB)
                    }
                )
            }
        }

        item {
            StaggeredPlasmaAppear(delayMillis = 220) {
                VibrantArcadeGameCard(
                    icon = Icons.Default.GridView,
                    badge = "MEMORY & FOCUS",
                    title = "Multilingual Memory Match",
                    subtitle = "Flip glowing neon tiles to pair English, বাংলা বর্ণ, Arabic حروف, and cute animals!",
                    gradientColors = listOf(Color(0xFF560BAD), Color(0xFF9B5DE5), Color(0xFFFF4D8D)),
                    accentColor = Color(0xFFFFD166),
                    buttonGradient = listOf(PlasmaPink, PlasmaViolet, PlasmaCyan),
                    testTag = "open_memory_match_game",
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(987.77)
                        onSelectGame(MiniGameMode.MEMORY_MATCH)
                    }
                )
            }
        }
    }
}

@Composable
private fun VibrantArcadeGameCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    accentColor: Color,
    buttonGradient: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    PlasmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        gradientColors = gradientColors,
        cornerRadius = 26.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(28.dp))
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            PlasmorphicBouncyButton(
                onClick = onClick,
                gradientColors = buttonGradient,
                cornerRadius = 18.dp,
                minHeight = 48.dp
            ) {
                Text(
                    text = "Play Now! 🚀",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }
        }
    }
}

private data class TurboRoadObject(
    val id: Int,
    val lane: Int, // 0, 1, 2
    val depthZ: Float, // 0f = horizon, 1f = player line
    val label: String,
    val isTarget: Boolean
)

private data class RacerSpark(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float
)

@Composable
private fun WebRacer3DTurboScreen(
    childNameBn: String,
    skin: SpiderHeroSkin,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit,
    onWin: (Int) -> Unit
) {
    val ext = LocalEditorialColors.current
    val targets = remember {
        listOf(
            "A" to "Catch A!",
            "অ" to "অ ধরো ইউসুফ!",
            "أ" to "Catch Alif أ!",
            "3" to "Catch Number 3!",
            "B" to "Catch B!",
            "ক" to "ক ধরো ইউসুফ!",
            "⭐" to "Catch the Golden Star!"
        )
    }

    var targetIdx by remember { mutableIntStateOf(0) }
    var playerLane by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var roadPhase by remember { mutableFloatStateOf(0f) }
    var nitroActive by remember { mutableStateOf(false) }
    var nitroTicks by remember { mutableIntStateOf(0) }
    var wonRound by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var nextObjId by remember { mutableIntStateOf(10) }
    var sparks by remember { mutableStateOf<List<RacerSpark>>(emptyList()) }

    val smoothLanePos by animateFloatAsState(
        targetValue = playerLane.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "racer_lane_anim"
    )

    val gear = when {
        nitroActive -> 4
        score >= 70 -> 3
        score >= 30 -> 2
        else -> 1
    }

    val currentTarget = targets[targetIdx]

    var objects by remember {
        mutableStateOf(
            listOf(
                TurboRoadObject(id = 1, lane = 0, depthZ = 0.12f, label = targets[0].first, isTarget = true),
                TurboRoadObject(id = 2, lane = 2, depthZ = -0.35f, label = "☄️", isTarget = false),
                TurboRoadObject(id = 3, lane = 1, depthZ = -0.75f, label = "⚡", isTarget = false)
            )
        )
    }

    LaunchedEffect(targetIdx) {
        if (!wonRound && !gameOver) {
            voiceEngine.speak(currentTarget.second, "bn-BD")
        }
    }

    // 3D Highway 30fps loop (stays continuous across target switches)
    LaunchedEffect(wonRound, gameOver) {
        while (!wonRound && !gameOver) {
            delay(32L)
            if (nitroTicks > 0) {
                nitroTicks--
                if (nitroTicks == 0) nitroActive = false
            }

            val speedMult = when {
                nitroActive -> 1.85f
                gear == 3 -> 1.35f
                gear == 2 -> 1.15f
                else -> 1f
            }
            roadPhase = (roadPhase + 0.055f * speedMult) % 1f

            if (sparks.isNotEmpty()) {
                sparks = sparks.mapNotNull { s ->
                    val nl = s.life - 0.08f
                    if (nl <= 0f) null
                    else s.copy(x = s.x + s.vx, y = s.y + s.vy, life = nl)
                }
            }

            val updated = mutableListOf<TurboRoadObject>()
            for (obj in objects) {
                val nextZ = obj.depthZ + 0.021f * speedMult
                if (nextZ in 0.80f..0.96f && obj.lane == playerLane) {
                    // Emit sparks at player lane
                    val laneCenterX = when (playerLane) {
                        0 -> 0.25f
                        1 -> 0.50f
                        else -> 0.75f
                    }
                    val burstColor = if (obj.isTarget) Color(0xFFFFD166) else Color(0xFFFF4D6D)
                    val newSparks = List(12) { i ->
                        val angle = (i / 12.0) * Math.PI * 2.0
                        RacerSpark(
                            x = laneCenterX,
                            y = 0.80f,
                            vx = cos(angle).toFloat() * 0.015f,
                            vy = sin(angle).toFloat() * 0.015f,
                            color = burstColor,
                            life = 1f
                        )
                    }
                    sparks = (sparks + newSparks).takeLast(36)

                    if (obj.isTarget) {
                        val pts = if (nitroActive) 20 else 15
                        score = (score + pts).coerceAtMost(100)
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playSuccessFanfare()
                        if (score >= 100) {
                            wonRound = true
                            voiceEngine.speak("সাবাশ $childNameBn! টার্বো ওয়েব রেসার জিতে গেছো!", "bn-BD")
                            onWin(score)
                        } else {
                            targetIdx = (targetIdx + 1) % targets.size
                        }
                    } else if (!nitroActive) {
                        lives = (lives - 1).coerceAtLeast(0)
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playGentleTryAgain()
                        if (lives == 0) {
                            gameOver = true
                            voiceEngine.speak("আবার চেষ্টা করো $childNameBn! তুমি পারবে!", "bn-BD")
                        }
                    } else {
                        // Nitro smashes obstacles safely!
                        voiceEngine.playTapChime(880.0)
                    }

                    val nextTargetSym = targets[targetIdx % targets.size].first
                    val busyLanes = updated.filter { it.depthZ < 0.25f }.map { it.lane }.toSet()
                    val candidateLanes = (0..2).filter { it !in busyLanes }.ifEmpty { listOf(0, 1, 2) }
                    updated.add(
                        TurboRoadObject(
                            id = nextObjId++,
                            lane = candidateLanes.random(),
                            depthZ = -0.15f,
                            label = if (obj.isTarget) nextTargetSym else listOf("☄️", "🌩️", "🪨").random(),
                            isTarget = obj.isTarget
                        )
                    )
                } else if (nextZ > 1.08f) {
                    val nextTargetSym = targets[targetIdx % targets.size].first
                    val busyLanes = updated.filter { it.depthZ < 0.25f }.map { it.lane }.toSet()
                    val candidateLanes = (0..2).filter { it !in busyLanes }.ifEmpty { listOf(0, 1, 2) }
                    updated.add(
                        TurboRoadObject(
                            id = nextObjId++,
                            lane = candidateLanes.random(),
                            depthZ = -0.10f,
                            label = if (obj.isTarget) nextTargetSym else listOf("☄️", "🪨").random(),
                            isTarget = obj.isTarget
                        )
                    )
                } else {
                    updated.add(obj.copy(depthZ = nextZ))
                }
            }
            objects = updated
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 102.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // HUD Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.surfaceCard)
                        .testTag("racer_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Arcade")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (nitroActive) "⚡ TURBO NITRO!" else "Gear $gear • Web-Racer 3D",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (nitroActive) Color(0xFF00F5D4) else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = currentTarget.second,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFF4D6D)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "❤️".repeat(lives) + "🖤".repeat((3 - lives).coerceAtLeast(0)),
                    fontSize = 14.sp
                )
                Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFFFD166)) {
                    Text(
                        text = "⭐ $score / 100",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF141413),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 3D Perspective Synthwave Highway Canvas
        Surface(
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(
                2.dp,
                if (nitroActive) Color(0xFF00F5D4) else skin.suitPrimary.copy(alpha = 0.8f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    var accumDrag = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = { accumDrag = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            accumDrag += dragAmount
                            if (accumDrag > 52f && playerLane < 2) {
                                playerLane++
                                accumDrag = 0f
                                voiceEngine.vibrateGentle()
                            } else if (accumDrag < -52f && playerLane > 0) {
                                playerLane--
                                accumDrag = 0f
                                voiceEngine.vibrateGentle()
                            }
                        }
                    )
                }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val horizonYFrac = 0.24f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val hy = h * horizonYFrac

                    // Vibrant Cosmic Horizon Sky
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF120428), Color(0xFF3A0CA3), Color(0xFFF72585)),
                            startY = 0f,
                            endY = hy
                        ),
                        size = Size(w, hy)
                    )
                    // Glowing Sunset Orb on Horizon
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFD166), Color(0xFFFF4D6D).copy(alpha = 0.2f), Color.Transparent),
                            center = Offset(w / 2f, hy),
                            radius = w * 0.26f
                        ),
                        radius = w * 0.26f,
                        center = Offset(w / 2f, hy)
                    )

                    // Ground Floor under horizon
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A103D), Color(0xFF0D0A1B)),
                            startY = hy,
                            endY = h
                        ),
                        topLeft = Offset(0f, hy),
                        size = Size(w, h - hy)
                    )

                    // 3D Converging Trapezoid Highway Surface
                    val topHalfW = w * 0.14f
                    val botHalfW = w * 0.48f
                    val roadPath = Path().apply {
                        moveTo(w / 2f - topHalfW, hy)
                        lineTo(w / 2f + topHalfW, hy)
                        lineTo(w / 2f + botHalfW, h)
                        lineTo(w / 2f - botHalfW, h)
                        close()
                    }
                    drawPath(
                        path = roadPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF282048), Color(0xFF161326)),
                            startY = hy,
                            endY = h
                        )
                    )

                    // Glowing Neon Side Rails
                    val railColor = if (nitroActive) Color(0xFF00F5D4) else Color(0xFFFF4D6D)
                    drawLine(railColor, Offset(w / 2f - topHalfW, hy), Offset(w / 2f - botHalfW, h), strokeWidth = 6f)
                    drawLine(railColor, Offset(w / 2f + topHalfW, hy), Offset(w / 2f + botHalfW, h), strokeWidth = 6f)

                    // 3D Perspective Lane Dividers (between 3 lanes)
                    listOf(-1f / 3f, 1f / 3f).forEach { laneSplit ->
                        val topX = w / 2f + topHalfW * laneSplit
                        val botX = w / 2f + botHalfW * laneSplit
                        for (seg in 0 until 8) {
                            val zStart = ((seg / 8f) + roadPhase * (1f / 8f)) % 1f
                            val zEnd = (zStart + 0.06f).coerceAtMost(1f)
                            val pStart = zStart * zStart
                            val pEnd = zEnd * zEnd
                            val sx = topX + (botX - topX) * pStart
                            val sy = hy + (h - hy) * pStart
                            val ex = topX + (botX - topX) * pEnd
                            val ey = hy + (h - hy) * pEnd
                            drawLine(
                                color = Color(0xFFFFD166).copy(alpha = 0.25f + pStart * 0.65f),
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = 2.5f + pStart * 5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Player 3D Spider-Hovercar with Thruster Glow
                    val laneOffset = (smoothLanePos - 1f) * 0.64f
                    val carX = w / 2f + botHalfW * laneOffset * 0.85f
                    val carY = h * 0.84f

                    // Nitro / Engine Exhaust Flame
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (nitroActive) Color(0xFF00F5D4) else Color(0xFFFFD166),
                                Color.Transparent
                            ),
                            center = Offset(carX, carY + 34f),
                            radius = if (nitroActive) 68f else 42f
                        ),
                        radius = if (nitroActive) 68f else 42f,
                        center = Offset(carX, carY + 34f)
                    )

                    // Car Chassis
                    drawRoundRect(
                        color = skin.suitPrimary,
                        topLeft = Offset(carX - 38f, carY - 34f),
                        size = Size(76f, 68f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Windshield Visor
                    drawRoundRect(
                        color = skin.eyeGlow,
                        topLeft = Offset(carX - 24f, carY - 22f),
                        size = Size(48f, 22f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Racing Stripes
                    drawLine(
                        color = Color.White.copy(alpha = 0.8f),
                        start = Offset(carX, carY - 34f),
                        end = Offset(carX, carY + 34f),
                        strokeWidth = 4f
                    )

                    // Catch / Crash Sparks
                    sparks.forEach { s ->
                        drawCircle(
                            color = s.color.copy(alpha = s.life.coerceIn(0f, 1f)),
                            radius = 9f * s.life,
                            center = Offset(s.x * w, s.y * h)
                        )
                    }
                }

                // 3D Perspective-Scaled Approaching Tokens & Meteors
                objects.filter { it.depthZ >= 0f }.forEach { obj ->
                    val z = obj.depthZ.coerceIn(0f, 1.05f)
                    val persp = z * z
                    val laneNorm = (obj.lane - 1) * 0.64f
                    val topHalf = widthPx * 0.14f
                    val botHalf = widthPx * 0.48f
                    val halfRoadAtZ = topHalf + (botHalf - topHalf) * persp
                    val cx = widthPx / 2f + halfRoadAtZ * laneNorm
                    val cy = heightPx * horizonYFrac + heightPx * (1f - horizonYFrac) * persp
                    val badgeSizeDp = (28f + persp * 40f).dp
                    val halfPx = with(LocalDensity.current) { (badgeSizeDp / 2).toPx() }

                    Surface(
                        shape = CircleShape,
                        color = if (obj.isTarget) Color(0xFFFF4D6D) else Color(0xFF2D2A3E),
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (obj.isTarget) Color(0xFFFFD166) else Color(0xFF9B5DE5)
                        ),
                        modifier = Modifier
                            .offset { IntOffset((cx - halfPx).roundToInt(), (cy - halfPx).roundToInt()) }
                            .size(badgeSizeDp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = obj.label,
                                fontSize = (13f + persp * 17f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }

                if (wonRound || gameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xDE120428)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(if (wonRound) "🏆🔥" else "🚀💪", fontSize = 56.sp)
                            Text(
                                text = if (wonRound) "3D Turbo Champion!" else "Great Race, Try Again!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (wonRound) "+25 Stars added for $childNameBn!" else "Dodge meteors or press Nitro to smash right through!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFD166),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    score = 0
                                    lives = 3
                                    targetIdx = 0
                                    wonRound = false
                                    gameOver = false
                                    nitroActive = false
                                    nitroTicks = 0
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D6D))
                            ) {
                                Text("Race Again!", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Steering Pads + Nitro Boost Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("⬅️", "⬆️", "➡️").forEachIndexed { laneIdx, arrow ->
                val active = playerLane == laneIdx
                Button(
                    onClick = {
                        playerLane = laneIdx
                        voiceEngine.vibrateGentle()
                        voiceEngine.playTapChime(480.0 + laneIdx * 90.0)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("racer_lane_$laneIdx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) Color(0xFFFF4D6D) else ext.surfaceCard,
                        contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(arrow, fontSize = 20.sp)
                }
            }
            Button(
                onClick = {
                    nitroActive = true
                    nitroTicks = 75
                    voiceEngine.vibrateGentle(strong = true)
                    voiceEngine.playTapChime(987.77)
                },
                modifier = Modifier
                    .weight(1.25f)
                    .height(54.dp)
                    .testTag("racer_nitro_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (nitroActive) Color(0xFF00F5D4) else Color(0xFF9B5DE5),
                    contentColor = if (nitroActive) Color(0xFF141413) else Color.White
                )
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("NITRO", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun DailyIqLabScreen(
    childNameBn: String,
    iqLevel: Int,
    puzzle: IqPuzzleItem,
    aiStatus: AiStreamState,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit,
    onGenerateAiPuzzle: () -> Unit,
    onNextOfflinePuzzle: () -> Unit,
    onSolved: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    var selectedOption by remember(puzzle.id) { mutableIntStateOf(-1) }
    var solved by remember(puzzle.id) { mutableStateOf(false) }

    LaunchedEffect(puzzle.id) {
        voiceEngine.speak(puzzle.promptBangla, "bn-BD")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ext.surfaceCard)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Games")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Daily IQ Logic Lab", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Adaptive Tier $iqLevel • ${if (puzzle.sourceAi) "Gemini AI Puzzle" else "Offline Logic Pack"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.accentTeal
                        )
                    }
                }
                Icon(Icons.Default.Extension, contentDescription = null, tint = ext.accentTeal)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        onGenerateAiPuzzle()
                    },
                    enabled = aiStatus !is AiStreamState.Loading,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("generate_ai_iq_puzzle_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (aiStatus is AiStreamState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Creating...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Gemini IQ Puzzle")
                    }
                }
                OutlinedButton(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        onNextOfflinePuzzle()
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Next offline puzzle")
                }
            }
            if (aiStatus is AiStreamState.Error) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = aiStatus.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.5.dp, ext.accentTeal.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = puzzle.promptBangla,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = puzzle.promptEnglish,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        puzzle.sequence.forEach { token ->
                            val isQuestion = token == "?"
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isQuestion) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isQuestion) MaterialTheme.colorScheme.primary else ext.hairline
                                ),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isQuestion && solved) {
                                            puzzle.options.getOrNull(puzzle.correctIndex) ?: token
                                        } else {
                                            token
                                        },
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        puzzle.options.forEachIndexed { idx, opt ->
                            val isChosen = selectedOption == idx
                            val isRight = idx == puzzle.correctIndex
                            val bg by animateColorAsState(
                                targetValue = when {
                                    isChosen && isRight -> ext.success.copy(alpha = 0.25f)
                                    isChosen && !isRight -> MaterialTheme.colorScheme.error.copy(alpha = 0.20f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                label = "iq_opt_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = bg,
                                border = BorderStroke(
                                    2.dp,
                                    if (isChosen && isRight) ext.success else ext.hairline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .testTag("iq_option_$idx")
                                    .clickable(enabled = !solved) {
                                        selectedOption = idx
                                        if (isRight) {
                                            solved = true
                                            voiceEngine.vibrateGentle(strong = true)
                                            voiceEngine.playSuccessFanfare()
                                            voiceEngine.speak("সাবাশ $childNameBn! একদম সঠিক উত্তর!", "bn-BD")
                                            onSolved("Solved IQ Tier $iqLevel logic puzzle!")
                                        } else {
                                            voiceEngine.vibrateGentle()
                                            voiceEngine.playGentleTryAgain()
                                            voiceEngine.speak("আরেকবার ভেবে দেখো $childNameBn!", "bn-BD")
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = opt, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (solved) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.pastelMint,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🎉 ${puzzle.explanation}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onNextOfflinePuzzle,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Next Logic Challenge")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class MemoryTile(
    val id: Int,
    val symbol: String,
    val matched: Boolean = false,
    val revealed: Boolean = false
)

@Composable
private fun MemoryMatchGameScreen(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit,
    onWin: () -> Unit
) {
    val ext = LocalEditorialColors.current
    val baseSymbols = remember { listOf("🍎", "অ", "أ", "⭐", "🦋", "🌙") }
    var tiles by remember {
        mutableStateOf(
            (baseSymbols + baseSymbols).shuffled().mapIndexed { idx, sym ->
                MemoryTile(id = idx, symbol = sym)
            }
        )
    }
    var firstIdx by remember { mutableIntStateOf(-1) }
    var secondIdx by remember { mutableIntStateOf(-1) }
    var checking by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(checking) {
        if (checking && firstIdx >= 0 && secondIdx >= 0) {
            delay(650L)
            val a = tiles[firstIdx]
            val b = tiles[secondIdx]
            tiles = tiles.mapIndexed { idx, tile ->
                if (idx == firstIdx || idx == secondIdx) {
                    if (a.symbol == b.symbol) tile.copy(matched = true, revealed = true)
                    else tile.copy(revealed = false)
                } else tile
            }
            if (a.symbol == b.symbol) {
                voiceEngine.vibrateGentle(strong = true)
                voiceEngine.playTapChime(880.0)
            }
            firstIdx = -1
            secondIdx = -1
            checking = false

            if (tiles.all { it.matched } && !completed) {
                completed = true
                voiceEngine.playSuccessFanfare()
                voiceEngine.speak("সাবাশ $childNameBn! সবগুলো কার্ড মিলিয়ে ফেলেছো!", "bn-BD")
                onWin()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.surfaceCard)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Games")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Memory Match", style = MaterialTheme.typography.titleLarge)
                    Text("Find all 6 matching pairs!", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                }
            }
            IconButton(
                onClick = {
                    tiles = (baseSymbols + baseSymbols).shuffled().mapIndexed { idx, sym ->
                        MemoryTile(id = idx, symbol = sym)
                    }
                    firstIdx = -1
                    secondIdx = -1
                    checking = false
                    completed = false
                }
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Restart Memory Match")
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val tile = tiles[idx]
                        val flipScale by animateFloatAsState(
                            targetValue = if (tile.revealed || tile.matched) 1.04f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "tile_scale"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .scale(flipScale)
                                .clickable(enabled = !checking && !tile.revealed && !tile.matched) {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playTapChime(587.33)
                                    tiles = tiles.mapIndexed { i, t ->
                                        if (i == idx) t.copy(revealed = true) else t
                                    }
                                    if (firstIdx == -1) {
                                        firstIdx = idx
                                    } else {
                                        secondIdx = idx
                                        checking = true
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                tile.matched -> ext.pastelMint
                                tile.revealed -> ext.pastelButter
                                else -> ext.surfaceCard
                            },
                            border = BorderStroke(
                                1.5.dp,
                                if (tile.matched) ext.success else ext.hairline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (tile.revealed || tile.matched) tile.symbol else "🕸️",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
