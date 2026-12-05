package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.SpiderHeroSkin
import com.example.ui.theme.LocalEditorialColors
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingOrb(
    val id: Int,
    val xFrac: Float,
    val yFrac: Float,
    val speed: Float,
    val label: String,
    val color: Color,
    val isTarget: Boolean
)

private data class BlastParticle(
    val xFrac: Float,
    val yFrac: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float
)

@Composable
fun WebBlasterPopArcadeScreen(
    childNameBn: String,
    skin: SpiderHeroSkin,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit,
    onWin: (Int) -> Unit
) {
    val ext = LocalEditorialColors.current
    val targets = remember {
        listOf(
            "A" to "Blast Letter A!",
            "অ" to "অ ফোটাও ইউসুফ!",
            "أ" to "Blast Alif أ!",
            "5" to "Blast Number 5!",
            "B" to "Blast Letter B!",
            "ক" to "ক ফোটাও ইউসুফ!",
            "⭐" to "Blast the Golden Star!"
        )
    }
    val distractors = remember { listOf("X", "ম", "ق", "9", "Z", "গ", "☁️", "7") }
    val orbPalette = remember {
        listOf(
            Color(0xFFFF4D6D),
            Color(0xFF00BBF9),
            Color(0xFF06D6A0),
            Color(0xFF9B5DE5),
            Color(0xFFF77F00),
            Color(0xFFFFD166)
        )
    }

    var targetIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var wonRound by remember { mutableStateOf(false) }
    var nextOrbId by remember { mutableIntStateOf(10) }

    var beamTargetFrac by remember { mutableStateOf<Offset?>(null) }
    var beamLife by remember { mutableFloatStateOf(0f) }
    var particles by remember { mutableStateOf<List<BlastParticle>>(emptyList()) }

    val currentTarget = targets[targetIdx]

    fun spawnOrbsFor(targetSymbol: String): List<FloatingOrb> {
        val list = mutableListOf<FloatingOrb>()
        repeat(2) { i ->
            list.add(
                FloatingOrb(
                    id = nextOrbId++,
                    xFrac = (0.18f + i * 0.52f + Random.nextFloat() * 0.14f).coerceIn(0.14f, 0.86f),
                    yFrac = 0.72f + i * 0.24f,
                    speed = 0.0055f + Random.nextFloat() * 0.003f,
                    label = targetSymbol,
                    color = Color(0xFFFF4D6D),
                    isTarget = true
                )
            )
        }
        repeat(3) { i ->
            list.add(
                FloatingOrb(
                    id = nextOrbId++,
                    xFrac = (0.15f + i * 0.30f + Random.nextFloat() * 0.08f).coerceIn(0.14f, 0.86f),
                    yFrac = 0.50f + i * 0.20f,
                    speed = 0.0045f + Random.nextFloat() * 0.003f,
                    label = distractors.random(),
                    color = orbPalette[(i + 1) % orbPalette.size],
                    isTarget = false
                )
            )
        }
        return list
    }

    var orbs by remember { mutableStateOf(spawnOrbsFor(currentTarget.first)) }

    LaunchedEffect(targetIdx) {
        voiceEngine.speak(currentTarget.second, "bn-BD")
    }

    // 30+ fps smooth arcade physics loop (stays continuous across target switches)
    LaunchedEffect(wonRound) {
        while (!wonRound) {
            delay(32L)
            if (beamLife > 0f) {
                beamLife = (beamLife - 0.14f).coerceAtLeast(0f)
                if (beamLife == 0f) beamTargetFrac = null
            }

            if (particles.isNotEmpty()) {
                particles = particles.mapNotNull { p ->
                    val nextLife = p.life - 0.06f
                    if (nextLife <= 0f) null
                    else p.copy(xFrac = p.xFrac + p.vx, yFrac = p.yFrac + p.vy, life = nextLife)
                }
            }

            val sym = targets[targetIdx].first
            orbs = orbs.map { orb ->
                val ny = orb.yFrac - orb.speed
                if (ny < -0.08f) {
                    orb.copy(
                        id = nextOrbId++,
                        xFrac = (0.14f + Random.nextFloat() * 0.72f),
                        yFrac = 1.06f,
                        label = if (orb.isTarget) sym else distractors.random(),
                        color = if (orb.isTarget) orbPalette.first() else orbPalette.random()
                    )
                } else {
                    orb.copy(yFrac = ny)
                }
            }
        }
    }

    fun emitExplosion(xFrac: Float, yFrac: Float, color: Color) {
        val burst = List(14) { i ->
            val angle = (i / 14.0) * Math.PI * 2.0
            val spd = 0.009f + Random.nextFloat() * 0.014f
            BlastParticle(
                xFrac = xFrac,
                yFrac = yFrac,
                vx = cos(angle).toFloat() * spd,
                vy = sin(angle).toFloat() * spd,
                color = if (i % 2 == 0) color else Color(0xFFFFD166),
                life = 1f
            )
        }
        particles = (particles + burst).takeLast(48)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 102.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.surfaceCard)
                        .testTag("web_blaster_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Arcade")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Web-Blaster Pop", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = currentTarget.second,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFF4D6D)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (combo > 1) {
                    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFF9B5DE5)) {
                        Text(
                            text = "x$combo",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFFFD166)) {
                    Text(
                        text = "⭐ $score / 100",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF181715),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Cosmic Blaster Arena
        Surface(
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, Color(0xFF00F5D4).copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("web_blaster_arena")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E))
                        )
                    )
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val orbSizeDp = 68.dp
                val orbHalfPx = with(LocalDensity.current) { (orbSizeDp / 2).toPx() }

                val currentOrbs by rememberUpdatedState(orbs)
                val currentWonRound by rememberUpdatedState(wonRound)
                val currentTargetIdx by rememberUpdatedState(targetIdx)

                // Tap anywhere to blast nearest orb without restarting gesture detector on frame ticks!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(widthPx, heightPx) {
                            detectTapGestures { tapOffset ->
                                if (currentWonRound || widthPx <= 0f || heightPx <= 0f) return@detectTapGestures
                                val tapXFrac = (tapOffset.x / widthPx).coerceIn(0f, 1f)
                                val tapYFrac = (tapOffset.y / heightPx).coerceIn(0f, 1f)

                                beamTargetFrac = Offset(tapXFrac, tapYFrac)
                                beamLife = 1f

                                val activeOrbs = currentOrbs
                                val hit = activeOrbs.minByOrNull { orb ->
                                    hypot(orb.xFrac - tapXFrac, orb.yFrac - tapYFrac)
                                }
                                if (hit != null && hypot(hit.xFrac - tapXFrac, hit.yFrac - tapYFrac) <= 0.18f) {
                                    emitExplosion(hit.xFrac, hit.yFrac, hit.color)
                                    if (hit.isTarget) {
                                        val gained = 10 * combo.coerceAtMost(3)
                                        score = (score + gained).coerceAtMost(100)
                                        combo++
                                        voiceEngine.vibrateGentle(strong = true)
                                        voiceEngine.playTapChime(659.25 + combo * 80.0)
                                        if (score >= 100) {
                                            wonRound = true
                                            voiceEngine.playSuccessFanfare()
                                            voiceEngine.speak("সাবাশ $childNameBn! ওয়েব ব্লাস্টার চ্যাম্পিয়ন হয়ে গেছো!", "bn-BD")
                                            onWin(score)
                                        } else {
                                            val nextIdx = (currentTargetIdx + 1) % targets.size
                                            targetIdx = nextIdx
                                            orbs = spawnOrbsFor(targets[nextIdx].first)
                                        }
                                    } else {
                                        combo = 1
                                        voiceEngine.vibrateGentle()
                                        voiceEngine.playGentleTryAgain()
                                        orbs = activeOrbs.map {
                                            if (it.id == hit.id) it.copy(yFrac = 1.08f, xFrac = (0.16f + Random.nextFloat() * 0.68f))
                                            else it
                                        }
                                    }
                                } else {
                                    voiceEngine.playTapChime(420.0)
                                }
                            }
                        }
                ) {
                    // Starfield, Laser Web Beam, Particles & Bottom Turret
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Decorative twinkling stars
                        for (s in 0 until 24) {
                            val sx = ((s * 97) % 100) / 100f * size.width
                            val sy = ((s * 53) % 100) / 100f * size.height
                            drawCircle(
                                color = Color.White.copy(alpha = 0.25f + (s % 4) * 0.14f),
                                radius = 2.5f + (s % 3),
                                center = Offset(sx, sy)
                            )
                        }

                        // Glowing Web-Laser Beam from Turret
                        val turretPos = Offset(size.width / 2f, size.height - 28f)
                        val bt = beamTargetFrac
                        if (bt != null && beamLife > 0f) {
                            val endPos = Offset(bt.x * size.width, bt.y * size.height)
                            drawLine(
                                color = Color(0xFF00F5D4).copy(alpha = beamLife),
                                start = turretPos,
                                end = endPos,
                                strokeWidth = 10f * beamLife,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White.copy(alpha = beamLife),
                                start = turretPos,
                                end = endPos,
                                strokeWidth = 4f * beamLife,
                                cap = StrokeCap.Round
                            )
                        }

                        // Rainbow Confetti Burst Particles
                        particles.forEach { p ->
                            drawCircle(
                                color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                                radius = 9f * p.life,
                                center = Offset(p.xFrac * size.width, p.yFrac * size.height)
                            )
                        }

                        // Bottom Spidey Web-Blaster Turret
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(skin.suitPrimary.copy(alpha = 0.65f), Color.Transparent),
                                center = turretPos,
                                radius = 58f
                            ),
                            radius = 58f,
                            center = turretPos
                        )
                        drawCircle(color = skin.suitPrimary, radius = 26f, center = turretPos)
                        drawCircle(color = skin.eyeGlow, radius = 10f, center = turretPos)
                    }

                    // Floating Neon Orbs
                    orbs.forEach { orb ->
                        val ox = (orb.xFrac * widthPx - orbHalfPx).roundToInt()
                        val oy = (orb.yFrac * heightPx - orbHalfPx).roundToInt()
                        Surface(
                            shape = CircleShape,
                            color = orb.color,
                            border = BorderStroke(
                                width = if (orb.isTarget) 3.dp else 1.5.dp,
                                color = if (orb.isTarget) Color(0xFFFFD166) else Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .offset { IntOffset(ox, oy) }
                                .size(orbSizeDp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = orb.label,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (wonRound) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xDC0F0C29)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text("💥🏆", fontSize = 56.sp)
                                Text(
                                    text = "Web-Blaster Super Star!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "+20 Stars unlocked for $childNameBn!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFD166)
                                )
                                Button(
                                    onClick = {
                                        score = 0
                                        combo = 1
                                        targetIdx = 0
                                        wonRound = false
                                        orbs = spawnOrbsFor(targets[0].first)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D6D))
                                ) {
                                    Text("Play Again!", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
