package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.SpiderHeroSkin
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import com.example.viewmodel.AiStreamState
import com.example.viewmodel.CelebrationBanner
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FloatingSpiderCompanionOverlay(
    skin: SpiderHeroSkin,
    onTapCompanion: () -> Unit,
    onDragStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val avatarSizePx = with(density) { 92.dp.toPx() }

        var offsetX by remember { mutableFloatStateOf((maxW - avatarSizePx - 20f).coerceAtLeast(16f)) }
        var offsetY by remember { mutableFloatStateOf((maxH * 0.60f).coerceIn(140f, (maxH - avatarSizePx - 230f).coerceAtLeast(160f))) }
        var isPressed by remember { mutableStateOf(false) }
        var dragTiltY by remember { mutableFloatStateOf(0f) }

        val infiniteTransition = rememberInfiniteTransition(label = "spider_hover")
        val hoverDy by infiniteTransition.animateFloat(
            initialValue = -12f,
            targetValue = 12f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hover_dy"
        )
        val swingDx by infiniteTransition.animateFloat(
            initialValue = -8f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(
                animation = tween(2300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "swing_dx"
        )
        val spinAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "plasma_spin"
        )
        val bounceScale by animateFloatAsState(
            targetValue = if (isPressed) 1.24f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioHighBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "bounce"
        )
        val smoothDragYaw by animateFloatAsState(
            targetValue = dragTiltY,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "drag_yaw"
        )

        LaunchedEffect(isPressed) {
            if (isPressed) {
                delay(260L)
                isPressed = false
            }
        }

        val currentX = (offsetX + swingDx).coerceIn(8f, (maxW - avatarSizePx - 8f).coerceAtLeast(8f))
        val currentY = (offsetY + hoverDy).coerceIn(80f, (maxH - avatarSizePx - 140f).coerceAtLeast(90f))

        // Glowing Rainbow Plasma Web Strand floating from top to the 3D Spider-Hero
        Canvas(modifier = Modifier.fillMaxSize()) {
            val anchorMaxX = (size.width - 40f).coerceAtLeast(40f)
            val anchor = Offset(x = (currentX + avatarSizePx * 0.5f).coerceIn(40f, anchorMaxX), y = 0f)
            val heroTop = Offset(x = currentX + avatarSizePx * 0.5f, y = currentY + 14f)
            val ctrl = Offset(
                x = (anchor.x + heroTop.x) / 2f + swingDx * 3.0f,
                y = heroTop.y * 0.55f
            )
            val webPath = Path().apply {
                moveTo(anchor.x, anchor.y)
                quadraticTo(ctrl.x, ctrl.y, heroTop.x, heroTop.y)
            }
            drawPath(
                path = webPath,
                brush = Brush.verticalGradient(
                    colors = listOf(PlasmaCyan.copy(alpha = 0.25f), PlasmaPink.copy(alpha = 0.65f), PlasmaGold.copy(alpha = 0.75f))
                ),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
                .size(92.dp)
                .scale(bounceScale)
                .testTag("floating_spider_companion")
                .pointerInput(maxW, maxH) {
                    detectDragGestures(
                        onDragStart = {
                            isPressed = true
                            onDragStart()
                        },
                        onDragEnd = { dragTiltY = 0f },
                        onDragCancel = { dragTiltY = 0f },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragTiltY = (dragAmount.x * 1.4f).coerceIn(-25f, 25f)
                            offsetX = (offsetX + dragAmount.x).coerceIn(12f, (maxW - avatarSizePx - 12f).coerceAtLeast(12f))
                            offsetY = (offsetY + dragAmount.y).coerceIn(90f, (maxH - avatarSizePx - 160f).coerceAtLeast(100f))
                        }
                    )
                }
                .clickable {
                    isPressed = true
                    onTapCompanion()
                },
            contentAlignment = Alignment.Center
        ) {
            // Spinning Iridescent Plasma Halo & Orbiting Stars
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension * 0.42f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            skin.suitPrimary.copy(alpha = 0.55f),
                            PlasmaCyan.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r * 1.32f
                    ),
                    radius = r * 1.32f,
                    center = center
                )
                rotate(degrees = spinAngle, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(PlasmaPink, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet, PlasmaPink)
                        ),
                        radius = r,
                        center = center,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
                val stars = listOf(PlasmaGold, PlasmaCyan, PlasmaPink)
                stars.forEachIndexed { idx, col ->
                    val rad = (spinAngle + idx * 120f) * PI / 180.0
                    val sx = center.x + cos(rad).toFloat() * (r * 1.10f)
                    val sy = center.y + sin(rad).toFloat() * (r * 1.10f)
                    drawCircle(color = col, radius = 5.5f, center = Offset(sx, sy))
                }
            }

            // Real 3D Pixar Spidey Character Portrait with 3D Perspective Tilt
            Image(
                painter = painterResource(id = R.drawable.img_spider_buddy_card_1796497934738),
                contentDescription = "3D Floating Spidey AI Companion",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(70.dp)
                    .graphicsLayer {
                        rotationY = smoothDragYaw + swingDx * 1.2f
                        cameraDistance = 12f * density.density
                    }
                    .clip(CircleShape)
                    .border(2.5.dp, Color.White.copy(alpha = 0.92f), CircleShape)
            )
        }
    }
}

@Composable
fun SpiderHeroBadgeCanvas(
    skin: SpiderHeroSkin,
    sparklePhase: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.37f

        // Soft glowing holographic halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    skin.suitPrimary.copy(alpha = 0.50f),
                    PlasmaCyan.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r * 1.48f
            ),
            radius = r * 1.48f,
            center = Offset(cx, cy)
        )

        // Suit outer rainbow rim
        drawCircle(
            brush = Brush.sweepGradient(listOf(PlasmaPink, PlasmaGold, PlasmaCyan, PlasmaViolet, PlasmaPink)),
            radius = r * 1.09f,
            center = Offset(cx, cy)
        )

        // Main mask sphere
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(skin.suitPrimary, skin.suitSecondary.copy(alpha = 0.92f))
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        // Radial web lines across mask
        val spokes = 8
        for (i in 0 until spokes) {
            val angle = (i * 2.0 * PI / spokes).toFloat()
            val endX = cx + cos(angle) * r * 0.95f
            val endY = cy + sin(angle) * r * 0.95f
            drawLine(
                color = Color(0xFF141413).copy(alpha = 0.35f),
                start = Offset(cx, cy),
                end = Offset(endX, endY),
                strokeWidth = 1.6f
            )
        }
        drawCircle(
            color = Color(0xFF141413).copy(alpha = 0.25f),
            radius = r * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4f)
        )

        // Expressive friendly hero eyes
        val leftEye = Path().apply {
            moveTo(cx - r * 0.14f, cy + r * 0.08f)
            quadraticTo(cx - r * 0.45f, cy - r * 0.35f, cx - r * 0.68f, cy - r * 0.08f)
            quadraticTo(cx - r * 0.42f, cy + r * 0.28f, cx - r * 0.14f, cy + r * 0.08f)
            close()
        }
        val rightEye = Path().apply {
            moveTo(cx + r * 0.14f, cy + r * 0.08f)
            quadraticTo(cx + r * 0.45f, cy - r * 0.35f, cx + r * 0.68f, cy - r * 0.08f)
            quadraticTo(cx + r * 0.42f, cy + r * 0.28f, cx + r * 0.14f, cy + r * 0.08f)
            close()
        }
        drawPath(leftEye, color = Color(0xFF141413), style = Stroke(width = 5.5f))
        drawPath(leftEye, color = skin.eyeGlow)
        drawPath(rightEye, color = Color(0xFF141413), style = Stroke(width = 5.5f))
        drawPath(rightEye, color = skin.eyeGlow)

        // Orbiting AI Gemini sparkle dots
        for (i in 0..2) {
            val a = sparklePhase + i * (2f * PI.toFloat() / 3f)
            val sx = cx + cos(a) * (r * 1.24f)
            val sy = cy + sin(a) * (r * 1.18f)
            drawCircle(
                color = if (i % 2 == 0) PlasmaGold else PlasmaCyan,
                radius = 4.5f,
                center = Offset(sx, sy)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpiderAiCompanionDialog(
    childNameEn: String,
    childNameBn: String,
    skin: SpiderHeroSkin,
    aiState: AiStreamState,
    onAskPrompt: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onStartAppTour: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalEditorialColors.current
    var customInput by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        PlasmorphicCard(
            modifier = Modifier.fillMaxWidth(0.92f),
            gradientColors = listOf(Color(0xF51A103D), Color(0xF52F1766), Color(0xF51B1040)),
            cornerRadius = 28.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Plasmorphic3DCharacterOrb(
                            drawableRes = R.drawable.img_spider_buddy_card_1796497934738,
                            contentDescription = "3D Spidey AI Teacher",
                            sizeDp = 64.dp,
                            onTap = onStartAppTour
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "3D Spidey AI Teacher",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "For $childNameEn ($childNameBn) • Gemini Brain",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlasmaCyan
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_companion_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close AI Companion",
                            tint = Color.White
                        )
                    }
                }

                // Bouncy Plasmorphic Tour CTA
                PlasmorphicBouncyButton(
                    onClick = onStartAppTour,
                    gradientColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_app_tour_button")
                ) {
                    Icon(Icons.Default.Explore, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Give $childNameBn a Voice Tour!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                // AI Speech Bubble
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF281959),
                    border = BorderStroke(1.2.dp, PlasmaCyan.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (aiState) {
                            AiStreamState.Idle -> {
                                Text(
                                    text = "হ্যালো সোনা ইউসুফ! আমি তোমার থ্রি-ডি স্পাইডি বন্ধু। আজকে আমরা ABC, বাংলা বর্ণমালা, আরবি হরফ, রংধনু ড্রয়িং আর মজার গেম খেলবো!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
                                )
                            }
                            AiStreamState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = PlasmaCyan,
                                        strokeWidth = 2.5.dp
                                    )
                                    Text(
                                        text = "Spidey is thinking with Gemini AI...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlasmaGold
                                    )
                                }
                            }
                            is AiStreamState.Streaming -> {
                                Text(
                                    text = aiState.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
                                )
                            }
                            is AiStreamState.Success -> {
                                Text(
                                    text = aiState.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    AssistChip(
                                        onClick = { onSpeakText(aiState.text) },
                                        label = { Text("Read Aloud", color = Color.White) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Read aloud",
                                                tint = PlasmaGold
                                            )
                                        }
                                    )
                                }
                            }
                            is AiStreamState.Error -> {
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFF9B9B)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "ASK SPIDEY QUICKLY",
                    style = MaterialTheme.typography.labelSmall,
                    color = PlasmaGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickPrompts = listOf(
                        "✨ Bangla Story" to "Tell a super short 3-sentence joyful Spider-Hero bedtime story in simple Bangla for Yusuf.",
                        "🚀 Learn Next?" to "Based on Yusuf's progress, warmly suggest the very next fun activity in Bangla and English.",
                        "🌈 3 Pretty Colors" to "Playfully teach Yusuf 3 pretty colors in Bangla and English.",
                        "🎉 Cheer Yusuf!" to "Give Yusuf Dawan a super warm, encouraging Spider-Hero cheer in soft Bangla!"
                    )
                    quickPrompts.forEach { (label, prompt) ->
                        AssistChip(
                            onClick = { onAskPrompt(prompt) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = PlasmaGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                // Custom question box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("companion_prompt_input"),
                        placeholder = {
                            Text(
                                "Ask Spidey anything...",
                                color = ext.onDarkShowcaseMuted
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    IconButton(
                        onClick = {
                            if (customInput.isNotBlank()) {
                                onAskPrompt(customInput.trim())
                                customInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(PlasmaPink, PlasmaViolet)))
                            .testTag("companion_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send to Spidey",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CelebrationOverlay(
    banner: CelebrationBanner?,
    onDismiss: () -> Unit
) {
    LaunchedEffect(banner) {
        if (banner != null) {
            delay(3400L)
            onDismiss()
        }
    }

    val burstAnim = rememberInfiniteTransition(label = "confetti_burst")
    val burstPhase by burstAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "confetti_phase"
    )

    AnimatedVisibility(
        visible = banner != null,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioHighBouncy)) + fadeIn(),
        exit = scaleOut() + fadeOut()
    ) {
        if (banner != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Multi-color animated confetti spark ring behind banner
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val confettiColors = listOf(PlasmaPink, PlasmaGold, PlasmaCyan, PlasmaMint, PlasmaViolet, PlasmaMagenta)
                    for (i in 0 until 16) {
                        val angle = (i / 16.0) * 2.0 * PI
                        val dist = (28f + burstPhase * 95f)
                        val cx = size.width / 2f + cos(angle).toFloat() * dist * 1.6f
                        val cy = size.height / 2f + sin(angle).toFloat() * dist * 0.55f
                        drawCircle(
                            color = confettiColors[i % confettiColors.size].copy(alpha = (1f - burstPhase).coerceIn(0.15f, 1f)),
                            radius = 6.5f * (1f - burstPhase * 0.4f),
                            center = Offset(cx, cy)
                        )
                    }
                }

                PlasmorphicCard(
                    gradientColors = listOf(Color(0xF52A1154), Color(0xF55A189A), Color(0xF5B5179E)),
                    cornerRadius = 22.dp,
                    onClick = onDismiss
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PlasmaGold, PlasmaOrange))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (banner.badgeEmoji != null) {
                                Text(
                                    text = banner.badgeEmoji,
                                    fontSize = 28.sp
                                )
                            } else {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Reward Star",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = PlasmaGold,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
            }
        }
    }
}
