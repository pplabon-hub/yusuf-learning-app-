package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine

private data class RainbowStroke(
    val points: List<Offset>,
    val color: Color
)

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

    val totalDrawnPoints = strokes.sumOf { it.points.size } + activePoints.size

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("rainbow_tracing_canvas_card"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1A1726),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🌈 Rainbow Finger Trace",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFFD166)
                    )
                    Text(
                        text = "Trace \"$symbol\" ($subtitle) with your finger!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD6D2E0)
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

            // Giant Trace Canvas with faded letter guide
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
                    fontSize = 168.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.16f)
                )

                // User's glowing rainbow strokes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun drawGlowStroke(pts: List<Offset>, col: Color) {
                        if (pts.size < 2) return
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        // Outer neon aura
                        drawPath(
                            path = path,
                            color = col.copy(alpha = 0.35f),
                            style = Stroke(width = 36f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // Vibrant inner neon stroke
                        drawPath(
                            path = path,
                            color = col,
                            style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // White sparkle core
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

            // Bottom controls: Clear + Claim Stars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                Button(
                    onClick = {
                        voiceEngine.vibrateGentle(strong = true)
                        voiceEngine.playSuccessFanfare()
                        voiceEngine.speak("সাবাশ $childNameBn! দারুণ লিখেছো!", "bn-BD")
                        onCompletedTracing()
                    },
                    enabled = totalDrawnPoints >= 6,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF06D6A0),
                        contentColor = Color(0xFF141413),
                        disabledContainerColor = Color(0xFF3A364D),
                        disabledContentColor = Color(0xFF9C98B0)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("claim_trace_star_button")
                ) {
                    Icon(Icons.Default.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (totalDrawnPoints >= 6) "Done Tracing! (+5⭐)" else "Trace with finger!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
