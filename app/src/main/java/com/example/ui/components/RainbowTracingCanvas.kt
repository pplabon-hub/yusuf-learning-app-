package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RainbowStroke(
    val points: List<Offset>,
    val color: Color
)

/**
 * Returns normalized (0f..1f) stroke-order guide paths for English A–Z, Numbers 0–20,
 * Bangla letters (top মাত্রা left->right + primary body curve), and Arabic letters (right->left sweep).
 */
internal fun strokeGuidesForSymbol(symbol: String): List<List<Offset>> {
    val clean = symbol.trim()
    if (clean.isEmpty()) return emptyList()

    // Multi-digit numbers (10..20): place left digit and right digit side by side
    if (clean.length == 2 && clean.all { it.isDigit() }) {
        val left = singleCharGuides(clean[0]).map { stroke ->
            stroke.map { Offset(it.x * 0.48f + 0.04f, it.y) }
        }
        val right = singleCharGuides(clean[1]).map { stroke ->
            stroke.map { Offset(it.x * 0.48f + 0.48f, it.y) }
        }
        return left + right
    }

    val first = clean.first()
    return when {
        first in '\u0980'..'\u09FF' -> listOf(
            // Bangla Stroke 1: Top মাত্রা left -> right
            listOf(Offset(0.24f, 0.25f), Offset(0.76f, 0.25f)),
            // Bangla Stroke 2: Flowing body curve
            listOf(
                Offset(0.46f, 0.30f),
                Offset(0.32f, 0.48f),
                Offset(0.42f, 0.68f),
                Offset(0.64f, 0.72f),
                Offset(0.68f, 0.30f)
            )
        )
        first in '\u0600'..'\u06FF' -> listOf(
            // Arabic right-to-left calligraphy flow
            listOf(
                Offset(0.74f, 0.34f),
                Offset(0.66f, 0.58f),
                Offset(0.48f, 0.68f),
                Offset(0.26f, 0.54f)
            )
        )
        else -> singleCharGuides(first.uppercaseChar())
    }
}

private fun singleCharGuides(ch: Char): List<List<Offset>> = when (ch) {
    'A' -> listOf(
        listOf(Offset(0.50f, 0.20f), Offset(0.28f, 0.80f)),
        listOf(Offset(0.50f, 0.20f), Offset(0.72f, 0.80f)),
        listOf(Offset(0.36f, 0.58f), Offset(0.64f, 0.58f))
    )
    'B' -> listOf(
        listOf(Offset(0.32f, 0.20f), Offset(0.32f, 0.80f)),
        listOf(Offset(0.32f, 0.20f), Offset(0.62f, 0.26f), Offset(0.62f, 0.46f), Offset(0.32f, 0.50f)),
        listOf(Offset(0.32f, 0.50f), Offset(0.66f, 0.56f), Offset(0.66f, 0.75f), Offset(0.32f, 0.80f))
    )
    'C' -> listOf(
        listOf(Offset(0.70f, 0.28f), Offset(0.48f, 0.20f), Offset(0.30f, 0.50f), Offset(0.48f, 0.80f), Offset(0.70f, 0.72f))
    )
    'D' -> listOf(
        listOf(Offset(0.32f, 0.20f), Offset(0.32f, 0.80f)),
        listOf(Offset(0.32f, 0.20f), Offset(0.66f, 0.32f), Offset(0.68f, 0.66f), Offset(0.32f, 0.80f))
    )
    'E' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f)),
        listOf(Offset(0.34f, 0.20f), Offset(0.68f, 0.20f)),
        listOf(Offset(0.34f, 0.50f), Offset(0.62f, 0.50f)),
        listOf(Offset(0.34f, 0.80f), Offset(0.68f, 0.80f))
    )
    'F' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f)),
        listOf(Offset(0.34f, 0.20f), Offset(0.68f, 0.20f)),
        listOf(Offset(0.34f, 0.50f), Offset(0.60f, 0.50f))
    )
    'G' -> listOf(
        listOf(Offset(0.68f, 0.28f), Offset(0.46f, 0.20f), Offset(0.30f, 0.50f), Offset(0.48f, 0.80f), Offset(0.70f, 0.68f), Offset(0.70f, 0.52f), Offset(0.54f, 0.52f))
    )
    'H' -> listOf(
        listOf(Offset(0.32f, 0.20f), Offset(0.32f, 0.80f)),
        listOf(Offset(0.68f, 0.20f), Offset(0.68f, 0.80f)),
        listOf(Offset(0.32f, 0.50f), Offset(0.68f, 0.50f))
    )
    'I' -> listOf(
        listOf(Offset(0.50f, 0.20f), Offset(0.50f, 0.80f)),
        listOf(Offset(0.36f, 0.20f), Offset(0.64f, 0.20f)),
        listOf(Offset(0.36f, 0.80f), Offset(0.64f, 0.80f))
    )
    'J' -> listOf(
        listOf(Offset(0.62f, 0.20f), Offset(0.62f, 0.68f), Offset(0.48f, 0.80f), Offset(0.32f, 0.70f))
    )
    'K' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f)),
        listOf(Offset(0.68f, 0.20f), Offset(0.36f, 0.50f)),
        listOf(Offset(0.42f, 0.46f), Offset(0.70f, 0.80f))
    )
    'L' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f), Offset(0.68f, 0.80f))
    )
    'M' -> listOf(
        listOf(Offset(0.26f, 0.80f), Offset(0.26f, 0.20f)),
        listOf(Offset(0.26f, 0.20f), Offset(0.50f, 0.56f), Offset(0.74f, 0.20f)),
        listOf(Offset(0.74f, 0.20f), Offset(0.74f, 0.80f))
    )
    'N' -> listOf(
        listOf(Offset(0.30f, 0.80f), Offset(0.30f, 0.20f)),
        listOf(Offset(0.30f, 0.20f), Offset(0.70f, 0.80f)),
        listOf(Offset(0.70f, 0.80f), Offset(0.70f, 0.20f))
    )
    'O', '0' -> listOf(
        listOf(
            Offset(0.50f, 0.20f),
            Offset(0.30f, 0.36f),
            Offset(0.30f, 0.64f),
            Offset(0.50f, 0.80f),
            Offset(0.70f, 0.64f),
            Offset(0.70f, 0.36f),
            Offset(0.50f, 0.20f)
        )
    )
    'P' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f)),
        listOf(Offset(0.34f, 0.20f), Offset(0.66f, 0.28f), Offset(0.66f, 0.48f), Offset(0.34f, 0.54f))
    )
    'Q' -> listOf(
        listOf(Offset(0.50f, 0.20f), Offset(0.30f, 0.50f), Offset(0.50f, 0.80f), Offset(0.70f, 0.50f), Offset(0.50f, 0.20f)),
        listOf(Offset(0.54f, 0.62f), Offset(0.74f, 0.82f))
    )
    'R' -> listOf(
        listOf(Offset(0.34f, 0.20f), Offset(0.34f, 0.80f)),
        listOf(Offset(0.34f, 0.20f), Offset(0.64f, 0.28f), Offset(0.64f, 0.48f), Offset(0.34f, 0.52f)),
        listOf(Offset(0.46f, 0.52f), Offset(0.68f, 0.80f))
    )
    'S' -> listOf(
        listOf(Offset(0.66f, 0.26f), Offset(0.48f, 0.20f), Offset(0.34f, 0.34f), Offset(0.50f, 0.50f), Offset(0.68f, 0.64f), Offset(0.50f, 0.80f), Offset(0.32f, 0.74f))
    )
    'T' -> listOf(
        listOf(Offset(0.28f, 0.22f), Offset(0.72f, 0.22f)),
        listOf(Offset(0.50f, 0.22f), Offset(0.50f, 0.80f))
    )
    'U' -> listOf(
        listOf(Offset(0.32f, 0.20f), Offset(0.32f, 0.66f), Offset(0.50f, 0.80f), Offset(0.68f, 0.66f), Offset(0.68f, 0.20f))
    )
    'V' -> listOf(
        listOf(Offset(0.30f, 0.20f), Offset(0.50f, 0.80f), Offset(0.70f, 0.20f))
    )
    'W' -> listOf(
        listOf(Offset(0.24f, 0.20f), Offset(0.36f, 0.80f), Offset(0.50f, 0.44f), Offset(0.64f, 0.80f), Offset(0.76f, 0.20f))
    )
    'X' -> listOf(
        listOf(Offset(0.30f, 0.20f), Offset(0.70f, 0.80f)),
        listOf(Offset(0.70f, 0.20f), Offset(0.30f, 0.80f))
    )
    'Y' -> listOf(
        listOf(Offset(0.30f, 0.20f), Offset(0.50f, 0.50f)),
        listOf(Offset(0.70f, 0.20f), Offset(0.50f, 0.50f), Offset(0.50f, 0.80f))
    )
    'Z' -> listOf(
        listOf(Offset(0.30f, 0.22f), Offset(0.70f, 0.22f), Offset(0.30f, 0.78f), Offset(0.70f, 0.78f))
    )
    '1' -> listOf(
        listOf(Offset(0.42f, 0.30f), Offset(0.52f, 0.20f), Offset(0.52f, 0.80f))
    )
    '2' -> listOf(
        listOf(Offset(0.34f, 0.34f), Offset(0.50f, 0.20f), Offset(0.68f, 0.34f), Offset(0.32f, 0.78f), Offset(0.70f, 0.78f))
    )
    '3' -> listOf(
        listOf(Offset(0.34f, 0.26f), Offset(0.54f, 0.20f), Offset(0.66f, 0.36f), Offset(0.46f, 0.50f), Offset(0.68f, 0.64f), Offset(0.52f, 0.80f), Offset(0.34f, 0.74f))
    )
    '4' -> listOf(
        listOf(Offset(0.58f, 0.20f), Offset(0.30f, 0.58f), Offset(0.72f, 0.58f)),
        listOf(Offset(0.58f, 0.20f), Offset(0.58f, 0.80f))
    )
    '5' -> listOf(
        listOf(Offset(0.66f, 0.22f), Offset(0.36f, 0.22f), Offset(0.34f, 0.48f), Offset(0.64f, 0.52f), Offset(0.64f, 0.74f), Offset(0.36f, 0.78f))
    )
    '6' -> listOf(
        listOf(Offset(0.62f, 0.22f), Offset(0.36f, 0.46f), Offset(0.36f, 0.74f), Offset(0.64f, 0.74f), Offset(0.64f, 0.52f), Offset(0.38f, 0.52f))
    )
    '7' -> listOf(
        listOf(Offset(0.30f, 0.22f), Offset(0.70f, 0.22f), Offset(0.44f, 0.80f))
    )
    '8' -> listOf(
        listOf(Offset(0.50f, 0.50f), Offset(0.34f, 0.34f), Offset(0.50f, 0.20f), Offset(0.66f, 0.34f), Offset(0.50f, 0.50f), Offset(0.34f, 0.66f), Offset(0.50f, 0.80f), Offset(0.66f, 0.66f), Offset(0.50f, 0.50f))
    )
    '9' -> listOf(
        listOf(Offset(0.64f, 0.44f), Offset(0.36f, 0.44f), Offset(0.36f, 0.22f), Offset(0.64f, 0.22f), Offset(0.64f, 0.80f))
    )
    else -> listOf(
        listOf(Offset(0.34f, 0.24f), Offset(0.50f, 0.76f), Offset(0.68f, 0.24f))
    )
}

@Composable
fun RainbowLetterTracingCard(
    symbol: String,
    subtitle: String,
    accentColor: Color,
    speechText: String,
    speechLocaleTag: String,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onCompletedTracing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rainbowPalette = remember {
        listOf(
            Color(0xFFFF4D6D),
            Color(0xFFFF9F1C),
            Color(0xFFFFD166),
            Color(0xFF06D6A0),
            Color(0xFF00BBF9),
            Color(0xFF9B5DE5)
        )
    }

    var strokes by remember(symbol) { mutableStateOf<List<RainbowStroke>>(emptyList()) }
    var activePoints by remember(symbol) { mutableStateOf<List<Offset>>(emptyList()) }
    var colorIdx by remember(symbol) { mutableIntStateOf(0) }
    var showStrokeGuide by remember { mutableStateOf(true) }

    val guidePaths = remember(symbol) { strokeGuidesForSymbol(symbol) }
    val guideAnim = rememberInfiniteTransition(label = "stroke_guide_dot")
    val guideProgress by guideAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guide_progress"
    )

    val totalDrawnPoints = strokes.sumOf { it.points.size } + activePoints.size

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("rainbow_tracing_canvas_card"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1A1726),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Guide Toggle + Speak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🌈 Rainbow Guided Trace",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PlasmaGold
                    )
                    Text(
                        text = "Follow the glowing star dot for \"$symbol\" ($subtitle)!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD6D2E0)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            voiceEngine.vibrateGentle()
                            showStrokeGuide = !showStrokeGuide
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (showStrokeGuide) PlasmaViolet else Color(0xFF332D4A))
                            .testTag("toggle_trace_guide_button")
                    ) {
                        Icon(
                            imageVector = if (showStrokeGuide) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (showStrokeGuide) "Hide stroke arrows" else "Show stroke arrows",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.speak(speechText, speechLocaleTag)
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Hear pronunciation",
                            tint = Color.White
                        )
                    }
                }
            }

            // Giant Trace Canvas with faded letter guide + animated stroke-order arrows
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF2B2446), Color(0xFF141120))
                        )
                    )
                    .pointerInput(symbol) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                voiceEngine.vibrateGentle()
                                activePoints = listOf(startOffset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.size > 1) {
                                    strokes = strokes + RainbowStroke(
                                        points = activePoints,
                                        color = rainbowPalette[colorIdx % rainbowPalette.size]
                                    )
                                    colorIdx++
                                    voiceEngine.playTapChime(523.25 + (colorIdx % 6) * 65.0)
                                }
                                activePoints = emptyList()
                            },
                            onDragCancel = {
                                activePoints = emptyList()
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Faded giant guide glyph
                Text(
                    text = symbol,
                    fontSize = 158.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.16f)
                )

                // Stroke-order guide arrows + moving glowing star dot + User's rainbow strokes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showStrokeGuide && guidePaths.isNotEmpty()) {
                        val boxSide = minOf(size.width, size.height) * 0.84f
                        val ox = (size.width - boxSide) / 2f
                        val oy = (size.height - boxSide) / 2f
                        val scaledGuides = guidePaths.map { stroke ->
                            stroke.map { pt -> Offset(ox + pt.x * boxSide, oy + pt.y * boxSide) }
                        }

                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                        scaledGuides.forEachIndexed { idx, pts ->
                            if (pts.size >= 2) {
                                val gPath = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x, pts[i].y)
                                    }
                                }
                                val guideCol = if (idx == 0) PlasmaCyan else PlasmaGold.copy(alpha = 0.85f)
                                drawPath(
                                    path = gPath,
                                    color = guideCol.copy(alpha = 0.55f),
                                    style = Stroke(
                                        width = 5f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = dashEffect
                                    )
                                )
                                // Start dot indicator
                                drawCircle(
                                    color = guideCol,
                                    radius = if (idx == 0) 11f else 8f,
                                    center = pts.first()
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 4f,
                                    center = pts.first()
                                )
                                // Directional arrowhead at end of stroke
                                drawArrowHead(
                                    from = pts[pts.lastIndex - 1],
                                    to = pts.last(),
                                    color = guideCol
                                )
                            }
                        }

                        // Moving animated star dot gliding across all guide strokes sequentially
                        val totalStrokes = scaledGuides.size
                        val scaledT = guideProgress * totalStrokes
                        val activeStrokeIdx = scaledT.toInt().coerceIn(0, totalStrokes - 1)
                        val localT = (scaledT - activeStrokeIdx).coerceIn(0f, 1f)
                        val dotPos = samplePolyline(scaledGuides[activeStrokeIdx], localT)
                        if (dotPos != null) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(PlasmaGold, PlasmaPink.copy(alpha = 0.45f), Color.Transparent),
                                    center = dotPos,
                                    radius = 28f
                                ),
                                radius = 28f,
                                center = dotPos
                            )
                            drawCircle(color = Color.White, radius = 9f, center = dotPos)
                        }
                    }

                    fun drawGlowStroke(pts: List<Offset>, col: Color) {
                        if (pts.size < 2) return
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = col.copy(alpha = 0.35f),
                            style = Stroke(width = 36f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = path,
                            color = col,
                            style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = 0.65f),
                            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    strokes.forEach { s -> drawGlowStroke(s.points, s.color) }
                    if (activePoints.size >= 2) {
                        drawGlowStroke(activePoints, rainbowPalette[colorIdx % rainbowPalette.size])
                    }
                }
            }

            // Bottom controls: Clear + Bouncy Claim Stars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        strokes = emptyList()
                        activePoints = emptyList()
                        voiceEngine.vibrateGentle()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear tracing", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear", color = Color.White)
                }
                PlasmorphicBouncyButton(
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playSuccessFanfare()
                        voiceEngine.speak("সাবাশ $childNameBn! দারুণ লিখেছো!", "bn-BD")
                        onCompletedTracing()
                    },
                    enabled = totalDrawnPoints >= 6,
                    gradientColors = listOf(PlasmaMint, PlasmaCyan, PlasmaOrange),
                    minHeight = 50.dp,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("claim_trace_star_button")
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (totalDrawnPoints >= 6) "Done Tracing! (+5⭐)" else "Trace with finger!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawArrowHead(from: Offset, to: Offset, color: Color) {
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val arrowLen = 18f
    val spread = PI / 6.0
    val left = Offset(
        x = to.x - (arrowLen * cos(angle - spread)).toFloat(),
        y = to.y - (arrowLen * sin(angle - spread)).toFloat()
    )
    val right = Offset(
        x = to.x - (arrowLen * cos(angle + spread)).toFloat(),
        y = to.y - (arrowLen * sin(angle + spread)).toFloat()
    )
    val arrowPath = Path().apply {
        moveTo(left.x, left.y)
        lineTo(to.x, to.y)
        lineTo(right.x, right.y)
    }
    drawPath(
        path = arrowPath,
        color = color,
        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun samplePolyline(pts: List<Offset>, t: Float): Offset? {
    if (pts.isEmpty()) return null
    if (pts.size == 1) return pts.first()
    val segLengths = FloatArray(pts.size - 1)
    var total = 0f
    for (i in 0 until pts.lastIndex) {
        val len = hypot(pts[i + 1].x - pts[i].x, pts[i + 1].y - pts[i].y)
        segLengths[i] = len
        total += len
    }
    if (total <= 0.001f) return pts.first()
    var remaining = total * t.coerceIn(0f, 1f)
    for (i in segLengths.indices) {
        val len = segLengths[i]
        if (remaining <= len || i == segLengths.lastIndex) {
            val frac = if (len > 0f) (remaining / len).coerceIn(0f, 1f) else 0f
            return Offset(
                x = pts[i].x + (pts[i + 1].x - pts[i].x) * frac,
                y = pts[i].y + (pts[i + 1].y - pts[i].y) * frac
            )
        }
        remaining -= len
    }
    return pts.last()
}
