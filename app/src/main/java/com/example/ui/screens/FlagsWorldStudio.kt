package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CountryFlagLesson
import com.example.data.CurriculumCatalog
import com.example.data.FlagPattern
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicSpringSegmentTab
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Pure cloth-wave displacement helper so flag wave geometry is deterministic and unit-testable.
 */
internal fun computeFlagWaveOffset(u: Float, phaseRad: Float, maxAmplitudePx: Float): Float {
    val clampedU = u.coerceIn(0f, 1f)
    // Pinned smoothly at the flagpole (u = 0) and billowing gracefully toward the fly edge (u = 1)
    return sin(phaseRad - clampedU * 2.4f * PI.toFloat()) * maxAmplitudePx * clampedU.pow(0.85f)
}

@Composable
fun FlagsWorldStudio(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onCountryLearned: (String) -> Unit
) {
    val ext = LocalEditorialColors.current
    val countries = CurriculumCatalog.countryFlags
    var selectedIdx by remember { mutableIntStateOf(0) }
    var mode by remember { mutableIntStateOf(0) } // 0 = Explore Waving Flags, 1 = Find the Flag!
    var windGustTrigger by remember { mutableStateOf(false) }

    val country = countries[selectedIdx]

    LaunchedEffect(selectedIdx, mode) {
        if (mode == 0) {
            voiceEngine.speak("${country.nameEnglish}! বাংলায় ${country.nameBangla}!", "bn-BD")
        }
    }
    LaunchedEffect(windGustTrigger) {
        if (windGustTrigger) {
            delay(520L)
            windGustTrigger = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 2 Spring-Animated Tabs (95% press-down, spring-back)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "🏳️ Waving Flags",
                selected = mode == 0,
                activeColor = country.accentColor,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.0)
                    mode = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("flags_mode_explore")
            )
            PlasmorphicSpringSegmentTab(
                label = "🎯 Find the Flag!",
                selected = mode == 1,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.18)
                    mode = 1
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("flags_mode_quiz")
            )
        }

        if (mode == 1) {
            FindTheFlagChallenge(
                countries = countries,
                childNameBn = childNameBn,
                voiceEngine = voiceEngine,
                onCountryWon = onCountryLearned,
                modifier = Modifier.weight(1f)
            )
        } else {
            // Horizontal Country Selector Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(countries) { idx, item ->
                    val isSel = idx == selectedIdx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) item.accentColor else ext.surfaceCard,
                        border = BorderStroke(1.2.dp, if (isSel) Color.White else ext.hairline),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable {
                                voiceEngine.vibrateGentle()
                                voiceEngine.playFlagBreezeChime()
                                selectedIdx = idx
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = item.emojiFlag, fontSize = 22.sp)
                            Text(
                                text = item.nameEnglish,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Main Animated Waving Flag Showcase Card
            AnimatedContent(
                targetState = country,
                transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(160)) },
                label = "flag_showcase",
                modifier = Modifier.weight(1f)
            ) { current ->
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(2.dp, current.accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("waving_flag_card")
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
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = current.accentColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${selectedIdx + 1}/${countries.size} • Tap flag for wind!",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = current.accentColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    windGustTrigger = true
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playFlagBreezeChime()
                                    voiceEngine.speak("${current.nameEnglish}! বাংলায় ${current.nameBangla}! ${current.funFact}", "bn-BD")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(current.accentColor)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear country name", tint = Color.White)
                            }
                        }

                        // Real-Time 60fps Animated Waving Cloth Flag Stage
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF1A3A7A), Color(0xFF3E8EDE), Color(0xFF8CD3FF))
                                    )
                                )
                                .clickable {
                                    windGustTrigger = true
                                    voiceEngine.vibrateGentle(strong = true)
                                    voiceEngine.playFlagBreezeChime()
                                    voiceEngine.speak("${current.nameEnglish}! বাংলায় ${current.nameBangla}!", "bn-BD")
                                }
                                .testTag("animated_waving_flag_canvas")
                        ) {
                            AnimatedWavingFlagCanvas(
                                pattern = current.pattern,
                                windGust = windGustTrigger,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Multilingual Country Name & Capital Info
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${current.nameEnglish} • ${current.nameBangla}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "العربية: ${current.nameArabic}  •  🏛️ ${current.capital}",
                                style = MaterialTheme.typography.labelLarge,
                                color = current.accentColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = current.funFact,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        PlasmorphicBouncyButton(
                            onClick = {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playSuccessFanfare()
                                voiceEngine.speak("সাবাশ $childNameBn! তুমি ${current.nameBangla}-এর পতাকা চিনেছো!", "bn-BD")
                                onCountryLearned("Country ${current.nameEnglish} (${current.nameBangla})")
                                selectedIdx = (selectedIdx + 1) % countries.size
                            },
                            gradientColors = listOf(current.accentColor, PlasmaCyan, PlasmaViolet),
                            minHeight = 50.dp,
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("claim_flag_star_button")
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "I Know ${current.nameEnglish}! (+5⭐)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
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
                        voiceEngine.playTabPop(0.92)
                        selectedIdx = if (selectedIdx > 0) selectedIdx - 1 else countries.lastIndex
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.playTabPop(1.08)
                        selectedIdx = (selectedIdx + 1) % countries.size
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Next Country")
                }
            }
        }
    }
}

@Composable
private fun FindTheFlagChallenge(
    countries: List<CountryFlagLesson>,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onCountryWon: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalEditorialColors.current
    var roundKey by remember { mutableIntStateOf(0) }
    val roundOptions = remember(roundKey) { countries.shuffled().take(3) }
    val target = remember(roundKey) { roundOptions.random() }
    var pickedId by remember(roundKey) { mutableStateOf<String?>(null) }

    LaunchedEffect(roundKey) {
        voiceEngine.speak("ইউসুফ, ${target.nameBangla}-এর পতাকা কোনটি? Find ${target.nameEnglish}!", "bn-BD")
    }

    LaunchedEffect(pickedId) {
        if (pickedId == target.id) {
            delay(950L)
            roundKey++
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF1E1145),
            border = BorderStroke(1.5.dp, PlasmaCyan.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎯 Tap the Waving Flag of:",
                        style = MaterialTheme.typography.labelLarge,
                        color = PlasmaGold
                    )
                    Text(
                        text = "${target.nameEnglish} • ${target.nameBangla}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = {
                        voiceEngine.speak("Find ${target.nameEnglish}! ${target.nameBangla}-এর পতাকা কোনটি?", "bn-BD")
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PlasmaPink)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Repeat country name", tint = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            roundOptions.forEachIndexed { idx, opt ->
                val isPicked = pickedId == opt.id
                val isRight = opt.id == target.id
                val borderColor = when {
                    isPicked && isRight -> PlasmaMint
                    isPicked && !isRight -> PlasmaOrange
                    else -> ext.hairline
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(if (isPicked) 3.dp else 1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("flag_quiz_option_$idx")
                        .clickable {
                            pickedId = opt.id
                            if (isRight) {
                                voiceEngine.vibrateGentle(strong = true)
                                voiceEngine.playSuccessFanfare()
                                voiceEngine.speak("সাবাশ $childNameBn! এটা ${opt.nameBangla}!", "bn-BD")
                                onCountryWon("Found Flag ${opt.nameEnglish}")
                            } else {
                                voiceEngine.vibrateGentle()
                                voiceEngine.playGentleTryAgain()
                                voiceEngine.speak("এটা ${opt.nameBangla}! আরেকবার চেষ্টা করো!", "bn-BD")
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(155.dp)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFF1F4287), Color(0xFF5FA8D3)))
                                )
                        ) {
                            AnimatedWavingFlagCanvas(
                                pattern = opt.pattern,
                                windGust = isPicked && isRight,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPicked && isRight) "🌟 ${opt.nameEnglish}!" else if (isPicked) "That's ${opt.nameEnglish}!" else "Tap to Choose!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isPicked && isRight) PlasmaMint else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isPicked) "${opt.nameBangla} • ${opt.capital}" else "Wave & check!",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom 60fps real-time waving cloth flag renderer with golden flagpole,
 * 36 sinusoidal fabric strips, dynamic crest/valley light shading, and vector national emblems.
 */
@Composable
fun AnimatedWavingFlagCanvas(
    pattern: FlagPattern,
    windGust: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "flag_cloth_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 1900, easing = LinearEasing)),
        label = "flag_phase"
    )
    val gustAmp by animateFloatAsState(
        targetValue = if (windGust) 1.75f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "wind_gust"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle drifting clouds in the sky
        drawCircle(Color.White.copy(alpha = 0.22f), radius = h * 0.16f, center = Offset(w * 0.78f, h * 0.22f))
        drawCircle(Color.White.copy(alpha = 0.18f), radius = h * 0.12f, center = Offset(w * 0.86f, h * 0.26f))
        drawCircle(Color.White.copy(alpha = 0.16f), radius = h * 0.13f, center = Offset(w * 0.28f, h * 0.18f))

        // Metallic Golden Flagpole
        val poleX = w * 0.13f
        val poleTop = h * 0.10f
        val poleBottom = h * 0.94f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFB58320), Color(0xFFFFE57F), Color(0xFF9C6B14)),
                startX = poleX - 5f,
                endX = poleX + 5f
            ),
            start = Offset(poleX, poleTop),
            end = Offset(poleX, poleBottom),
            strokeWidth = (w * 0.024f).coerceIn(5f, 11f),
            cap = StrokeCap.Round
        )
        // Golden Pole Finial Orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF8C5), Color(0xFFFFC107), Color(0xFF9E6D08)),
                center = Offset(poleX - 2f, poleTop - 4f),
                radius = (w * 0.042f).coerceIn(8f, 16f)
            ),
            radius = (w * 0.036f).coerceIn(7f, 14f),
            center = Offset(poleX, poleTop - 2f)
        )

        // Flag cloth bounding box attached to pole
        val flagLeft = poleX + (w * 0.012f)
        val flagW = w * 0.76f
        val flagH = (h * 0.62f).coerceAtMost(flagW * 0.66f)
        val flagTop = h * 0.18f
        val maxAmp = (flagH * 0.085f) * gustAmp

        val strips = 36
        val stripW = flagW / strips

        for (i in 0 until strips) {
            val u0 = i.toFloat() / strips
            val uMid = (i + 0.5f) / strips
            val x = flagLeft + u0 * flagW
            val dy = computeFlagWaveOffset(uMid, wavePhase, maxAmp)
            val topY = flagTop + dy
            val drawW = stripW + 1.4f // tiny overlap prevents sub-pixel hairlines

            // Draw base pattern for this cloth strip
            drawFlagStrip(pattern, uMid, x, topY, drawW, flagH)

            // Realistic cloth fold light & shadow modulation
            val slope = cos(wavePhase - uMid * 2.4f * PI.toFloat())
            val foldStrength = (uMid * 0.9f).coerceIn(0f, 1f)
            if (slope > 0f) {
                drawRect(
                    color = Color.White.copy(alpha = (slope * 0.18f * foldStrength).coerceIn(0f, 0.22f)),
                    topLeft = Offset(x, topY),
                    size = Size(drawW, flagH)
                )
            } else {
                drawRect(
                    color = Color.Black.copy(alpha = (-slope * 0.20f * foldStrength).coerceIn(0f, 0.24f)),
                    topLeft = Offset(x, topY),
                    size = Size(drawW, flagH)
                )
            }
        }

        // Draw wave-transformed central / canton emblems right on the moving cloth
        drawFlagEmblemOverlay(
            pattern = pattern,
            flagLeft = flagLeft,
            flagTop = flagTop,
            flagW = flagW,
            flagH = flagH,
            wavePhase = wavePhase,
            maxAmp = maxAmp
        )

        // Wind gust sparkles when tapped
        if (windGust) {
            for (s in 0 until 4) {
                val sy = flagTop + flagH * (0.2f + s * 0.2f)
                val sx = flagLeft + flagW * (0.3f + s * 0.16f)
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(sx, sy),
                    end = Offset(sx + flagW * 0.18f, sy - 6f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawFlagStrip(
    pattern: FlagPattern,
    u: Float,
    x: Float,
    topY: Float,
    w: Float,
    h: Float
) {
    when (pattern) {
        FlagPattern.BANGLADESH -> {
            drawRect(Color(0xFF006A4E), Offset(x, topY), Size(w, h))
        }
        FlagPattern.SAUDI_ARABIA -> {
            drawRect(Color(0xFF006C35), Offset(x, topY), Size(w, h))
        }
        FlagPattern.JAPAN -> {
            drawRect(Color(0xFFFFFFFF), Offset(x, topY), Size(w, h))
        }
        FlagPattern.TURKEY -> {
            drawRect(Color(0xFFE30A17), Offset(x, topY), Size(w, h))
        }
        FlagPattern.BRAZIL -> {
            drawRect(Color(0xFF009C3B), Offset(x, topY), Size(w, h))
        }
        FlagPattern.CANADA -> {
            val col = if (u < 0.25f || u > 0.75f) Color(0xFFFF0000) else Color.White
            drawRect(col, Offset(x, topY), Size(w, h))
        }
        FlagPattern.FRANCE -> {
            val col = when {
                u < 1f / 3f -> Color(0xFF0055A4)
                u < 2f / 3f -> Color.White
                else -> Color(0xFFEF4135)
            }
            drawRect(col, Offset(x, topY), Size(w, h))
        }
        FlagPattern.ITALY -> {
            val col = when {
                u < 1f / 3f -> Color(0xFF009246)
                u < 2f / 3f -> Color.White
                else -> Color(0xFFCE2B37)
            }
            drawRect(col, Offset(x, topY), Size(w, h))
        }
        FlagPattern.GERMANY -> {
            val bh = h / 3f
            drawRect(Color(0xFF141414), Offset(x, topY), Size(w, bh))
            drawRect(Color(0xFFDD0000), Offset(x, topY + bh), Size(w, bh))
            drawRect(Color(0xFFFFCE00), Offset(x, topY + bh * 2f), Size(w, bh + 1f))
        }
        FlagPattern.INDIA -> {
            val bh = h / 3f
            drawRect(Color(0xFFFF9933), Offset(x, topY), Size(w, bh))
            drawRect(Color.White, Offset(x, topY + bh), Size(w, bh))
            drawRect(Color(0xFF138808), Offset(x, topY + bh * 2f), Size(w, bh + 1f))
        }
        FlagPattern.EGYPT -> {
            val bh = h / 3f
            drawRect(Color(0xFFCE1126), Offset(x, topY), Size(w, bh))
            drawRect(Color.White, Offset(x, topY + bh), Size(w, bh))
            drawRect(Color(0xFF111111), Offset(x, topY + bh * 2f), Size(w, bh + 1f))
        }
        FlagPattern.PAKISTAN -> {
            val col = if (u < 0.26f) Color.White else Color(0xFF01411C)
            drawRect(col, Offset(x, topY), Size(w, h))
        }
        FlagPattern.USA -> {
            val stripeCount = 13
            val sh = h / stripeCount
            for (s in 0 until stripeCount) {
                val isCanton = u < 0.42f && s < 7
                val col = when {
                    isCanton -> Color(0xFF3C3B6E)
                    s % 2 == 0 -> Color(0xFFB22234)
                    else -> Color.White
                }
                drawRect(col, Offset(x, topY + s * sh), Size(w, sh + 0.6f))
            }
        }
        FlagPattern.MALAYSIA -> {
            val stripeCount = 14
            val sh = h / stripeCount
            for (s in 0 until stripeCount) {
                val isCanton = u < 0.48f && s < 8
                val col = when {
                    isCanton -> Color(0xFF010066)
                    s % 2 == 0 -> Color(0xFFCC0001)
                    else -> Color.White
                }
                drawRect(col, Offset(x, topY + s * sh), Size(w, sh + 0.6f))
            }
        }
        FlagPattern.UK -> {
            drawRect(Color(0xFF012169), Offset(x, topY), Size(w, h))
            // White & red vertical cross bar in center
            if (u in 0.40f..0.60f) {
                drawRect(Color.White, Offset(x, topY), Size(w, h))
            }
            if (u in 0.44f..0.56f) {
                drawRect(Color(0xFFC8102E), Offset(x, topY), Size(w, h))
            }
            // White & red horizontal cross bar
            drawRect(Color.White, Offset(x, topY + h * 0.38f), Size(w, h * 0.24f))
            drawRect(Color(0xFFC8102E), Offset(x, topY + h * 0.43f), Size(w, h * 0.14f))
        }
        FlagPattern.AUSTRALIA -> {
            drawRect(Color(0xFF00008B), Offset(x, topY), Size(w, h))
            if (u < 0.48f) {
                val ch = h * 0.5f
                if (u in 0.18f..0.30f) drawRect(Color.White, Offset(x, topY), Size(w, ch))
                if (u in 0.21f..0.27f) drawRect(Color(0xFFC8102E), Offset(x, topY), Size(w, ch))
                drawRect(Color.White, Offset(x, topY + ch * 0.36f), Size(w, ch * 0.28f))
                drawRect(Color(0xFFC8102E), Offset(x, topY + ch * 0.42f), Size(w, ch * 0.16f))
            }
        }
    }
}

private fun DrawScope.drawFlagEmblemOverlay(
    pattern: FlagPattern,
    flagLeft: Float,
    flagTop: Float,
    flagW: Float,
    flagH: Float,
    wavePhase: Float,
    maxAmp: Float
) {
    fun waveYAt(u: Float): Float = flagTop + computeFlagWaveOffset(u, wavePhase, maxAmp)
    fun waveTiltDeg(u: Float): Float {
        val d1 = computeFlagWaveOffset((u - 0.03f).coerceIn(0f, 1f), wavePhase, maxAmp)
        val d2 = computeFlagWaveOffset((u + 0.03f).coerceIn(0f, 1f), wavePhase, maxAmp)
        return (atan2((d2 - d1).toDouble(), (flagW * 0.06f).toDouble()) * 180.0 / PI).toFloat()
    }

    when (pattern) {
        FlagPattern.BANGLADESH -> {
            val u = 0.45f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            drawCircle(Color(0xFFF42A41), radius = flagH * 0.30f, center = Offset(cx, cy))
        }
        FlagPattern.JAPAN -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            drawCircle(Color(0xFFBC002D), radius = flagH * 0.29f, center = Offset(cx, cy))
        }
        FlagPattern.TURKEY -> {
            val u = 0.42f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            drawCircle(Color.White, radius = flagH * 0.22f, center = Offset(cx, cy))
            drawCircle(Color(0xFFE30A17), radius = flagH * 0.18f, center = Offset(cx + flagH * 0.07f, cy))
            drawStarSymbol(Offset(cx + flagH * 0.24f, cy), flagH * 0.11f, Color.White)
        }
        FlagPattern.PAKISTAN -> {
            val u = 0.62f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            drawCircle(Color.White, radius = flagH * 0.23f, center = Offset(cx, cy))
            drawCircle(Color(0xFF01411C), radius = flagH * 0.19f, center = Offset(cx + flagH * 0.08f, cy - flagH * 0.05f))
            drawStarSymbol(Offset(cx + flagH * 0.17f, cy - flagH * 0.12f), flagH * 0.09f, Color.White)
        }
        FlagPattern.BRAZIL -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            rotate(waveTiltDeg(u), pivot = Offset(cx, cy)) {
                val diamond = Path().apply {
                    moveTo(cx, cy - flagH * 0.36f)
                    lineTo(cx + flagW * 0.34f, cy)
                    lineTo(cx, cy + flagH * 0.36f)
                    lineTo(cx - flagW * 0.34f, cy)
                    close()
                }
                drawPath(diamond, Color(0xFFFFDF00))
                drawCircle(Color(0xFF002776), radius = flagH * 0.21f, center = Offset(cx, cy))
                drawLine(
                    color = Color.White,
                    start = Offset(cx - flagH * 0.19f, cy + flagH * 0.02f),
                    end = Offset(cx + flagH * 0.19f, cy - flagH * 0.04f),
                    strokeWidth = (flagH * 0.04f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
            }
        }
        FlagPattern.INDIA -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            val r = flagH * 0.135f
            drawCircle(Color(0xFF000080), radius = r, center = Offset(cx, cy), style = Stroke(width = 2.6f))
            for (k in 0 until 12) {
                val a = k * PI / 6.0
                drawLine(
                    color = Color(0xFF000080),
                    start = Offset(cx, cy),
                    end = Offset(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat()),
                    strokeWidth = 1.5f
                )
            }
        }
        FlagPattern.CANADA -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            rotate(waveTiltDeg(u), pivot = Offset(cx, cy)) {
                drawStarSymbol(Offset(cx, cy - flagH * 0.02f), flagH * 0.22f, Color(0xFFFF0000))
                drawLine(
                    color = Color(0xFFFF0000),
                    start = Offset(cx, cy + flagH * 0.08f),
                    end = Offset(cx, cy + flagH * 0.28f),
                    strokeWidth = (flagH * 0.045f).coerceAtLeast(3f),
                    cap = StrokeCap.Round
                )
            }
        }
        FlagPattern.SAUDI_ARABIA -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            rotate(waveTiltDeg(u), pivot = Offset(cx, cy)) {
                // Stylized Shahada decorative calligraphy strokes + white sword below
                drawLine(Color.White, Offset(cx - flagW * 0.22f, cy - flagH * 0.12f), Offset(cx + flagW * 0.22f, cy - flagH * 0.12f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx - flagW * 0.16f, cy - flagH * 0.02f), Offset(cx + flagW * 0.18f, cy - flagH * 0.02f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx - flagW * 0.20f, cy + flagH * 0.14f), Offset(cx + flagW * 0.20f, cy + flagH * 0.14f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            }
        }
        FlagPattern.EGYPT -> {
            val u = 0.50f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.5f
            drawStarSymbol(Offset(cx, cy), flagH * 0.11f, Color(0xFFC09300))
        }
        FlagPattern.USA -> {
            for (r in 0 until 3) {
                for (c in 0 until 4) {
                    val u = 0.07f + c * 0.095f
                    val sx = flagLeft + flagW * u
                    val sy = waveYAt(u) + flagH * (0.11f + r * 0.15f)
                    drawCircle(Color.White, radius = (flagH * 0.025f).coerceAtLeast(2.2f), center = Offset(sx, sy))
                }
            }
        }
        FlagPattern.MALAYSIA -> {
            val u = 0.22f
            val cx = flagLeft + flagW * u
            val cy = waveYAt(u) + flagH * 0.28f
            drawCircle(Color(0xFFFFCC00), radius = flagH * 0.15f, center = Offset(cx, cy))
            drawCircle(Color(0xFF010066), radius = flagH * 0.12f, center = Offset(cx + flagH * 0.05f, cy))
            drawStarSymbol(Offset(cx + flagH * 0.16f, cy), flagH * 0.09f, Color(0xFFFFCC00))
        }
        FlagPattern.AUSTRALIA -> {
            val starCoords = listOf(
                0.24f to 0.72f,
                0.70f to 0.28f,
                0.78f to 0.48f,
                0.66f to 0.54f,
                0.72f to 0.76f
            )
            starCoords.forEachIndexed { i, (u, v) ->
                drawStarSymbol(
                    center = Offset(flagLeft + flagW * u, waveYAt(u) + flagH * v),
                    radius = if (i == 0) flagH * 0.11f else flagH * 0.075f,
                    color = Color.White
                )
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawStarSymbol(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val innerR = radius * 0.44f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else innerR
        val angle = -PI / 2.0 + i * PI / 5.0
        val px = center.x + (cos(angle) * r).toFloat()
        val py = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color)
}
