package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.VoiceAndMusicEngine
import com.example.data.AlphabetLessonItem
import com.example.data.CurriculumCatalog
import com.example.data.LearnerProfile
import com.example.data.LearningCategory
import com.example.data.LocalPreferences
import com.example.data.SpiderHeroSkin
import com.example.ui.components.Plasmorphic3DCharacterOrb
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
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
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onStartAppTour: () -> Unit,
    onOpen3DAiStudio: () -> Unit,
    onCompleteLessonItem: (category: LearningCategory, itemLabel: String) -> Unit
) {
    var activeCategory by remember { mutableStateOf<LearningCategory?>(null) }

    if (activeCategory != null) {
        BackHandler {
            voiceEngine.stopSpeaking()
            activeCategory = null
        }
        LessonStudioScreen(
            category = activeCategory!!,
            childNameBn = profile.childNameBangla,
            voiceEngine = voiceEngine,
            onBack = {
                voiceEngine.stopSpeaking()
                activeCategory = null
            },
            onItemMastered = { label ->
                onCompleteLessonItem(activeCategory!!, label)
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
                    StatChipCard(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = Color.White,
                        value = "IQ ${profile.iqLevel}",
                        label = activeSkin.name.substringBefore(" "),
                        gradientColors = listOf(PlasmaCyan, PlasmaViolet),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Plasmorphic 3D Character Hero Portal with Squishy Bouncy CTAs
        item {
            StaggeredPlasmaAppear(delayMillis = 110) {
                PlasmorphicCard(
                    gradientColors = listOf(Color(0xFF1D0F42), Color(0xFF4A157A), Color(0xFFD93878)),
                    cornerRadius = 28.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Plasmorphic3DCharacterOrb(
                                drawableRes = R.drawable.img_3d_hero_classroom_1796500517345,
                                contentDescription = "3D Spidey Didi Teacher",
                                sizeDp = 104.dp,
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
                                    text = "Spidey's 3D Plasma Academy",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Drag 3D characters, trace rainbow letters & talk live in Bangla or English!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlasmaGold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlasmorphicBouncyButton(
                                onClick = {
                                    voiceEngine.vibrateGentle(strong = true)
                                    onStartAppTour()
                                },
                                gradientColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                                minHeight = 50.dp,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_voice_tour_button")
                            ) {
                                Icon(Icons.Default.Explore, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Voice Tour", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                            PlasmorphicBouncyButton(
                                onClick = {
                                    voiceEngine.vibrateGentle(strong = true)
                                    voiceEngine.playTapChime(783.99)
                                    onOpen3DAiStudio()
                                },
                                gradientColors = listOf(PlasmaCyan, PlasmaViolet, PlasmaMagenta),
                                minHeight = 50.dp,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_open_3d_ai_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("3D AI Talk", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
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
    modifier: Modifier = Modifier
) {
    PlasmorphicCard(
        modifier = modifier,
        gradientColors = gradientColors,
        cornerRadius = 18.dp,
        animateBorder = false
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
    val emojiScale by bobAnim.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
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
                    .scale(emojiScale)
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
    onBack: () -> Unit,
    onItemMastered: (String) -> Unit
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
                    text = "${category.titleBn} • Tap to hear soft voice!",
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
                onItemMastered = onItemMastered
            )
            LearningCategory.BANGLA -> AlphabetFlashcardStudio(
                items = CurriculumCatalog.banglaAlphabet,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onItemMastered = onItemMastered
            )
            LearningCategory.ARABIC -> AlphabetFlashcardStudio(
                items = CurriculumCatalog.arabicAlphabet,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onItemMastered = onItemMastered
            )
            LearningCategory.NUMBERS -> NumbersCountingStudio(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onItemMastered = onItemMastered
            )
            LearningCategory.COLORS -> ColorsSplashStudio(
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onItemMastered = onItemMastered
            )
        }
    }
}

@Composable
private fun AlphabetFlashcardStudio(
    items: List<AlphabetLessonItem>,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onItemMastered: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var bounceTrigger by remember { mutableStateOf(false) }
    var tracingMode by remember { mutableStateOf(false) }
    val item = items[currentIndex]

    val cardScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_bounce"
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal quick letter selector strip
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

        // Flashcard vs Rainbow Finger Tracing Segmented Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    voiceEngine.vibrateGentle()
                    tracingMode = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("mode_flashcard_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!tracingMode) item.accentColor else ext.surfaceCard,
                    contentColor = if (!tracingMode) Color.White else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("✨ Flashcard", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTapChime(783.99)
                    tracingMode = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("mode_rainbow_trace_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tracingMode) Color(0xFF9B5DE5) else ext.surfaceCard,
                    contentColor = if (tracingMode) Color.White else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("🌈 Finger Trace", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (tracingMode) {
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
        } else {
        // Giant Animated Flashcard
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
                    // Subtle radial pastel glow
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
                            .padding(24.dp),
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
                                    text = current.secondaryLabel,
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = current.symbol,
                                fontSize = 112.sp,
                                fontWeight = FontWeight.Bold,
                                color = current.accentColor
                            )
                            Text(text = current.emoji, fontSize = 62.sp)
                            Text(
                                text = current.word,
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${current.wordMeaning} • ${current.pronunciationHint}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.mutedText,
                                textAlign = TextAlign.Center
                            )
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
                                .height(52.dp)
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
    onItemMastered: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val items = CurriculumCatalog.numbersList
    var index by remember { mutableIntStateOf(0) }
    var tappedCount by remember { mutableIntStateOf(0) }
    var tracingNumber by remember { mutableStateOf(false) }
    val item = items[index]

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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    voiceEngine.vibrateGentle()
                    tracingNumber = false
                },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!tracingNumber) item.accentColor else ext.surfaceCard,
                    contentColor = if (!tracingNumber) Color.White else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("🔢 Count Objects", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = {
                    voiceEngine.vibrateGentle()
                    tracingNumber = true
                },
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (tracingNumber) Color(0xFF9B5DE5) else ext.surfaceCard,
                    contentColor = if (tracingNumber) Color.White else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("🌈 Trace Number", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (tracingNumber) {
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
        } else {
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
                    .padding(20.dp),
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
                        color = item.accentColor
                    )
                    IconButton(
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.speak("${item.wordEnglish}, ${item.wordBangla}", "bn-BD")
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(item.accentColor)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak number", tint = Color.White)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorsSplashStudio(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onItemMastered: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val colors = CurriculumCatalog.colorLessons
    var selectedIdx by remember { mutableIntStateOf(0) }
    val selected = colors[selectedIdx]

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .scale(blobScale)
                        .clip(CircleShape)
                        .background(selected.swatchColor)
                        .border(4.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .clickable {
                            voiceEngine.vibrateGentle(strong = true)
                            voiceEngine.playTapChime(740.0)
                            voiceEngine.speak("${selected.nameEnglish}! বাংলায় ${selected.nameBangla}!", "bn-BD")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = selected.objectEmoji, fontSize = 52.sp)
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
                        text = "Arabic: ${selected.nameArabic}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.mutedText
                    )
                    Text(
                        text = selected.examplePhrase,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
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
