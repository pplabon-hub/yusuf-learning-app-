package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CurriculumCatalog
import com.example.data.PhonicsTile
import com.example.data.PhonicsWordChallenge
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.PlasmorphicSpringSegmentTab
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class TrayPhonicsTile(
    val uniqueIndex: Int,
    val tile: PhonicsTile,
    val used: Boolean
)

/**
 * Computes deterministic non-identity scramble order for phonics tiles so kids always get a
 * fun puzzle to assemble without tiles already sitting in exact left-to-right order.
 */
internal fun scramblePhonicsIndices(size: Int, seed: Int): List<Int> {
    if (size <= 1) return List(size) { it }
    val base = (0 until size).toMutableList()
    val shift = (seed % (size - 1)) + 1
    val rotated = List(size) { i -> base[(i + shift) % size] }
    return if (rotated == base) base.reversed() else rotated
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhonicsWordBuilderScreen(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onWordBuilt: (isBangla: Boolean, wordLabel: String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val scope = rememberCoroutineScope()

    // 0 = English CVC Blending, 1 = Bangla Word & Kar-Chinha Blending
    var modeTab by remember { mutableIntStateOf(0) }
    val wordList = remember(modeTab) {
        if (modeTab == 0) CurriculumCatalog.englishPhonicsWords else CurriculumCatalog.banglaPhonicsWords
    }
    var wordIndex by remember(modeTab) { mutableIntStateOf(0) }
    val challenge: PhonicsWordChallenge = wordList[wordIndex % wordList.size]

    var placedCount by remember(challenge.id) { mutableIntStateOf(0) }
    var trayTiles by remember(challenge.id) {
        val order = scramblePhonicsIndices(challenge.tiles.size, challenge.id.hashCode().and(0x7FFFFFFF))
        mutableStateOf(
            order.map { origIdx ->
                TrayPhonicsTile(
                    uniqueIndex = origIdx,
                    tile = challenge.tiles[origIdx],
                    used = false
                )
            }
        )
    }
    var hintMessage by remember(challenge.id) {
        mutableStateOf(
            if (challenge.isBangla) "অক্ষর ট্যাপ করো বা উপরে টেনে শব্দ বানাও!"
            else "Tap or drag tiles up to snap the word together!"
        )
    }
    var wordCompleted by remember(challenge.id) { mutableStateOf(false) }

    val wiggleOffset = remember { Animatable(0f) }

    val pulseAnim = rememberInfiniteTransition(label = "slot_pulse")
    val activeSlotPulseState = pulseAnim.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "slot_scale"
    )

    LaunchedEffect(challenge.id) {
        val prompt = if (challenge.isBangla) {
            "চলো শব্দ বানাই $childNameBn! ${challenge.word}!"
        } else {
            "Let's build the word ${challenge.word}, Yusuf!"
        }
        voiceEngine.speak(prompt, challenge.spokenLocale)
    }

    fun attemptSnapTile(trayItem: TrayPhonicsTile) {
        if (wordCompleted || trayItem.used) return
        val expectedTile = challenge.tiles.getOrNull(placedCount) ?: return

        if (trayItem.tile.symbol == expectedTile.symbol) {
            // Magnetic Snap Match!
            val nextPlaced = placedCount + 1
            placedCount = nextPlaced
            trayTiles = trayTiles.map {
                if (it.uniqueIndex == trayItem.uniqueIndex) it.copy(used = true) else it
            }
            voiceEngine.vibrateGentle(strong = true)
            voiceEngine.playMagneticSnapSound(pitchMultiplier = 0.92 + nextPlaced * 0.12)

            if (nextPlaced >= challenge.tiles.size) {
                wordCompleted = true
                hintMessage = if (challenge.isBangla) {
                    "🎉 শাবাশ $childNameBn! তৈরি হলো \"${challenge.word}\"!"
                } else {
                    "🎉 Amazing! You blended \"${challenge.word}\" (${challenge.meaning})!"
                }
                voiceEngine.playSuccessFanfare()
                voiceEngine.speak(challenge.fullSpokenCelebration, challenge.spokenLocale)
                onWordBuilt(challenge.isBangla, "${challenge.word} (${challenge.meaning})")
            } else {
                voiceEngine.speak(trayItem.tile.spokenSound, trayItem.tile.speechLocale)
                hintMessage = if (challenge.isBangla) {
                    "✨ দারুণ! \"${trayItem.tile.symbol}\" বসেছে — পরের অক্ষর কোনটি?"
                } else {
                    "✨ Nice snap! \"${trayItem.tile.symbol}\" says \"${trayItem.tile.spokenSound}\" — what comes next?"
                }
            }
        } else {
            // Zero-failure gentle coaching
            voiceEngine.vibrateGentle()
            voiceEngine.playGentleTryAgain()
            val coachSpeak = if (challenge.isBangla) {
                "আবার দেখো সোনা! প্রথমে ${expectedTile.spokenSound} দাও!"
            } else {
                "Almost! Listen for ${expectedTile.spokenSound}!"
            }
            hintMessage = if (challenge.isBangla) {
                "💡 ইঙ্গিত: পরের ঘরে \"${expectedTile.symbol}\" (${expectedTile.spokenSound}) বসবে!"
            } else {
                "💡 Hint: Try the tile \"${expectedTile.symbol}\" (${expectedTile.spokenSound})!"
            }
            voiceEngine.speak(coachSpeak, challenge.spokenLocale)
            scope.launch {
                wiggleOffset.snapTo(0f)
                wiggleOffset.animateTo(12f, tween(55))
                wiggleOffset.animateTo(-12f, tween(55))
                wiggleOffset.animateTo(8f, tween(50))
                wiggleOffset.animateTo(0f, tween(50))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 95% Spring-Animated Mode Tabs (English CVC vs Bangla Word & Kar-Chinha)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "🔤 English CVC",
                selected = modeTab == 0,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(0.96)
                    modeTab = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("phonics_tab_english")
            )
            PlasmorphicSpringSegmentTab(
                label = "🇧🇩 বাংলা শব্দ",
                selected = modeTab == 1,
                activeColor = PlasmaMint,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.12)
                    modeTab = 1
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("phonics_tab_bangla")
            )
        }

        // Main Word Stage Card
        AnimatedContent(
            targetState = challenge,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(150))
            },
            label = "phonics_word_card"
        ) { current ->
            PlasmorphicCard(
                gradientColors = listOf(Color(0xFF1A0E3D), Color(0xFF3A1672), current.accentColor.copy(alpha = 0.72f)),
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.20f)
                        ) {
                            Text(
                                text = "Word ${wordIndex + 1}/${wordList.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    voiceEngine.vibrateGentle()
                                    placedCount = 0
                                    wordCompleted = false
                                    val order = scramblePhonicsIndices(current.tiles.size, wordIndex + 3)
                                    trayTiles = order.map { idx ->
                                        TrayPhonicsTile(idx, current.tiles[idx], used = false)
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .testTag("phonics_reset_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset Word", tint = Color.White)
                            }
                            IconButton(
                                onClick = {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.speak(current.fullSpokenCelebration, current.spokenLocale)
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PlasmaGold)
                                    .testTag("phonics_speak_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Hear Word",
                                    tint = Color(0xFF141413)
                                )
                            }
                        }
                    }

                    // Giant Visual Picture Clue
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                            .clickable {
                                voiceEngine.vibrateGentle()
                                voiceEngine.playTapChime(783.99)
                                voiceEngine.speak(current.word, current.spokenLocale)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(current.emoji, fontSize = 54.sp)
                    }

                    Text(
                        text = current.meaning,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PlasmaGold,
                        textAlign = TextAlign.Center
                    )

                    // Magnetic Target Slots Rail
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = wiggleOffset.value },
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        current.tiles.forEachIndexed { idx, tile ->
                            val isFilled = idx < placedCount
                            val isNextSlot = idx == placedCount && !wordCompleted
                            val filledScale by animateFloatAsState(
                                targetValue = if (isFilled) 1.04f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "filled_slot_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .graphicsLayer {
                                        val s = if (isNextSlot) activeSlotPulseState.value else filledScale
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isFilled) Brush.linearGradient(listOf(PlasmaMint, PlasmaCyan))
                                        else Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isNextSlot) 0.28f else 0.14f),
                                                Color.White.copy(alpha = 0.08f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isNextSlot) 2.5.dp else 1.5.dp,
                                        color = when {
                                            isFilled -> Color.White
                                            isNextSlot -> PlasmaGold
                                            else -> Color.White.copy(alpha = 0.35f)
                                        },
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isFilled) {
                                    Text(
                                        text = tile.symbol,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        text = if (isNextSlot) "?" else "•",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNextSlot) PlasmaGold else Color.White.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }
                    }

                    // Blended Completed Word Celebration Banner
                    AnimatedVisibility(visible = wordCompleted) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PlasmaGold,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF141413))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${current.emoji} ${current.word} • +10 Stars!",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF141413)
                                )
                            }
                        }
                    }

                    Text(
                        text = hintMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Magnetic Draggable & Tappable Letter Tile Tray
        if (!wordCompleted) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.5.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (challenge.isBangla) "🧲 নিচের অক্ষরগুলো ট্যাপ করো বা উপরে টেনে বসাও!"
                        else "🧲 Tap or drag the magnetic tiles upward!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ext.mutedText,
                        textAlign = TextAlign.Center
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val tileGradients = remember {
                            listOf(
                                listOf(PlasmaPink, PlasmaOrange),
                                listOf(PlasmaCyan, Color(0xFF3A86FF)),
                                listOf(PlasmaViolet, Color(0xFFD93878)),
                                listOf(PlasmaMint, Color(0xFF0096C7))
                            )
                        }
                        trayTiles.forEachIndexed { idx, item ->
                            if (!item.used) {
                                MagneticDraggablePhonicsTile(
                                    symbol = item.tile.symbol,
                                    soundHint = item.tile.spokenSound,
                                    gradient = tileGradients[idx % tileGradients.size],
                                    testTag = "phonics_tile_${item.uniqueIndex}",
                                    onSnapAttempt = { attemptSnapTile(item) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Next Word Bouncy Button
            PlasmorphicBouncyButton(
                onClick = {
                    voiceEngine.vibrateGentle(strong = true)
                    voiceEngine.playTabPop(1.16)
                    wordIndex = (wordIndex + 1) % wordList.size
                },
                gradientColors = listOf(PlasmaMint, PlasmaCyan, PlasmaViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phonics_next_word_button")
            ) {
                Text(
                    text = if (challenge.isBangla) "পরের শব্দ বানাও!" else "Build Next Word!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun MagneticDraggablePhonicsTile(
    symbol: String,
    soundHint: String,
    gradient: List<Color>,
    testTag: String,
    onSnapAttempt: () -> Unit
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }

    val smoothX by animateFloatAsState(
        targetValue = dragX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tile_drag_x"
    )
    val smoothY by animateFloatAsState(
        targetValue = dragY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tile_drag_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (dragging) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tile_drag_scale"
    )

    Box(
        modifier = Modifier
            .offset { IntOffset(smoothX.roundToInt(), smoothY.roundToInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(width = 76.dp, height = 78.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(gradient))
            .border(2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
            .pointerInput(symbol) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragCancel = {
                        dragging = false
                        dragX = 0f
                        dragY = 0f
                    },
                    onDragEnd = {
                        val draggedUp = dragY < -36f
                        dragging = false
                        dragX = 0f
                        dragY = 0f
                        if (draggedUp) {
                            onSnapAttempt()
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + dragAmount.x).coerceIn(-120f, 120f)
                        dragY = (dragY + dragAmount.y).coerceIn(-160f, 50f)
                    }
                )
            }
            .clickable { onSnapAttempt() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = symbol,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = soundHint,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1
            )
        }
    }
}
