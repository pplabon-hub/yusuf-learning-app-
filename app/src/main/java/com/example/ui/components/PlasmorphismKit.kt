package com.example.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen living Plasmorphism backdrop featuring smooth orbiting multi-color liquid plasma orbs,
 * iridescent aurora waves, and drifting magical star bubbles at 60fps.
 */
@Composable
fun PlasmorphicBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "plasma_backdrop")
    val phaseA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
        label = "plasma_a"
    )
    val phaseB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(15500, easing = LinearEasing)),
        label = "plasma_b"
    )
    val bubbleDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "bubble_drift"
    )

    val baseBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0E0826), Color(0xFF1A1042), Color(0xFF100A28)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFF8FA), Color(0xFFF6F1FF), Color(0xFFEFFBFF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orbAlpha = if (isDark) 0.34f else 0.28f

            // Orb 1 — Magenta-Pink Plasma
            val c1 = Offset(
                x = w * (0.22f + 0.18f * cos(phaseA)),
                y = h * (0.18f + 0.10f * sin(phaseB))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaPink.copy(alpha = orbAlpha), Color.Transparent),
                    center = c1,
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = c1
            )

            // Orb 2 — Electric Cyan Plasma
            val c2 = Offset(
                x = w * (0.82f + 0.16f * sin(phaseA)),
                y = h * (0.34f + 0.14f * cos(phaseB))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaCyan.copy(alpha = orbAlpha), Color.Transparent),
                    center = c2,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = c2
            )

            // Orb 3 — Vivid Violet Plasma
            val c3 = Offset(
                x = w * (0.30f + 0.22f * sin(phaseB)),
                y = h * (0.68f + 0.12f * cos(phaseA))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaViolet.copy(alpha = orbAlpha), Color.Transparent),
                    center = c3,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = c3
            )

            // Orb 4 — Sunny Gold & Mint Plasma
            val c4 = Offset(
                x = w * (0.76f + 0.16f * cos(phaseB)),
                y = h * (0.84f + 0.10f * sin(phaseA))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaGold.copy(alpha = orbAlpha * 0.95f), PlasmaMint.copy(alpha = orbAlpha * 0.45f), Color.Transparent),
                    center = c4,
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = c4
            )

            // Floating translucent glowing bubbles & sparkles
            val bubbleColors = listOf(PlasmaPink, PlasmaCyan, PlasmaGold, PlasmaMint, PlasmaViolet)
            for (i in 0 until 14) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val seedY = ((i * 41 + 7) % 100) / 100f
                val y = ((1f - ((seedY + bubbleDrift) % 1f)) * h)
                val x = (seedX * w) + sin(phaseA + i) * 18f
                val r = 6f + (i % 4) * 4.5f
                drawCircle(
                    color = bubbleColors[i % bubbleColors.size].copy(alpha = if (isDark) 0.26f else 0.22f),
                    radius = r,
                    center = Offset(x, y)
                )
            }
        }

        content()
    }
}

/**
 * Heavy-animated squishy 3D Jelly-Plasma button with:
 * - Bouncy spring scale on press
 * - Flowing multi-color gradient + animated glossy shimmer sweep
 * - 3D candy bottom lip + top specular highlight
 */
@Composable
fun PlasmorphicBouncyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
    enabled: Boolean = true,
    cornerRadius: Dp = 20.dp,
    minHeight: Dp = 52.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "jelly_btn_scale"
    )

    val shimmerTransition = rememberInfiniteTransition(label = "btn_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val effectiveColors = if (enabled) gradientColors else listOf(Color(0xFF9E98AE), Color(0xFF7D778C))

    Box(
        modifier = modifier
            .scale(pressScale)
            .heightIn(min = minHeight)
            .clip(shape)
            .background(Brush.linearGradient(colors = effectiveColors))
            .drawBehind {
                // 3D Bottom Candy Lip Shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(0f, size.height - 6.dp.toPx()),
                    size = Size(size.width, 6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
                // Glossy Top Candy Specular Reflection
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    ),
                    topLeft = Offset(4.dp.toPx(), 2.dp.toPx()),
                    size = Size((size.width - 8.dp.toPx()).coerceAtLeast(0f), size.height * 0.44f),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
                // Flowing Plasma Light Sweep
                if (enabled) {
                    val sweepW = size.width * 0.35f
                    val startX = shimmerProgress * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.32f), Color.Transparent),
                            start = Offset(startX, 0f),
                            end = Offset(startX + sweepW, size.height)
                        )
                    )
                }
            }
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                enabled = enabled,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Luminous Plasmorphic Card with animated iridescent rainbow border, frosted plasma surface,
 * glossy top highlight, and optional bouncy tap reaction.
 */
@Composable
fun PlasmorphicCard(
    modifier: Modifier = Modifier,
    gradientColors: List<Color>? = null,
    cornerRadius: Dp = 26.dp,
    animateBorder: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalEditorialColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "plasma_card_scale"
    )

    val borderAnim = rememberInfiniteTransition(label = "plasma_border")
    val borderRotation by borderAnim.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing)),
        label = "border_rot"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .scale(scale)
        .clip(shape)
        .then(
            if (gradientColors != null) {
                Modifier.background(Brush.linearGradient(colors = gradientColors))
            } else {
                Modifier.background(ext.glassSurface)
            }
        )
        .drawBehind {
            // Top luminous plasma sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = if (ext.isDark) 0.18f else 0.52f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.35f
                ),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            )
            // Animated iridescent rainbow border locked cleanly to the rounded perimeter
            if (animateBorder) {
                val angleRad = borderRotation * PI / 180.0
                val halfDiag = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat() * 0.55f
                val dx = cos(angleRad).toFloat() * halfDiag
                val dy = sin(angleRad).toFloat() * halfDiag
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            PlasmaPink,
                            PlasmaGold,
                            PlasmaMint,
                            PlasmaCyan,
                            PlasmaViolet,
                            PlasmaMagenta
                        ),
                        start = Offset(center.x - dx, center.y - dy),
                        end = Offset(center.x + dx, center.y + dy)
                    ),
                    style = Stroke(width = 2.6.dp.toPx()),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
            } else Modifier
        )

    Box(modifier = baseModifier, content = content)
}

/**
 * Interactive 3D Character Portal featuring touch-drag 3D perspective tilt,
 * continuous floating animation, spinning multi-color plasma energy rings, and tap bounce!
 */
@Composable
fun Plasmorphic3DCharacterOrb(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    sizeDp: Dp = 128.dp,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    var tapped by remember { mutableStateOf(false) }

    val smoothTiltX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "char_tilt_x"
    )
    val smoothTiltY by animateFloatAsState(
        targetValue = tiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "char_tilt_y"
    )
    val tapScale by animateFloatAsState(
        targetValue = if (tapped) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "char_tap_scale"
    )

    LaunchedEffect(tapped) {
        if (tapped) {
            delay(260L)
            tapped = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "char_3d_idle")
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "char_float"
    )
    val idleYaw by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "char_yaw"
    )
    val ringSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing)),
        label = "char_ring"
    )

    Box(
        modifier = modifier
            .size(sizeDp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDragCancel = {
                        tiltX = 0f
                        tiltY = 0f
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        tiltY = (tiltY + amount.x * 0.25f).coerceIn(-28f, 28f)
                        tiltX = (tiltX - amount.y * 0.25f).coerceIn(-24f, 24f)
                    }
                )
            }
            .clickable {
                tapped = true
                onTap()
            },
        contentAlignment = Alignment.Center
    ) {
        // Spinning Iridescent Plasma Rings & Orbiting Sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaCyan.copy(alpha = 0.45f), PlasmaPink.copy(alpha = 0.18f), Color.Transparent),
                    center = center,
                    radius = r * 1.15f
                ),
                radius = r * 1.15f,
                center = center
            )
            rotate(degrees = ringSpin, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(PlasmaPink, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet, PlasmaPink)
                    ),
                    radius = r,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
            val orbitDots = listOf(PlasmaGold, PlasmaCyan, PlasmaPink, PlasmaMint)
            orbitDots.forEachIndexed { idx, col ->
                val a = (ringSpin + idx * 90f) * PI / 180.0
                val ox = center.x + cos(a).toFloat() * r * 1.06f
                val oy = center.y + sin(a).toFloat() * r * 1.06f
                drawCircle(color = col, radius = 5.5f, center = Offset(ox, oy))
            }
        }

        // 3D Character Portrait with Perspective Rotation & Glossy Bubble Rim
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp * 0.80f)
                .graphicsLayer {
                    translationY = floatY
                    rotationX = smoothTiltX
                    rotationY = smoothTiltY + idleYaw
                    scaleX = tapScale
                    scaleY = tapScale
                    cameraDistance = 12f * density
                }
                .clip(CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.92f), CircleShape)
        )
    }
}

/**
 * Smooth staggered bounce-in entrance animation for cards and modules.
 */
@Composable
fun StaggeredPlasmaAppear(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) +
            scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            ) +
            slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
    ) {
        content()
    }
}
