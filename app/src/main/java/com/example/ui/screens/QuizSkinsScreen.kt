package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CurriculumCatalog
import com.example.data.LearnerProfile
import com.example.ui.components.Plasmorphic3DCharacterOrb
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.SpiderHeroBadgeCanvas
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay

@Composable
fun QuizSkinsScreen(
    profile: LearnerProfile,
    voiceEngine: VoiceAndMusicEngine,
    reviewQueue: Set<String> = emptySet(),
    onQuizItemMissed: (String) -> Unit = {},
    onQuizItemMastered: (String) -> Unit = {},
    onQuizCompleted: (scorePercent: Int, starsEarned: Int, summary: String) -> Unit,
    onSelectSkin: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    var questions by remember { mutableStateOf(CurriculumCatalog.generateQuizQuestions(6, reviewQueue)) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var chosenOption by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }

    val activeQuestion = questions.getOrNull(currentIdx)

    LaunchedEffect(currentIdx, finished) {
        if (!finished && activeQuestion != null) {
            voiceEngine.speak(activeQuestion.spokenPrompt, activeQuestion.spokenLocale)
        }
    }

    LaunchedEffect(chosenOption) {
        if (chosenOption != -1 && activeQuestion != null) {
            delay(850L)
            if (currentIdx < questions.lastIndex) {
                currentIdx++
                chosenOption = -1
            } else {
                finished = true
                val pct = ((correctCount.toFloat() / questions.size) * 100).toInt().coerceIn(0, 100)
                val stars = (correctCount * 5 + 10).coerceAtLeast(10)
                voiceEngine.playSuccessFanfare()
                voiceEngine.speak(
                    "সাবাশ ${profile.childNameBangla}! কুইজে $correctCount টি সঠিক উত্তর দিয়েছো!",
                    "bn-BD"
                )
                onQuizCompleted(pct, stars, "Quiz completed: $correctCount/${questions.size} correct ($pct%)")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Hero Quiz & Suits",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (reviewQueue.isNotEmpty()) {
                            "🧠 ${reviewQueue.size} Smart Review boost(s) active • Unlock glowing suits!"
                        } else {
                            "Earn stars to unlock glowing 3D Spider-Hero suits!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (reviewQueue.isNotEmpty()) PlasmaCyan else ext.mutedText
                    )
                }
                Plasmorphic3DCharacterOrb(
                    drawableRes = R.drawable.img_spider_buddy_card_1796497934738,
                    contentDescription = "3D Quiz Hero",
                    sizeDp = 64.dp,
                    onTap = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playTapChime(880.0)
                        voiceEngine.speak("সাবাশ ${profile.childNameBangla}! চলো কুইজ জিতি!", "bn-BD")
                    }
                )
            }
        }

        // Plasmorphic Quiz Card
        item {
            PlasmorphicCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (finished) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🌟🏆🌟", fontSize = 48.sp)
                        Text(
                            text = "Awesome Job, ${profile.childNameEnglish}!",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "You answered $correctCount of ${questions.size} questions right!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ext.mutedText
                        )
                        PlasmorphicBouncyButton(
                            onClick = {
                                questions = CurriculumCatalog.generateQuizQuestions(6, reviewQueue)
                                currentIdx = 0
                                correctCount = 0
                                chosenOption = -1
                                finished = false
                            },
                            gradientColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_play_again_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Start New Quiz!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                } else if (activeQuestion != null) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Q${currentIdx + 1}/${questions.size} • ${activeQuestion.category.titleEn}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PlasmaPink
                            )
                            IconButton(
                                onClick = {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.speak(activeQuestion.spokenPrompt, activeQuestion.spokenLocale)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(PlasmaPink, PlasmaViolet)))
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Hear question",
                                    tint = Color.White
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (currentIdx + 1).toFloat() / questions.size },
                            color = PlasmaCyan,
                            trackColor = PlasmaViolet.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1E1045),
                            border = BorderStroke(1.5.dp, PlasmaCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (activeQuestion.isReviewBoost) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = PlasmaMint.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, PlasmaMint),
                                        modifier = Modifier.testTag("quiz_smart_review_badge")
                                    ) {
                                        Text(
                                            text = "🔄 Spidey Smart Review",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = PlasmaMint,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = activeQuestion.displayClue,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PlasmaGold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = activeQuestion.promptBangla,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = activeQuestion.promptEnglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlasmaCyan,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // 3 Big Bouncy Multicolor Options
                        val optionGradients = listOf(
                            listOf(PlasmaPink, PlasmaOrange),
                            listOf(PlasmaCyan, PlasmaViolet),
                            listOf(PlasmaMint, Color(0xFF00BBF9))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeQuestion.options.forEachIndexed { idx, opt ->
                                val isChosen = chosenOption == idx
                                val isCorrect = idx == activeQuestion.correctIndex
                                val highlightBg by animateColorAsState(
                                    targetValue = when {
                                        chosenOption != -1 && isCorrect -> PlasmaMint
                                        isChosen && !isCorrect -> MaterialTheme.colorScheme.error
                                        else -> Color.Transparent
                                    },
                                    label = "quiz_opt"
                                )
                                val btnColors = if (highlightBg != Color.Transparent) {
                                    listOf(highlightBg, highlightBg.copy(alpha = 0.8f))
                                } else {
                                    optionGradients[idx % optionGradients.size]
                                }
                                PlasmorphicBouncyButton(
                                    onClick = {
                                        if (chosenOption == -1) {
                                            chosenOption = idx
                                            if (isCorrect) {
                                                correctCount++
                                                if (activeQuestion.isReviewBoost && activeQuestion.reviewKey.isNotBlank()) {
                                                    onQuizItemMastered(activeQuestion.reviewKey)
                                                }
                                                voiceEngine.vibrateGentle(strong = true)
                                                voiceEngine.playSuccessFanfare()
                                            } else {
                                                if (activeQuestion.reviewKey.isNotBlank()) {
                                                    onQuizItemMissed(activeQuestion.reviewKey)
                                                }
                                                voiceEngine.vibrateGentle()
                                                voiceEngine.playGentleTryAgain()
                                            }
                                        }
                                    },
                                    gradientColors = btnColors,
                                    minHeight = 58.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_option_$idx")
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collectible Spider-Hero Wardrobe Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spider-Hero Collectible Suits",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PlasmaGold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF1E1436), modifier = Modifier.size(16.dp))
                        Text(
                            "${profile.totalStars} Stars",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1E1436)
                        )
                    }
                }
            }
        }

        items(CurriculumCatalog.spiderHeroSkins, key = { it.id }) { skin ->
            val unlocked = profile.totalStars >= skin.requiredStars || skin.id in profile.unlockedSkins
            val equipped = profile.selectedSkinId == skin.id
            PlasmorphicCard(
                gradientColors = if (equipped) listOf(Color(0xFF21104F), Color(0xFF4A1878)) else null,
                cornerRadius = 22.dp,
                animateBorder = equipped,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SpiderHeroBadgeCanvas(
                        skin = skin,
                        modifier = Modifier.size(62.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = skin.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (equipped) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${skin.banglaName} • ${skin.tagline}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (equipped) PlasmaGold else ext.mutedText
                        )
                        if (!unlocked) {
                            val prog = (profile.totalStars.toFloat() / skin.requiredStars.coerceAtLeast(1)).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { prog },
                                color = PlasmaPink,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                            Text(
                                text = "Need ${skin.requiredStars} stars to unlock",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlasmaPink
                            )
                        }
                    }

                    if (unlocked) {
                        PlasmorphicBouncyButton(
                            onClick = {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playTapChime(783.99)
                                onSelectSkin(skin.id)
                            },
                            enabled = !equipped,
                            gradientColors = listOf(skin.suitPrimary, PlasmaViolet),
                            minHeight = 44.dp,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("equip_skin_${skin.id}")
                        ) {
                            if (equipped) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Active", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            } else {
                                Text("Wear", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.hairline.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked suit", tint = ext.mutedText)
                        }
                    }
                }
            }
        }
    }
}
