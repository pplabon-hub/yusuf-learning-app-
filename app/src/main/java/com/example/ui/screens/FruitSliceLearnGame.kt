package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CurriculumCatalog
import com.example.data.FruitLessonItem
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
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class FlyingFruit(
    val id: Int,
    val item: FruitLessonItem,
    val x: Float,      // 0f..1f
    val y: Float,      // 0f..1.15f
    val vx: Float,
    val vy: Float,
    val rotation: Float,
    val rotSpeed: Float
)

private data class SlicedFruitHalf(
    val id: Int,
    val item: FruitLessonItem,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val rotation: Float,
    val rotSpeed: Float,
    val isLeftHalf: Boolean,
    val life: Float
)

private data class JuiceDroplet(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
    val life: Float
)

private data class BladeTrailPoint(
    val offset: Offset,
    val life: Float
)

private data class FloatingFruitLabel(
    val id: Int,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FruitSliceLearnGameScreen(
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    onBack: () -> Unit,
    onWin: (score: Int, learnedCount: Int) -> Unit
) {
    val ext = LocalEditorialColors.current
    val allFruits = CurriculumCatalog.fruitLessons

    // 0 = Mission Mode (TPR: "Slice the Mango!"), 1 = Free Slice Mode
    var playMode by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var wonRound by remember { mutableStateOf(false) }
    var targetFruit by remember { mutableStateOf(allFruits[1]) } // Start with Mango!
    var lastSlicedFruit by remember { mutableStateOf<FruitLessonItem?>(null) }
    var learnedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var flyingFruits by remember { mutableStateOf<List<FlyingFruit>>(emptyList()) }
    var slicedHalves by remember { mutableStateOf<List<SlicedFruitHalf>>(emptyList()) }
    var droplets by remember { mutableStateOf<List<JuiceDroplet>>(emptyList()) }
    var bladeTrail by remember { mutableStateOf<List<BladeTrailPoint>>(emptyList()) }
    var popLabels by remember { mutableStateOf<List<FloatingFruitLabel>>(emptyList()) }
    var nextId by remember { mutableIntStateOf(1) }

    LaunchedEffect(playMode, targetFruit.id, wonRound) {
        if (!wonRound) {
            if (playMode == 0) {
                voiceEngine.speak("ইউসুফ, ${targetFruit.nameBangla} কাটো! Slice the ${targetFruit.nameEnglish}!", "bn-BD")
            } else {
                voiceEngine.speak("যেকোনো ফল কাটো আর নাম শেখো $childNameBn!", "bn-BD")
            }
        }
    }

    // 60fps Fruit Launch & Physics Engine
    LaunchedEffect(wonRound, playMode) {
        var spawnTicker = 0
        while (!wonRound) {
            delay(18L)
            spawnTicker++

            // Launch a new wave of fruits gently every ~0.9s (keep 3..5 fruits on screen)
            if ((spawnTicker % 46 == 0 || flyingFruits.size < 2) && flyingFruits.size < 5) {
                val chosenItem = if (playMode == 0 && flyingFruits.none { it.item.id == targetFruit.id }) {
                    targetFruit
                } else {
                    allFruits.random()
                }
                val startX = 0.18f + Random.nextFloat() * 0.64f
                val driftVx = ((0.5f - startX) * 0.012f) + (Random.nextFloat() - 0.5f) * 0.006f
                val launchVy = -(0.025f + Random.nextFloat() * 0.008f)
                flyingFruits = flyingFruits + FlyingFruit(
                    id = nextId++,
                    item = chosenItem,
                    x = startX,
                    y = 1.06f,
                    vx = driftVx,
                    vy = launchVy,
                    rotation = Random.nextFloat() * 360f,
                    rotSpeed = (Random.nextFloat() - 0.5f) * 6.5f
                )
            }

            // Update flying fruits with kid-friendly floaty gravity
            flyingFruits = flyingFruits.mapNotNull { f ->
                val nx = (f.x + f.vx).coerceIn(0.08f, 0.92f)
                val ny = f.y + f.vy
                val nvy = f.vy + 0.00046f
                if (ny > 1.18f && nvy > 0f) null
                else f.copy(x = nx, y = ny, vy = nvy, rotation = f.rotation + f.rotSpeed)
            }

            // Update sliced halves spinning apart
            slicedHalves = slicedHalves.mapNotNull { h ->
                val nl = h.life - 0.025f
                if (nl <= 0f) null
                else h.copy(
                    x = h.x + h.vx,
                    y = h.y + h.vy,
                    vy = h.vy + 0.00095f,
                    rotation = h.rotation + h.rotSpeed,
                    life = nl
                )
            }

            // Update colorful juice splashes
            droplets = droplets.mapNotNull { d ->
                val nl = d.life - 0.035f
                if (nl <= 0f) null
                else d.copy(x = d.x + d.vx, y = d.y + d.vy, vy = d.vy + 0.0008f, life = nl)
            }

            // Fade katana blade trail
            if (bladeTrail.isNotEmpty()) {
                bladeTrail = bladeTrail.mapNotNull { pt ->
                    val nl = pt.life - 0.09f
                    if (nl <= 0f) null else pt.copy(life = nl)
                }
            }

            // Rise & fade floating vocabulary popups
            if (popLabels.isNotEmpty()) {
                popLabels = popLabels.mapNotNull { lbl ->
                    val nl = lbl.life - 0.022f
                    if (nl <= 0f) null else lbl.copy(y = lbl.y - 0.003f, life = nl)
                }
            }
        }
    }

    val sliceFruitAt: (Offset, Float, Float) -> Unit = { posPx, stageW, stageH ->
        if (!wonRound && stageW > 0f && stageH > 0f) {
            val normX = posPx.x / stageW
            val normY = posPx.y / stageH
            val hitRadius = 0.135f // Generous child-friendly hitbox
            val hit = flyingFruits.firstOrNull { f ->
                hypot(f.x - normX, f.y - normY) <= hitRadius
            }
            if (hit != null) {
                flyingFruits = flyingFruits.filterNot { it.id == hit.id }
                lastSlicedFruit = hit.item
                learnedIds = learnedIds + hit.item.id

                // Spawn 2 flying sliced fruit halves!
                slicedHalves = (slicedHalves + listOf(
                    SlicedFruitHalf(
                        id = nextId++, item = hit.item, x = hit.x - 0.02f, y = hit.y,
                        vx = -0.011f, vy = -0.008f, rotation = hit.rotation, rotSpeed = -9f,
                        isLeftHalf = true, life = 1f
                    ),
                    SlicedFruitHalf(
                        id = nextId++, item = hit.item, x = hit.x + 0.02f, y = hit.y,
                        vx = 0.011f, vy = -0.008f, rotation = hit.rotation, rotSpeed = 9f,
                        isLeftHalf = false, life = 1f
                    )
                )).takeLast(14)

                // Spawn juicy rainbow splash droplets
                val burst = List(14) { i ->
                    val ang = (i / 14.0) * 2.0 * PI
                    val spd = 0.008f + Random.nextFloat() * 0.014f
                    JuiceDroplet(
                        x = hit.x,
                        y = hit.y,
                        vx = (cos(ang) * spd).toFloat(),
                        vy = (sin(ang) * spd).toFloat(),
                        color = if (i % 3 == 0) hit.item.fleshColor else hit.item.juiceColor,
                        radius = 5f + Random.nextFloat() * 7f,
                        life = 1f
                    )
                }
                droplets = (droplets + burst).takeLast(60)

                val isMissionMatch = playMode == 0 && hit.item.id == targetFruit.id
                val pts = if (isMissionMatch) 20 else if (playMode == 1) 12 else 6
                combo = if (isMissionMatch || playMode == 1) combo + 1 else 1
                score = (score + pts).coerceAtMost(100)

                popLabels = (popLabels + FloatingFruitLabel(
                    id = nextId++,
                    text = if (isMissionMatch) "🌟 +$pts ${hit.item.nameEnglish} • ${hit.item.nameBangla}!" else "${hit.item.emoji} ${hit.item.nameEnglish} • ${hit.item.nameBangla}",
                    x = hit.x.coerceIn(0.18f, 0.82f),
                    y = hit.y.coerceIn(0.15f, 0.85f),
                    color = if (isMissionMatch) PlasmaGold else hit.item.juiceColor,
                    life = 1f
                )).takeLast(4)

                voiceEngine.vibrateGentle(strong = isMissionMatch)
                voiceEngine.playFruitSliceSound()
                voiceEngine.speak("${hit.item.nameEnglish}! ${hit.item.nameBangla}!", "bn-BD")

                if (score >= 100) {
                    wonRound = true
                    voiceEngine.playSuccessFanfare()
                    voiceEngine.speak("সাবাশ $childNameBn! দারুণ ফল কেটে শিখেছো!", "bn-BD")
                    onWin(score, learnedIds.size)
                } else if (isMissionMatch) {
                    val others = allFruits.filter { it.id != targetFruit.id }
                    targetFruit = others.random()
                }
            }
        }
    }

    val latestSliceHandler by rememberUpdatedState(sliceFruitAt)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 102.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // HUD Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        voiceEngine.stopSpeaking()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ext.surfaceCard)
                        .testTag("fruit_slice_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play Hub")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "🍉 Fruit Slice & Learn",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Swipe or tap fruits to hear names!",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }
            Surface(shape = RoundedCornerShape(999.dp), color = PlasmaGold) {
                Text(
                    text = "⭐ $score/100",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF141413),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Spring-Animated Mode Switcher (95% press-down, spring-back)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlasmorphicSpringSegmentTab(
                label = "🎯 Mission Slice",
                selected = playMode == 0,
                activeColor = PlasmaPink,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.0)
                    playMode = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fruit_mode_mission")
            )
            PlasmorphicSpringSegmentTab(
                label = "🍉 Free Slice",
                selected = playMode == 1,
                activeColor = PlasmaMint,
                onClick = {
                    voiceEngine.vibrateGentle()
                    voiceEngine.playTabPop(1.18)
                    playMode = 1
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fruit_mode_free")
            )
        }

        // Mission Prompt Banner
        if (playMode == 0 && !wonRound) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF211246),
                border = BorderStroke(1.5.dp, targetFruit.rindColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(targetFruit.emoji, fontSize = 30.sp)
                        Column {
                            Text(
                                text = "Slice the ${targetFruit.nameEnglish}! (${targetFruit.nameBangla})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = PlasmaGold
                            )
                            Text(
                                text = "العربية: ${targetFruit.nameArabic} • +20 pts bonus!",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            voiceEngine.speak("Slice the ${targetFruit.nameEnglish}! ${targetFruit.nameBangla} কাটো!", "bn-BD")
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(targetFruit.rindColor)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Repeat fruit target", tint = Color.White)
                    }
                }
            }
        }

        // 60fps Fruit Ninja Slicing Stage
        Surface(
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, PlasmaCyan.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("fruit_slice_stage")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A0F3B), Color(0xFF2D165E), Color(0xFF14213D))
                        )
                    )
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(widthPx, heightPx) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    bladeTrail = (bladeTrail + BladeTrailPoint(start, 1f)).takeLast(18)
                                    latestSliceHandler(start, widthPx, heightPx)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pt = change.position
                                    bladeTrail = (bladeTrail + BladeTrailPoint(pt, 1f)).takeLast(18)
                                    latestSliceHandler(pt, widthPx, heightPx)
                                }
                            )
                        }
                        .pointerInput(widthPx, heightPx) {
                            // Kid-friendly tap fallback so tapping a fruit slices it cleanly too!
                            detectTapGestures { tapOffset ->
                                bladeTrail = (bladeTrail + listOf(
                                    BladeTrailPoint(tapOffset + Offset(-36f, -24f), 1f),
                                    BladeTrailPoint(tapOffset + Offset(36f, 24f), 1f)
                                )).takeLast(18)
                                latestSliceHandler(tapOffset, widthPx, heightPx)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Soft glowing stage ambient spotlight
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(PlasmaViolet.copy(alpha = 0.25f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.45f),
                                radius = w * 0.65f
                            ),
                            radius = w * 0.65f,
                            center = Offset(w * 0.5f, h * 0.45f)
                        )

                        // Draw sliced spinning fruit halves (semicircles showing juicy flesh!)
                        slicedHalves.forEach { half ->
                            val cx = half.x * w
                            val cy = half.y * h
                            val r = 42f
                            rotate(half.rotation, pivot = Offset(cx, cy)) {
                                val startAngle = if (half.isLeftHalf) 90f else -90f
                                drawArc(
                                    color = half.item.rindColor.copy(alpha = half.life),
                                    startAngle = startAngle,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset(cx - r, cy - r),
                                    size = Size(r * 2f, r * 2f)
                                )
                                val innerR = r * 0.78f
                                drawArc(
                                    color = half.item.fleshColor.copy(alpha = half.life),
                                    startAngle = startAngle,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset(cx - innerR, cy - innerR),
                                    size = Size(innerR * 2f, innerR * 2f)
                                )
                            }
                        }

                        // Draw juice splash droplets
                        droplets.forEach { d ->
                            drawCircle(
                                color = d.color.copy(alpha = d.life.coerceIn(0f, 1f)),
                                radius = d.radius * d.life,
                                center = Offset(d.x * w, d.y * h)
                            )
                        }

                        // Draw glowing neon plasma swipe blade trail
                        if (bladeTrail.size >= 2) {
                            for (i in 1 until bladeTrail.size) {
                                val a = bladeTrail[i - 1]
                                val b = bladeTrail[i]
                                val alpha = ((a.life + b.life) * 0.5f).coerceIn(0f, 1f)
                                val width = (6f + (i.toFloat() / bladeTrail.size) * 14f) * alpha
                                drawLine(
                                    color = PlasmaCyan.copy(alpha = alpha * 0.5f),
                                    start = a.offset,
                                    end = b.offset,
                                    strokeWidth = width * 2.0f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = alpha),
                                    start = a.offset,
                                    end = b.offset,
                                    strokeWidth = width * 0.75f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Draw flying whole fruits as crisp glossy 3D orbs with emoji
                    val orbDp = 74.dp
                    val halfOrbPx = with(LocalDensity.current) { (orbDp / 2).toPx() }
                    flyingFruits.forEach { f ->
                        val isTarget = playMode == 0 && f.item.id == targetFruit.id
                        val cx = (f.x * widthPx - halfOrbPx).roundToInt()
                        val cy = (f.y * heightPx - halfOrbPx).roundToInt()
                        Surface(
                            shape = CircleShape,
                            color = f.item.rindColor.copy(alpha = 0.30f),
                            border = BorderStroke(
                                width = if (isTarget) 3.dp else 2.dp,
                                color = if (isTarget) PlasmaGold else f.item.rindColor
                            ),
                            modifier = Modifier
                                .offset { IntOffset(cx, cy) }
                                .size(orbDp)
                                .graphicsLayer { rotationZ = f.rotation }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = f.item.emoji, fontSize = 40.sp)
                            }
                        }
                    }

                    // Floating slice vocabulary popups
                    popLabels.forEach { lbl ->
                        val lx = (lbl.x * widthPx - 90f).roundToInt().coerceAtLeast(8)
                        val ly = (lbl.y * heightPx - 24f).roundToInt().coerceAtLeast(8)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xDD1A1038),
                            border = BorderStroke(1.2.dp, lbl.color),
                            modifier = Modifier
                                .offset { IntOffset(lx, ly) }
                                .graphicsLayer { alpha = lbl.life.coerceIn(0f, 1f) }
                        ) {
                            Text(
                                text = lbl.text,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Round Victory Celebration Overlay
                    if (wonRound) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xE6140A30)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(22.dp)
                            ) {
                                Text("🍉🏆🥭", fontSize = 54.sp)
                                Text(
                                    text = "Fruit Ninja Genius!",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PlasmaGold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "$childNameBn sliced & learned ${learnedIds.size} fruits! (+20 Stars)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    allFruits.filter { it.id in learnedIds }.forEach { learned ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = learned.rindColor.copy(alpha = 0.35f),
                                            border = BorderStroke(1.dp, learned.rindColor)
                                        ) {
                                            Text(
                                                text = "${learned.emoji} ${learned.nameEnglish} (${learned.nameBangla})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                PlasmorphicBouncyButton(
                                    onClick = {
                                        score = 0
                                        combo = 0
                                        wonRound = false
                                        flyingFruits = emptyList()
                                        slicedHalves = emptyList()
                                        droplets = emptyList()
                                        popLabels = emptyList()
                                        targetFruit = allFruits.random()
                                    },
                                    gradientColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                                    modifier = Modifier.testTag("fruit_play_again_button")
                                ) {
                                    Text(
                                        text = "Slice More Fruits! 🍉",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Live Vocabulary Card for the Last Sliced Fruit
        AnimatedVisibility(
            visible = lastSlicedFruit != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f)
        ) {
            val sliced = lastSlicedFruit
            if (sliced != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ext.surfaceCard,
                    border = BorderStroke(1.5.dp, sliced.rindColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("last_sliced_fruit_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(sliced.emoji, fontSize = 36.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${sliced.nameEnglish} • ${sliced.nameBangla} • ${sliced.nameArabic}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = sliced.funFact,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        IconButton(
                            onClick = {
                                voiceEngine.speak("${sliced.nameEnglish}! বাংলায় ${sliced.nameBangla}!", "bn-BD")
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(sliced.rindColor)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear fruit name", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
