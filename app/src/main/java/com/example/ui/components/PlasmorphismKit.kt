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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
 * Full-screen living Plasmorphism backdrop engineered for butter-smooth 60-120fps performance:
 * all continuous orb/bubble animations are isolated inside a leaf draw-phase Canvas so child
 * screens NEVER recompose on animation frames.
 */
@Composable
fun PlasmorphicBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val baseBg = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF0E0826), Color(0xFF1A1042), Color(0xFF100A28)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFFF8FA), Color(0xFFF6F1FF), Color(0xFFEFFBFF)))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        PlasmorphicBackdropCanvas(isDark = isDark)
        content()
    }
}

@Composable
private fun PlasmorphicBackdropCanvas(isDark: Boolean) {
    val infinite = rememberInfiniteTransition(label = "plasma_backdrop")
    val phaseAState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "plasma_a"
    )
    val phaseBState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(16500, easing = LinearEasing)),
        label = "plasma_b"
    )
    val bubbleDriftState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10500, easing = LinearEasing)),
        label = "bubble_drift"
    )
    val bubbleColors = remember { listOf(PlasmaPink, PlasmaCyan, PlasmaGold, PlasmaMint, PlasmaViolet) }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val phaseA = phaseAState.value
        val phaseB = phaseBState.value
        val bubbleDrift = bubbleDriftState.value
        val w = size.width
        val h = size.height
        val orbAlpha = if (isDark) 0.32f else 0.26f

        val c1 = Offset(w * (0.22f + 0.18f * cos(phaseA)), h * (0.18f + 0.10f * sin(phaseB)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PlasmaPink.copy(alpha = orbAlpha), Color.Transparent),
                center = c1,
                radius = w * 0.64f
            ),
            radius = w * 0.64f,
            center = c1
        )

        val c2 = Offset(w * (0.82f + 0.16f * sin(phaseA)), h * (0.34f + 0.14f * cos(phaseB)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PlasmaCyan.copy(alpha = orbAlpha), Color.Transparent),
                center = c2,
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = c2
        )

        val c3 = Offset(w * (0.30f + 0.22f * sin(phaseB)), h * (0.68f + 0.12f * cos(phaseA)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PlasmaViolet.copy(alpha = orbAlpha), Color.Transparent),
                center = c3,
                radius = w * 0.66f
            ),
            radius = w * 0.66f,
            center = c3
        )

        val c4 = Offset(w * (0.76f + 0.16f * cos(phaseB)), h * (0.84f + 0.10f * sin(phaseA)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    PlasmaGold.copy(alpha = orbAlpha * 0.92f),
                    PlasmaMint.copy(alpha = orbAlpha * 0.42f),
                    Color.Transparent
                ),
                center = c4,
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = c4
        )

        val bubbleAlpha = if (isDark) 0.24f else 0.20f
        for (i in 0 until 10) {
            val seedX = ((i * 73 + 19) % 100) / 100f
            val seedY = ((i * 41 + 7) % 100) / 100f
            val y = (1f - ((seedY + bubbleDrift) % 1f)) * h
            val x = (seedX * w) + sin(phaseA + i) * 16f
            val r = 6f + (i % 4) * 4.2f
            drawCircle(
                color = bubbleColors[i % bubbleColors.size].copy(alpha = bubbleAlpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * GPU-accelerated squishy 3D Jelly-Plasma button (zero per-frame recompositions).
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

    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "jelly_btn_scale"
    )

    val shimmerState: State<Float>? = if (enabled) {
        val shimmerTransition = rememberInfiniteTransition(label = "btn_shimmer")
        shimmerTransition.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_x"
        )
    } else null

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val effectiveColors = remember(enabled, gradientColors) {
        if (enabled) gradientColors else listOf(Color(0xFF9E98AE), Color(0xFF7D778C))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .heightIn(min = minHeight)
            .clip(shape)
            .background(Brush.linearGradient(colors = effectiveColors))
            .drawBehind {
                val cr = cornerRadius.toPx()
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(0f, size.height - 6.dp.toPx()),
                    size = Size(size.width, 6.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    ),
                    topLeft = Offset(4.dp.toPx(), 2.dp.toPx()),
                    size = Size((size.width - 8.dp.toPx()).coerceAtLeast(0f), size.height * 0.44f),
                    cornerRadius = CornerRadius(cr, cr)
                )
                if (shimmerState != null) {
                    val sweepW = size.width * 0.35f
                    val startX = shimmerState.value * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent),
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
 * Luminous Plasmorphic Card optimized for draw-phase GPU animation (zero child recompositions).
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
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "plasma_card_scale"
    )

    val borderRotationState: State<Float>? = if (animateBorder) {
        val borderAnim = rememberInfiniteTransition(label = "plasma_border")
        borderAnim.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing)),
            label = "border_rot"
        )
    } else null

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val rainbowColors = remember {
        listOf(PlasmaPink, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet, PlasmaMagenta)
    }

    val baseModifier = modifier
        .graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
        }
        .clip(shape)
        .then(
            if (gradientColors != null) {
                Modifier.background(Brush.linearGradient(colors = gradientColors))
            } else {
                Modifier.background(ext.glassSurface)
            }
        )
        .drawBehind {
            val cr = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = if (ext.isDark) 0.18f else 0.50f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.35f
                ),
                cornerRadius = CornerRadius(cr, cr)
            )
            if (borderRotationState != null) {
                val angleRad = borderRotationState.value * PI / 180.0
                val halfDiag = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat() * 0.55f
                val dx = cos(angleRad).toFloat() * halfDiag
                val dy = sin(angleRad).toFloat() * halfDiag
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = rainbowColors,
                        start = Offset(center.x - dx, center.y - dy),
                        end = Offset(center.x + dx, center.y + dy)
                    ),
                    style = Stroke(width = 2.4.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr)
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
 * Interactive 3D Character Portal with GPU-only floating, yaw, and ring spin (zero per-frame recompositions).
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

    val smoothTiltXState = animateFloatAsState(
        targetValue = tiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "char_tilt_x"
    )
    val smoothTiltYState = animateFloatAsState(
        targetValue = tiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "char_tilt_y"
    )
    val tapScaleState = animateFloatAsState(
        targetValue = if (tapped) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "char_tap_scale"
    )

    LaunchedEffect(tapped) {
        if (tapped) {
            delay(250L)
            tapped = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "char_3d_idle")
    val floatYState = infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "char_float"
    )
    val idleYawState = infinite.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "char_yaw"
    )
    val ringSpinState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing)),
        label = "char_ring"
    )
    val ringSweep = remember {
        Brush.sweepGradient(
            colors = listOf(PlasmaPink, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet, PlasmaPink)
        )
    }
    val orbitDots = remember { listOf(PlasmaGold, PlasmaCyan, PlasmaPink, PlasmaMint) }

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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringSpin = ringSpinState.value
            val r = size.minDimension * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PlasmaCyan.copy(alpha = 0.42f), PlasmaPink.copy(alpha = 0.16f), Color.Transparent),
                    center = center,
                    radius = r * 1.15f
                ),
                radius = r * 1.15f,
                center = center
            )
            rotate(degrees = ringSpin, pivot = center) {
                drawCircle(
                    brush = ringSweep,
                    radius = r,
                    center = center,
                    style = Stroke(width = 3.8.dp.toPx())
                )
            }
            orbitDots.forEachIndexed { idx, col ->
                val a = (ringSpin + idx * 90f) * PI / 180.0
                val ox = center.x + cos(a).toFloat() * r * 1.06f
                val oy = center.y + sin(a).toFloat() * r * 1.06f
                drawCircle(color = col, radius = 5.2f, center = Offset(ox, oy))
            }
        }

        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp * 0.80f)
                .graphicsLayer {
                    translationY = floatYState.value
                    rotationX = smoothTiltXState.value
                    rotationY = smoothTiltYState.value + idleYawState.value
                    val ts = tapScaleState.value
                    scaleX = ts
                    scaleY = ts
                    cameraDistance = 12f * density
                }
                .clip(CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.92f), CircleShape)
        )
    }
}

/**
 * Smooth staggered entrance animation with lightweight GPU spring physics.
 */
@Composable
fun StaggeredPlasmaAppear(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(delayMillis == 0) }
    LaunchedEffect(Unit) {
        if (!visible) {
            delay(delayMillis.toLong())
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(210)) +
            scaleIn(
                initialScale = 0.93f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            ) +
            slideInVertically(
                initialOffsetY = { it / 7 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
    ) {
        content()
    }
}

/**
 * Tactile spring-animated bottom/rail navigation tab:
 * - On press: springs cleanly down to 95% (0.95f) on GPU layer
 * - On release: springs back to 100% (1.0f) with bouncy physics
 */
@Composable
fun PlasmorphicSpringNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalEditorialColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_tab_press_scale"
    )
    val selectedIconScaleState = animateFloatAsState(
        targetValue = if (selected) 1.14f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nav_tab_icon_pop"
    )

    val pillShape = remember { RoundedCornerShape(18.dp) }
    Box(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .heightIn(min = 56.dp)
            .clip(pillShape)
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(accentColor, accentColor.copy(alpha = 0.78f))
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.55f), pillShape)
                } else {
                    Modifier.background(Color.Transparent)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor),
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else ext.mutedText,
                modifier = Modifier
                    .size(23.dp)
                    .graphicsLayer {
                        val isc = selectedIconScaleState.value
                        scaleX = isc
                        scaleY = isc
                    }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) Color.White else ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Tactile spring-animated segmented tab pill (springs down to 95% on press, springs back on release).
 */
@Composable
fun PlasmorphicSpringSegmentTab(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalEditorialColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "segment_tab_press_scale"
    )
    val shape = remember { RoundedCornerShape(14.dp) }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .background(Brush.linearGradient(listOf(activeColor, activeColor.copy(alpha = 0.82f))))
                        .border(1.2.dp, Color.White.copy(alpha = 0.5f), shape)
                } else {
                    Modifier
                        .background(ext.surfaceCard)
                        .border(1.dp, ext.hairline, shape)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = activeColor),
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
