package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.BadgeCategory
import com.example.data.BadgeStatus
import com.example.data.heroRankForEarnedBadges
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.PlasmorphicSpringSegmentTab
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet

@Composable
fun BadgeVaultScreen(
    childNameBn: String,
    badgeStatuses: List<BadgeStatus>,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit
) {
    val ext = LocalEditorialColors.current
    var selectedCategory by remember { mutableStateOf<BadgeCategory?>(null) }
    var statusTip by remember {
        mutableStateOf("🏅 Tap any badge to hear how $childNameBn wins it!")
    }

    val earnedCount = remember(badgeStatuses) { badgeStatuses.count { it.isEarned } }
    val totalCount = badgeStatuses.size.coerceAtLeast(1)
    val (rankEn, rankBn) = remember(earnedCount) { heroRankForEarnedBadges(earnedCount) }

    val filteredBadges = remember(badgeStatuses, selectedCategory) {
        val list = if (selectedCategory == null) badgeStatuses
        else badgeStatuses.filter { it.badge.category == selectedCategory }
        // Show earned badges first so Yusuf sees his shiny collection proudly at the top!
        list.sortedByDescending { it.isEarned }
    }
    val badgeRows = remember(filteredBadges) { filteredBadges.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        item {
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
                        .testTag("badge_vault_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hero Badge Vault",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "ইউসুফের ডিজিটাল ব্যাজ ও পুরস্কার",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PlasmaGold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF141413),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$earnedCount/$totalCount",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF141413)
                        )
                    }
                }
            }
        }

        // Hero Rank & Progress Showcase Banner
        item {
            PlasmorphicCard(
                gradientColors = listOf(Color(0xFF1D0F42), Color(0xFF4A157A), Color(0xFFB5179E)),
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rankEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = "$rankBn • $earnedCount of $totalCount Badges Earned",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlasmaGold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PlasmaGold, PlasmaOrange)))
                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏅", fontSize = 28.sp)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (earnedCount.toFloat() / totalCount).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = PlasmaGold,
                        trackColor = Color.White.copy(alpha = 0.22f)
                    )

                    Text(
                        text = statusTip,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // 95% Spring-Animated Category Filter Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PlasmorphicSpringSegmentTab(
                    label = "All",
                    selected = selectedCategory == null,
                    activeColor = PlasmaPink,
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.playTabPop(0.95)
                        selectedCategory = null
                    },
                    modifier = Modifier.weight(0.75f).testTag("badge_filter_all")
                )
                BadgeCategory.entries.forEachIndexed { idx, cat ->
                    val accent = when (cat) {
                        BadgeCategory.LESSONS -> PlasmaMint
                        BadgeCategory.GAMES -> PlasmaCyan
                        BadgeCategory.STREAKS -> PlasmaOrange
                    }
                    PlasmorphicSpringSegmentTab(
                        label = cat.label,
                        selected = selectedCategory == cat,
                        activeColor = accent,
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.playTabPop(1.03 + idx * 0.08)
                            selectedCategory = cat
                        },
                        modifier = Modifier.weight(1f).testTag("badge_filter_${cat.name.lowercase()}")
                    )
                }
            }
        }

        // 2-Column Digital Badge Medallion Grid
        items(badgeRows, key = { row -> row.joinToString("_") { it.badge.id } }) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { status ->
                    DigitalBadgeMedallionCard(
                        status = status,
                        voiceEngine = voiceEngine,
                        onTapped = { message -> statusTip = message },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DigitalBadgeMedallionCard(
    status: BadgeStatus,
    voiceEngine: VoiceAndMusicEngine,
    onTapped: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalEditorialColors.current
    val badge = status.badge
    var spinCount by remember { mutableIntStateOf(0) }

    val spinAngleState = animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "badge_spin_${badge.id}"
    )

    PlasmorphicCard(
        modifier = modifier.testTag("badge_card_${badge.id}"),
        gradientColors = if (status.isEarned) {
            listOf(badge.primaryColor.copy(alpha = 0.90f), badge.secondaryColor.copy(alpha = 0.85f))
        } else null,
        cornerRadius = 22.dp,
        animateBorder = status.isEarned,
        onClick = {
            voiceEngine.vibrateGentle(strong = status.isEarned)
            if (status.isEarned) {
                spinCount++
                voiceEngine.playSuccessFanfare()
                val locale = if (badge.id == "badge_bangla_star") "bn-BD" else "en-US"
                voiceEngine.speak(badge.celebrationSpeech, locale)
                onTapped("🏅 Earned! ${badge.titleEnglish} (${badge.titleBangla})")
            } else {
                voiceEngine.playTapChime(587.33)
                val remaining = (badge.targetValue - status.currentValue).coerceAtLeast(1)
                val hint = "${badge.titleEnglish}: ${badge.requirementText} ($remaining more to go!)"
                voiceEngine.speak("${badge.requirementText} to unlock the ${badge.titleEnglish} badge, Yusuf!", "en-US")
                onTapped("🔒 $hint")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Earned / Locked Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (status.isEarned) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Earned",
                        tint = PlasmaGold,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = ext.mutedText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Metallic Medallion Circle
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .graphicsLayer {
                        rotationY = spinAngleState.value
                        alpha = if (status.isEarned) 1f else 0.45f
                    }
                    .clip(CircleShape)
                    .background(
                        if (status.isEarned) Brush.radialGradient(listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.14f)))
                        else Brush.radialGradient(listOf(ext.hairline, Color.Transparent))
                    )
                    .border(
                        width = if (status.isEarned) 2.5.dp else 1.5.dp,
                        color = if (status.isEarned) Color.White.copy(alpha = 0.9f) else ext.hairline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = badge.emoji, fontSize = 34.sp)
            }

            Text(
                text = badge.titleEnglish,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (status.isEarned) Color.White else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = badge.titleBangla,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (status.isEarned) Color.White.copy(alpha = 0.92f) else ext.mutedText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Live Progress Bar & Count
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                LinearProgressIndicator(
                    progress = { status.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = if (status.isEarned) PlasmaGold else badge.primaryColor,
                    trackColor = if (status.isEarned) Color.Black.copy(alpha = 0.25f) else ext.hairline
                )
                Text(
                    text = if (status.isEarned) "✨ Unlocked!" else "${status.currentValue}/${badge.targetValue}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (status.isEarned) PlasmaGold else ext.mutedText
                )
            }
        }
    }
}
