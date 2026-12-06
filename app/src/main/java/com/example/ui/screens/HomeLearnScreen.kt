package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SpeechTalkBackManager
import com.example.audio.TalkBackListenState
import com.example.audio.VoiceAndMusicEngine
import com.example.data.AlphabetLessonItem
import com.example.data.BadgeStatus
import com.example.data.CurriculumCatalog
import com.example.data.LearnerProfile
import com.example.data.LearningCategory
import com.example.data.LocalPreferences
import com.example.data.SpiderHeroSkin
import com.example.ui.components.Plasmorphic3DCharacterOrb
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.PlasmorphicSpringSegmentTab
import com.example.ui.components.PronunciationPracticeCard
import com.example.ui.components.RainbowLetterTracingCard
import com.example.ui.components.StaggeredPlasmaAppear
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
fun HomeLearnScreen(
    profile: LearnerProfile,
    preferences: LocalPreferences,
    activeSkin: SpiderHeroSkin,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onStartAppTour: () -> Unit,
    onOpen3DAiStudio: () -> Unit,
    onOpenReviewQuiz: () -> Unit,
    badgeStatuses: List<BadgeStatus> = emptyList(),
    onOpenBadgeVault: () -> Unit = {},
    onCompleteLessonItem: (category: LearningCategory, itemLabel: String) -> Unit,
    onPronunciationBonus: (category: LearningCategory, itemLabel: String) -> Unit
) {
    var activeCategory by remember { mutableStateOf<LearningCategory?>(null) }

    if (activeCategory != null) {
        BackHandler {
            speechManager.stopListening()
            voiceEngine.stopSpeaking()
            activeCategory = null
        }
        LessonStudioScreen(
            category = activeCategory!!,
            childNameBn = profile.childNameBangla,
            voiceEngine = voiceEngine,
            speechManager = speechManager,
            listenState = listenState,
            onBack = {
                speechManager.stopListening()
                voiceEngine.stopSpeaking()
                activeCategory = null
            },
            onItemMastered = { label ->
                onCompleteLessonItem(activeCategory!!, label)
            },
            onPronunciationBonus = { label ->
                onPronunciationBonus(activeCategory!!, label)
            }
        )
        return
    }

    val ext = LocalEditorialColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Warm Editorial Top Greeting Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "হ্যালো ${profile.childNameBangla}!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Hi ${profile.childNameEnglish} • Ready to play & learn?",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            voiceEngine.vibrateGentle()
                            onToggleMusic(!preferences.musicEnabled)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ext.surfaceCard)
                            .testTag("toggle_music_button")
                    ) {
                        Icon(
                            imageVector = if (preferences.musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "Toggle Music",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            voiceEngine.vibrateGentle()
                            onToggleDarkMode(!preferences.darkMode)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ext.surfaceCard)
                            .testTag("toggle_dark_mode_button")
                    ) {
                        Icon(
                            imageVector = if (preferences.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Night Dark Mode",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Streak, Stars & Active Suit Status Strip
        item {
            StaggeredPlasmaAppear(delayMillis = 50) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatChipCard(
                        icon = Icons.Default.Star,
                        iconTint = Color.White,
                        value = "${profile.totalStars}",
                        label = "Stars",
                        gradientColors = listOf(PlasmaOrange, PlasmaGold),
                        modifier = Modifier.weight(1f)
                    )
                    StatChipCard(
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = Color.White,
                        value = "${profile.streakDays}d",
                        label = "Streak",
                        gradientColors = listOf(PlasmaPink, PlasmaMagenta),
                        modifier = Modifier.weight(1f)
                    )
                    val earnedBadgesCount = badgeStatuses.count { it.isEarned }
                    val totalBadgesCount = badgeStatuses.size.coerceAtLeast(16)
                    StatChipCard(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = Color.White,
                        value = "$earnedBadgesCount/$totalBadgesCount",
                        label = "Badges",
                        gradientColors = listOf(PlasmaCyan, PlasmaViolet),
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTabPop(1.15)
                            onOpenBadgeVault()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_badges_chip")
                    )
                }
            }
        }

        // Clean 3D Spidey AI Portal Card (Single-tap clutter-free design)
        item {
            StaggeredPlasmaAppear(delayMillis = 90) {
                PlasmorphicCard(
                    gradientColors = listOf(Color(0xFF1D0F42), Color(0xFF4A157A), Color(0xFFD93878)),
                    cornerRadius = 26.dp,
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTabPop(1.12)
                        onOpen3DAiStudio()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_open_3d_ai_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Plasmorphic3DCharacterOrb(
                            drawableRes = R.drawable.img_3d_hero_classroom_1796500517345,
                            contentDescription = "3D Spidey Teacher",
                            sizeDp = 88.dp,
                            onTap = {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playTapChime(880.0)
                                onOpen3DAiStudio()
                            }
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Talk to 3D Spidey Teacher",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = "Tap to speak live in বাংলা or English!",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlasmaGold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open 3D AI Teacher",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Spidey Smart Review Boost Card (Spaced Repetition Queue)
        if (preferences.reviewQueue.isNotEmpty()) {
            item {
                StaggeredPlasmaAppear(delayMillis = 135) {
                    PlasmorphicCard(
                        gradientColors = listOf(Color(0xFF0E3B43), Color(0xFF1A5E63), Color(0xFF6A1B9A)),
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_smart_review_card"),
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(783.99)
                            onOpenReviewQuiz()
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🧠", fontSize = 28.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Spidey Smart Review (${preferences.reviewQueue.size} items)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Practice tricky letters & win bonus stars!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlasmaGold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PlasmaMint
                            ) {
                                Text(
                                    text = "Boost!",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF141413),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Header
        item {
            Text(
                text = "🌈 Pick a Magic World to Learn!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 5 Vibrant Multicolor Plasmorphic Adventure Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                StaggeredPlasmaAppear(delayMillis = 150) {
                    ModuleAdventureCard(
                        emoji = "🅰️",
                        title = "English Alphabet (A – Z)",
                        banglaTitle = "ইংরেজি বর্ণমালা + Rainbow Trace",
                        progress = profile.englishMastered.toInt(),
                        total = 26,
                        gradientColors = listOf(PlasmaPink, PlasmaOrange),
                        testTag = "module_english_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(587.33)
                            activeCategory = LearningCategory.ENGLISH
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 200) {
                    ModuleAdventureCard(
                        emoji = "অ",
                        title = "Bangla Alphabet (স্বর ও ব্যঞ্জন)",
                        banglaTitle = "অ আ ই ঈ • ক খ গ ঘ",
                        progress = profile.banglaMastered.toInt(),
                        total = 50,
                        gradientColors = listOf(PlasmaMint, Color(0xFF0096C7)),
                        testTag = "module_bangla_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(659.25)
                            activeCategory = LearningCategory.BANGLA
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 250) {
                    ModuleAdventureCard(
                        emoji = "أ",
                        title = "Arabic Alphabet (الحروف العربية)",
                        banglaTitle = "আরবি হরফ • আলিফ বা তা",
                        progress = profile.arabicMastered.toInt(),
                        total = 28,
                        gradientColors = listOf(PlasmaCyan, PlasmaViolet),
                        testTag = "module_arabic_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(783.99)
                            activeCategory = LearningCategory.ARABIC
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 300) {
                    ModuleAdventureCard(
                        emoji = "🔢",
                        title = "Numbers & Counting (1 – 20)",
                        banglaTitle = "সংখ্যা গণনা • ১ ২ ৩ • ١ ٢ ٣",
                        progress = profile.numbersMastered.toInt(),
                        total = 20,
                        gradientColors = listOf(PlasmaOrange, PlasmaGold),
                        testTag = "module_numbers_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(880.0)
                            activeCategory = LearningCategory.NUMBERS
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 350) {
                    ModuleAdventureCard(
                        emoji = "🎨",
                        title = "Colors Splash Studio",
                        banglaTitle = "রঙের নাম • লাল নীল সবুজ হলুদ",
                        progress = profile.colorsMastered.toInt(),
                        total = 12,
                        gradientColors = listOf(PlasmaViolet, PlasmaMagenta, PlasmaPink),
                        testTag = "module_colors_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(987.77)
                            activeCategory = LearningCategory.COLORS
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 390) {
                    ModuleAdventureCard(
                        emoji = "🧩",
                        title = "Phonics Word Builder",
                        banglaTitle = "শব্দ বানাই • English CVC ও বাংলা কার-চিহ্ন",
                        progress = ((profile.englishMastered + profile.banglaMastered) / 4).toInt().coerceIn(0, 18),
                        total = 18,
                        gradientColors = listOf(Color(0xFF7209B7), Color(0xFFF72585), PlasmaOrange),
                        testTag = "module_word_builder_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playMagneticSnapSound(1.1)
                            activeCategory = LearningCategory.WORD_BUILDER
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 420) {
                    ModuleAdventureCard(
                        emoji = "🇧🇩",
                        title = "Animated Waving Flags (16 Countries)",
                        banglaTitle = "দেশের পতাকা • বাংলাদেশ, জাপান, সৌদি আরব",
                        progress = (profile.totalStars / 15).toInt().coerceIn(0, 16),
                        total = 16,
                        gradientColors = listOf(Color(0xFF0077B6), Color(0xFF00B4D8), PlasmaMint),
                        testTag = "module_flags_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playFlagBreezeChime()
                            activeCategory = LearningCategory.FLAGS
                        }
                    )
                }
                StaggeredPlasmaAppear(delayMillis = 450) {
                    ModuleAdventureCard(
                        emoji = "🎵",
                        title = "Popular Poems & Rhymes (${CurriculumCatalog.rhymesAndSongs.size})",
                        banglaTitle = "মিষ্টি কণ্ঠে ছড়া ও গান • বাংলা, English & Arabic",
                        progress = profile.quizzesCompleted.toInt().coerceIn(0, CurriculumCatalog.rhymesAndSongs.size),
                        total = CurriculumCatalog.rhymesAndSongs.size,
                        gradientColors = listOf(Color(0xFFFF4D6D), Color(0xFFFF9F1C), Color(0xFF9B5DE5)),
                        testTag = "module_songs_card",
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(880.0)
                            activeCategory = LearningCategory.SONGS
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    gradientColors: List<Color>,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    PlasmorphicCard(
        modifier = modifier,
        gradientColors = gradientColors,
        cornerRadius = 18.dp,
        animateBorder = false,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun ModuleAdventureCard(
    emoji: String,
    title: String,
    banglaTitle: String,
    progress: Int,
    total: Int,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    val ratio = (progress.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    val bobAnim = rememberInfiniteTransition(label = "emoji_bob")
    val emojiScaleState = bobAnim.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emoji_scale"
    )

    PlasmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        gradientColors = gradientColors,
        cornerRadius = 24.dp,
        animateBorder = true,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .graphicsLayer {
                        val s = emojiScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.28f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = banglaTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = Color.White,
                        trackColor = Color.Black.copy(alpha = 0.22f)
                    )
                    Text(
                        text = "$progress/$total",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.26f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun LessonStudioScreen(
    category: LearningCategory,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onBack: () -> Unit,
    onItemMastered: (String) -> Unit,
    onPronunciationBonus: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ext.surfaceCard)
                    .testTag("lesson_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to modules")
            }
            Column {
                Text(
                    text = category.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${category.titleBn} • Tap, Speak & Trace!",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        when (category) {
            LearningCategory.ENGLISH -> AlphabetFlashcardStudio(
                items = CurriculumCatalog.englishAlphabet,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                onItemMastered = onItemMastered,
                onPronunciationBonus = onPronunciationBonus
            )
            LearningCategory.BANGLA -> AlphabetFlashcardStudio(
                items = CurriculumCatalog.banglaAlphabet,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                onItemMastered = onItemMastered,
                onPronunciationBonus = onPronunciationBonus
            )
            LearningCategory.ARABIC -> AlphabetFlashcardStudio(
                items = CurriculumCatalog.arabicAlphabet,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                onItemMastered = onItemMastered,
                onPronunciationBonus = onPronunciationBonus
            )
            LearningCategory.NUMBERS -> NumbersCountingStudio(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                onItemMastered = onItemMastered,
                onPronunciationBonus = onPronunciationBonus
            )
            LearningCategory.COLORS -> ColorsSplashStudio(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                onItemMastered = onItemMastered,
                onPronunciationBonus = onPronunciationBonus
            )
            LearningCategory.FLAGS -> FlagsWorldStudio(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onCountryLearned = onItemMastered
            )
            LearningCategory.WORD_BUILDER -> PhonicsWordBuilderScreen(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onWordBuilt = { _, wordLabel ->
                    onPronunciationBonus("Built word $wordLabel")
                }
            )
            LearningCategory.SONGS -> SongsRhymesScreen(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onSongCompleted = onItemMastered
            )
        }
    }
}

@Composable
private fun AlphabetFlashcardStudio(
    items: List<AlphabetLessonItem>,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onItemMastered: (String) -> Unit,
    onPronunciationBonus: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var bounceTrigger by remember { mutableStateOf(false) }
    // 0 = Flashcard & Phonics Story, 1 = Say It! (Pronunciation), 2 = Rainbow Guided Trace
    var studioMode by remember { mutableIntStateOf(0) }
    var emojiSpinCount by remember(currentIndex) { mutableIntStateOf(0) }
    var showMiniStory by remember(currentIndex) { mutableStateOf(false) }
    val item = items[currentIndex]

    val cardScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_bounce"
    )
    val emojiSpinAngle by animateFloatAsState(
        targetValue = emojiSpinCount * 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "emoji_spin"
    )
    val emojiScale by animateFloatAsState(
        targetValue = if (showMiniStory) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "emoji_story_pop"
    )

    LaunchedEffect(currentIndex) {
        voiceEngine.speak(item.speechText, item.speechLocaleTag)
    }
    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger) {
            delay(220L)
            bounceTrigger = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Horizontal quick letter selector strip (shows all 50 Bangla letters smoothly!)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(items) { index, letter ->
                val selected = index == currentIndex
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) letter.accentColor else ext.surfaceCard,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            voiceEngine.vibrateGentle()
                            voiceEngine.playTapChime(523.25 + (index % 8) * 55.0)
                            currentIndex = index
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter.symbol,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3-Mode Spring-Animated Tabs (95% press-down, spring-back): Card | Say It! | Trace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "✨ Card",
                selected = studioMode == 0,
                activeColor = item.accentColor,
                onClick = {
                    speechManager.stopListening()
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(0.95)
                    studioMode = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_flashcard_button")
            )
            PlasmorphicSpringSegmentTab(
                label = "🎤 Say It!",
                selected = studioMode == 1,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.08)
                    studioMode = 1
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_pronunciation_button")
            )
            PlasmorphicSpringSegmentTab(
                label = "🌈 Trace",
                selected = studioMode == 2,
                activeColor = PlasmaViolet,
                onClick = {
                    speechManager.stopListening()
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.22)
                    studioMode = 2
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_rainbow_trace_button")
            )
        }

        when (studioMode) {
            2 -> {
                RainbowLetterTracingCard(
                    symbol = item.symbol,
                    subtitle = item.word,
                    accentColor = item.accentColor,
                    speechText = item.speechText,
                    speechLocaleTag = item.speechLocaleTag,
                    childNameBn = childNameBn,
                    voiceEngine = voiceEngine,
                    onCompletedTracing = {
                        onItemMastered("Traced ${item.symbol} (${item.word})")
                        if (currentIndex < items.lastIndex) {
                            currentIndex++
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            1 -> {
                PronunciationPracticeCard(
                    symbol = item.symbol,
                    emoji = item.emoji,
                    expectedWord = item.word,
                    pronunciationHint = "${item.wordMeaning} • ${item.pronunciationHint}",
                    speechText = item.speechText,
                    speechLocaleTag = item.speechLocaleTag,
                    accentColor = item.accentColor,
                    childNameBn = childNameBn,
                    voiceEngine = voiceEngine,
                    speechManager = speechManager,
                    listenState = listenState,
                    extraMatchHints = listOf(item.secondaryLabel, item.wordMeaning),
                    onPronunciationMatched = {
                        onPronunciationBonus("Pronounced ${item.symbol} (${item.word})")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                val (storyDisplay, storySpoken) = remember(item, childNameBn) {
                    CurriculumCatalog.buildPhonicsMiniStory(item, childNameBn)
                }
                // Giant Animated Picture Flashcard + Tap-to-Animate Phonics Story
                AnimatedContent(
                    targetState = item,
                    transitionSpec = { (fadeIn(tween(240)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(180)) },
                    label = "flashcard_transition",
                    modifier = Modifier.weight(1f)
                ) { current ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(cardScale)
                            .testTag("alphabet_flashcard")
                            .clickable {
                                bounceTrigger = true
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playTapChime(659.25)
                                voiceEngine.speak(current.speechText, current.speechLocaleTag)
                            },
                        shape = RoundedCornerShape(28.dp),
                        color = ext.surfaceCard,
                        border = BorderStroke(2.dp, current.accentColor.copy(alpha = 0.65f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(current.accentColor.copy(alpha = 0.22f), Color.Transparent),
                                        center = Offset(size.width * 0.5f, size.height * 0.35f),
                                        radius = size.minDimension * 0.58f
                                    )
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = current.accentColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${currentIndex + 1}/${items.size} • ${current.secondaryLabel}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = current.accentColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            bounceTrigger = true
                                            voiceEngine.vibrateGentle()
                                            voiceEngine.speak(current.speechText, current.speechLocaleTag)
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(current.accentColor)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Speak letter",
                                            tint = Color.White
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = current.symbol,
                                        fontSize = 96.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = current.accentColor
                                    )
                                    // Tap-to-Animate Picture Flashcard + Phonics Mini-Story Trigger
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = current.accentColor.copy(alpha = 0.14f),
                                        border = BorderStroke(1.5.dp, current.accentColor.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .testTag("flashcard_emoji_story_trigger")
                                            .clickable {
                                                emojiSpinCount++
                                                showMiniStory = true
                                                voiceEngine.vibrateGentle(strong = true)
                                                voiceEngine.playTapChime(880.0)
                                                voiceEngine.speak(storySpoken, current.speechLocaleTag)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = current.emoji,
                                                fontSize = 52.sp,
                                                modifier = Modifier
                                                    .scale(emojiScale)
                                                    .graphicsLayer { rotationZ = emojiSpinAngle }
                                            )
                                            Column {
                                                Text(
                                                    text = current.word,
                                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "✨ Tap picture for story!",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = current.accentColor
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${current.wordMeaning} • ${current.pronunciationHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText,
                                        textAlign = TextAlign.Center
                                    )

                                    AnimatedVisibility(
                                        visible = showMiniStory,
                                        enter = fadeIn() + scaleIn(initialScale = 0.9f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xFF1F163E),
                                            border = BorderStroke(1.2.dp, PlasmaGold.copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("phonics_mini_story_card")
                                                .clickable {
                                                    voiceEngine.speak(storySpoken, current.speechLocaleTag)
                                                }
                                        ) {
                                            Text(
                                                text = storyDisplay,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        voiceEngine.vibrateGentle(strong = true)
                                        voiceEngine.playSuccessFanfare()
                                        voiceEngine.speak("সাবাশ $childNameBn! দারুণ শিখেছো!", "bn-BD")
                                        onItemMastered("${current.symbol} (${current.word})")
                                        if (currentIndex < items.lastIndex) {
                                            currentIndex++
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("claim_letter_star_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = current.accentColor)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("I Learned ${current.symbol}! (+5 Stars)")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prev / Next Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    voiceEngine.vibrateGentle()
                    if (currentIndex > 0) currentIndex-- else currentIndex = items.lastIndex
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Previous")
            }
            Button(
                onClick = {
                    voiceEngine.vibrateGentle()
                    currentIndex = (currentIndex + 1) % items.size
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Next Letter")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumbersCountingStudio(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onItemMastered: (String) -> Unit,
    onPronunciationBonus: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val items = CurriculumCatalog.numbersList
    var index by remember { mutableIntStateOf(0) }
    var tappedCount by remember { mutableIntStateOf(0) }
    // 0 = Count, 1 = Say It!, 2 = Trace
    var numberMode by remember { mutableIntStateOf(0) }
    var showNumberStory by remember(index) { mutableStateOf(false) }
    val item = items[index]
    val (storyDisplay, storySpoken) = remember(item, childNameBn) {
        CurriculumCatalog.buildNumberMiniStory(item, childNameBn)
    }

    LaunchedEffect(index) {
        tappedCount = 0
        voiceEngine.speak("${item.wordEnglish}! বাংলায় ${item.wordBangla}!", "bn-BD")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(items) { i, num ->
                val selected = i == index
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) num.accentColor else ext.surfaceCard,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            voiceEngine.vibrateGentle()
                            index = i
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${num.number}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "🔢 Count",
                selected = numberMode == 0,
                activeColor = item.accentColor,
                onClick = {
                    speechManager.stopListening()
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(0.95)
                    numberMode = 0
                },
                modifier = Modifier.weight(1f)
            )
            PlasmorphicSpringSegmentTab(
                label = "🎤 Say It!",
                selected = numberMode == 1,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.08)
                    numberMode = 1
                },
                modifier = Modifier.weight(1f)
            )
            PlasmorphicSpringSegmentTab(
                label = "🌈 Trace",
                selected = numberMode == 2,
                activeColor = PlasmaViolet,
                onClick = {
                    speechManager.stopListening()
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.22)
                    numberMode = 2
                },
                modifier = Modifier.weight(1f)
            )
        }

        when (numberMode) {
            2 -> {
                RainbowLetterTracingCard(
                    symbol = "${item.number}",
                    subtitle = "${item.wordEnglish} • ${item.wordBangla}",
                    accentColor = item.accentColor,
                    speechText = "${item.wordEnglish}, বাংলায় ${item.wordBangla}",
                    speechLocaleTag = "bn-BD",
                    childNameBn = childNameBn,
                    voiceEngine = voiceEngine,
                    onCompletedTracing = {
                        onItemMastered("Traced Number ${item.number}")
                        index = (index + 1) % items.size
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            1 -> {
                PronunciationPracticeCard(
                    symbol = "${item.number}",
                    emoji = item.countEmoji,
                    expectedWord = item.wordEnglish,
                    pronunciationHint = "${item.wordEnglish} • ${item.wordBangla} (${item.banglaDigit})",
                    speechText = "${item.wordEnglish}! বাংলায় ${item.wordBangla}!",
                    speechLocaleTag = "en-US",
                    accentColor = item.accentColor,
                    childNameBn = childNameBn,
                    voiceEngine = voiceEngine,
                    speechManager = speechManager,
                    listenState = listenState,
                    extraMatchHints = listOf(item.wordBangla, item.banglaDigit, item.arabicDigit),
                    onPronunciationMatched = {
                        onPronunciationBonus("Pronounced Number ${item.number} (${item.wordEnglish})")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(26.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(2.dp, item.accentColor.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.number}  •  ${item.banglaDigit}  •  ${item.arabicDigit}",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = item.accentColor,
                                modifier = Modifier.clickable {
                                    showNumberStory = !showNumberStory
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.speak(storySpoken, "bn-BD")
                                }
                            )
                            IconButton(
                                onClick = {
                                    showNumberStory = true
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.speak(storySpoken, "bn-BD")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(item.accentColor)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak number story", tint = Color.White)
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${item.wordEnglish} • ${item.wordBangla}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap each ${item.countEmoji} to count! ($tappedCount / ${item.number})",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }

                        AnimatedVisibility(visible = showNumberStory) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF1F163E),
                                border = BorderStroke(1.dp, PlasmaGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = storyDisplay,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Countable interactive emoji grid
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (n in 1..item.number) {
                                val counted = n <= tappedCount
                                Surface(
                                    shape = CircleShape,
                                    color = if (counted) item.accentColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, if (counted) item.accentColor else ext.hairline),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable {
                                            if (n == tappedCount + 1 || !counted) {
                                                tappedCount = n
                                                voiceEngine.vibrateGentle()
                                                voiceEngine.playTapChime(440.0 + n * 35.0)
                                                voiceEngine.speak("$n", "en-US")
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = item.countEmoji, fontSize = 22.sp)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playSuccessFanfare()
                                voiceEngine.speak("সাবাশ $childNameBn! ${item.wordBangla} শিখে ফেলেছো!", "bn-BD")
                                onItemMastered("Number ${item.number}")
                                index = (index + 1) % items.size
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("claim_number_star_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = item.accentColor)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Great Counting! (+5 Stars)")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorsSplashStudio(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onItemMastered: (String) -> Unit,
    onPronunciationBonus: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val colors = CurriculumCatalog.colorLessons
    var selectedIdx by remember { mutableIntStateOf(0) }
    var colorMode by remember { mutableIntStateOf(0) } // 0 = Splash, 1 = Say It!
    var showColorStory by remember(selectedIdx) { mutableStateOf(false) }
    val selected = colors[selectedIdx]
    val (storyDisplay, storySpoken) = remember(selected, childNameBn) {
        CurriculumCatalog.buildColorMiniStory(selected, childNameBn)
    }

    val animatedBg by animateColorAsState(
        targetValue = selected.swatchColor.copy(alpha = 0.20f),
        animationSpec = tween(420),
        label = "color_bg"
    )
    val pulseAnim = rememberInfiniteTransition(label = "color_pulse")
    val blobScale by pulseAnim.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "🎨 Color Splash",
                selected = colorMode == 0,
                activeColor = if (selected.nameEnglish == "White" || selected.nameEnglish == "Yellow") PlasmaCyan else selected.swatchColor,
                onClick = {
                    speechManager.stopListening()
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(0.98)
                    colorMode = 0
                },
                modifier = Modifier.weight(1f)
            )
            PlasmorphicSpringSegmentTab(
                label = "🎤 Say Color!",
                selected = colorMode == 1,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.14)
                    colorMode = 1
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (colorMode == 1) {
            PronunciationPracticeCard(
                symbol = selected.objectEmoji,
                emoji = "🎨",
                expectedWord = selected.nameEnglish,
                pronunciationHint = "${selected.nameEnglish} • ${selected.nameBangla} • ${selected.nameArabic}",
                speechText = "${selected.nameEnglish}! বাংলায় ${selected.nameBangla}!",
                speechLocaleTag = "en-US",
                accentColor = if (selected.nameEnglish == "White") PlasmaCyan else selected.swatchColor,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                speechManager = speechManager,
                listenState = listenState,
                extraMatchHints = listOf(selected.nameBangla, selected.nameArabic),
                onPronunciationMatched = {
                    onPronunciationBonus("Pronounced Color ${selected.nameEnglish}")
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(26.dp),
                color = animatedBg,
                border = BorderStroke(2.dp, selected.swatchColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .scale(blobScale)
                            .clip(CircleShape)
                            .background(selected.swatchColor)
                            .border(4.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                            .clickable {
                                showColorStory = true
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playTapChime(740.0)
                                voiceEngine.speak(storySpoken, "bn-BD")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = selected.objectEmoji, fontSize = 48.sp)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${selected.nameEnglish} • ${selected.nameBangla}",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Arabic: ${selected.nameArabic} • Tap circle for story!",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.mutedText
                        )
                        AnimatedVisibility(visible = showColorStory) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF1F163E),
                                border = BorderStroke(1.dp, PlasmaGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = storyDisplay,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    // Color Palette Dots
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colors.forEachIndexed { i, item ->
                            val isSelected = i == selectedIdx
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(item.swatchColor)
                                    .border(
                                        width = if (isSelected) 3.5.dp else 1.5.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedIdx = i
                                        voiceEngine.vibrateGentle()
                                        voiceEngine.playTapChime(500.0 + i * 42.0)
                                        voiceEngine.speak("${item.nameEnglish}, বাংলায় ${item.nameBangla}", "bn-BD")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = item.nameEnglish,
                                        tint = if (item.nameEnglish == "White" || item.nameEnglish == "Yellow") Color.Black else Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playSuccessFanfare()
                            voiceEngine.speak("সাবাশ $childNameBn! ${selected.nameBangla} রং চিনে নিয়েছো!", "bn-BD")
                            onItemMastered("Color ${selected.nameEnglish}")
                            selectedIdx = (selectedIdx + 1) % colors.size
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_color_star_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("I Know ${selected.nameBangla}! (+5 Stars)")
                    }
                }
            }
        }
    }
}
