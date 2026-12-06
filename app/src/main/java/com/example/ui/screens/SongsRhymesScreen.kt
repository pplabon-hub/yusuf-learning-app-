package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CurriculumCatalog
import com.example.data.RhymeSongItem
import com.example.data.SongLanguage
import com.example.ui.components.Plasmorphic3DCharacterOrb
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.PlasmorphicSpringSegmentTab
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay

@Composable
fun SongsRhymesScreen(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onSongCompleted: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    var selectedLang by remember { mutableStateOf<SongLanguage?>(null) }
    var activeSong by remember { mutableStateOf(CurriculumCatalog.rhymesAndSongs.first()) }
    var isPlaying by remember { mutableStateOf(false) }
    var gentleBedtimePace by remember { mutableStateOf(true) }
    var activeLineIdx by remember { mutableIntStateOf(-1) }

    val filteredSongs = remember(selectedLang) {
        if (selectedLang == null) CurriculumCatalog.rhymesAndSongs
        else CurriculumCatalog.rhymesAndSongs.filter { it.language == selectedLang }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceEngine.stopMelody()
            voiceEngine.stopSpeaking()
        }
    }

    // Natural utterance-synced storytelling recitation with whisper-soft harp lullaby underneath
    LaunchedEffect(isPlaying, activeSong.id, gentleBedtimePace) {
        if (isPlaying) {
            voiceEngine.playGentleLullabyLoop(
                notesHz = activeSong.melodyNotesHz,
                tempoMs = if (gentleBedtimePace) (activeSong.tempoMs + 110L) else activeSong.tempoMs
            )
            for (idx in activeSong.lines.indices) {
                if (!isPlaying) break
                activeLineIdx = idx
                voiceEngine.speakAndWait(
                    text = activeSong.lines[idx],
                    localeTag = activeSong.language.localeTag,
                    softPoetryMode = true,
                    gentleSpeed = gentleBedtimePace
                )
                if (!isPlaying) break
                delay(if (gentleBedtimePace) 420L else 280L)
            }
            if (isPlaying) {
                voiceEngine.stopMelody()
                isPlaying = false
                activeLineIdx = -1
                voiceEngine.playSuccessFanfare()
                onSongCompleted("Recited '${activeSong.title}' with $childNameBn!")
            }
        } else {
            activeLineIdx = -1
            voiceEngine.stopMelody()
        }
    }

    val eqAnim = rememberInfiniteTransition(label = "eq")
    val eqWaveState = eqAnim.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(560, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_wave"
    )
    val eqColors = remember { listOf(PlasmaPink, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Poems & Nursery Rhymes",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${CurriculumCatalog.rhymesAndSongs.size} popular poems • Soft Natural Female Voice",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                Plasmorphic3DCharacterOrb(
                    drawableRes = R.drawable.img_3d_hero_classroom_1796500517345,
                    contentDescription = "3D Poetry Teacher",
                    sizeDp = 64.dp,
                    onTap = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(783.99)
                        voiceEngine.speak(
                            text = "চলো মিষ্টি সুরে ছড়া শুনি, সোনা $childNameBn!",
                            localeTag = "bn-BD",
                            softPoetryMode = true,
                            gentleSpeed = gentleBedtimePace
                        )
                    }
                )
            }
        }

        // 95% Spring-Animated Language Filter Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlasmorphicSpringSegmentTab(
                    label = "All (${CurriculumCatalog.rhymesAndSongs.size})",
                    selected = selectedLang == null,
                    activeColor = PlasmaPink,
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.playTabPop(0.95)
                        selectedLang = null
                    },
                    modifier = Modifier.weight(1f).testTag("poem_filter_all")
                )
                SongLanguage.entries.forEachIndexed { idx, lang ->
                    val accent = when (lang) {
                        SongLanguage.BANGLA -> PlasmaMint
                        SongLanguage.ENGLISH -> PlasmaCyan
                        SongLanguage.ARABIC -> PlasmaViolet
                    }
                    PlasmorphicSpringSegmentTab(
                        label = lang.label,
                        selected = selectedLang == lang,
                        activeColor = accent,
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.playTabPop(1.02 + idx * 0.08)
                            selectedLang = lang
                        },
                        modifier = Modifier.weight(1f).testTag("poem_filter_${lang.name.lowercase()}")
                    )
                }
            }
        }

        // Active Plasmorphic Poetry Stage with Soft Natural Female Voiceover
        item {
            PlasmorphicCard(
                gradientColors = listOf(Color(0xFF1D0F42), Color(0xFF3E187A), Color(0xFF831843)),
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.linearGradient(listOf(PlasmaPink, PlasmaGold))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(activeSong.emoji, fontSize = 30.sp)
                            }
                            Column {
                                Text(
                                    text = activeSong.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = activeSong.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlasmaGold
                                )
                            }
                        }

                        // GPU Draw-Phase Animated Equalizer
                        Canvas(modifier = Modifier.size(52.dp, 32.dp)) {
                            val eqWave = eqWaveState.value
                            val bars = 5
                            val barW = size.width / (bars * 1.7f)
                            for (i in 0 until bars) {
                                val factor = if (isPlaying) {
                                    val shift = ((i * 0.24f) + eqWave) % 1f
                                    0.25f + shift * 0.75f
                                } else 0.22f
                                val h = size.height * factor
                                drawRoundRect(
                                    color = eqColors[i % eqColors.size],
                                    topLeft = Offset(i * barW * 1.7f, size.height - h),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }

                    // Soft Voice Cadence Selector (Gentle Bedtime vs Story Normal)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = PlasmaMint,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Soft Female Voice • Tap any line",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (gentleBedtimePace) PlasmaMint.copy(alpha = 0.25f) else PlasmaGold.copy(alpha = 0.25f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playTabPop(1.1)
                                    gentleBedtimePace = !gentleBedtimePace
                                }
                                .testTag("poem_voice_pace_toggle")
                        ) {
                            Text(
                                text = if (gentleBedtimePace) "🌙 Soft & Slow" else "✨ Story Pace",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (gentleBedtimePace) PlasmaMint else PlasmaGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Interactive Tap-to-Hear Lyrics Surface
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0x66120829),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeSong.lines.forEachIndexed { idx, line ->
                                val highlighted = idx == activeLineIdx
                                val lineColor by animateColorAsState(
                                    targetValue = if (highlighted) PlasmaGold else Color.White.copy(alpha = 0.88f),
                                    animationSpec = tween(220),
                                    label = "lyric_color"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (highlighted) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                                        .clickable {
                                            voiceEngine.vibrateGentle()
                                            activeLineIdx = idx
                                            voiceEngine.speak(
                                                text = line,
                                                localeTag = activeSong.language.localeTag,
                                                softPoetryMode = true,
                                                gentleSpeed = gentleBedtimePace
                                            )
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.Medium
                                        ),
                                        color = lineColor
                                    )
                                }
                            }
                        }
                    }

                    // Squishy Bouncy Play / Stop Button
                    PlasmorphicBouncyButton(
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            if (isPlaying) {
                                isPlaying = false
                                voiceEngine.stopMelody()
                                voiceEngine.stopSpeaking()
                            } else {
                                isPlaying = true
                            }
                        },
                        gradientColors = if (isPlaying) listOf(PlasmaPink, Color(0xFFD90429))
                        else listOf(PlasmaMint, PlasmaCyan, PlasmaViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("play_stop_song_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPlaying) "Stop Poem" else "🎵 Recite in Soft Voice!",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    // Squishy Rainbow Xylophone Pads
                    Text(
                        text = "🎹 TAP RAINBOW XYLOPHONE KEYS!",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PlasmaCyan
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val padNotes = remember {
                            listOf(
                                Triple("Do", 523.25, listOf(PlasmaPink, PlasmaOrange)),
                                Triple("Re", 587.33, listOf(PlasmaOrange, PlasmaGold)),
                                Triple("Mi", 659.25, listOf(PlasmaMint, Color(0xFF10B981))),
                                Triple("Sol", 783.99, listOf(PlasmaCyan, Color(0xFF3A86FF))),
                                Triple("La", 880.0, listOf(PlasmaViolet, PlasmaMagenta))
                            )
                        }
                        padNotes.forEach { (label, hz, colors) ->
                            val interaction = remember { MutableInteractionSource() }
                            val pressed by interaction.collectIsPressedAsState()
                            val scaleState = animateFloatAsState(
                                targetValue = if (pressed) 0.90f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "xylo_scale"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .graphicsLayer {
                                        val s = scaleState.value
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.verticalGradient(colors))
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = androidx.compose.material3.ripple(color = Color.White)
                                    ) {
                                        voiceEngine.vibrateGentle()
                                        voiceEngine.playTapChime(hz)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expanded 16-Poem Library List
        items(filteredSongs, key = { it.id }) { song ->
            SongLibraryRow(
                song = song,
                selected = song.id == activeSong.id,
                onSelect = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.05)
                    isPlaying = false
                    voiceEngine.stopMelody()
                    voiceEngine.stopSpeaking()
                    activeSong = song
                }
            )
        }
    }
}

@Composable
private fun SongLibraryRow(
    song: RhymeSongItem,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val ext = LocalEditorialColors.current
    PlasmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradientColors = if (selected) listOf(song.accentColor.copy(alpha = 0.28f), PlasmaViolet.copy(alpha = 0.20f)) else null,
        cornerRadius = 20.dp,
        animateBorder = selected,
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(song.accentColor, PlasmaGold))),
                contentAlignment = Alignment.Center
            ) {
                Text(song.emoji, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = song.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Select ${song.title}",
                tint = song.accentColor
            )
        }
    }
}
