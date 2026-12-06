package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.VoiceAndMusicEngine
import com.example.data.CurriculumCatalog
import com.example.data.PlacedRoomSticker
import com.example.data.RewardStickerItem
import com.example.data.StickerCategory
import com.example.data.decodePlacedStickers
import com.example.data.encodePlacedStickers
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
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StickerRewardRoomScreen(
    childNameBn: String,
    totalStars: Long,
    initialEncodedStickers: String,
    initialThemeId: String,
    voiceEngine: VoiceAndMusicEngine,
    onSaveRoomLayout: (encodedStickers: String, themeId: String) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalEditorialColors.current
    var sceneTheme by remember(initialThemeId) { mutableStateOf(initialThemeId.ifBlank { "cozy_room" }) }
    var selectedCategory by remember { mutableStateOf(StickerCategory.ANIMALS) }
    var placedStickers by remember(initialEncodedStickers) {
        mutableStateOf(decodePlacedStickers(initialEncodedStickers))
    }
    var statusBanner by remember {
        mutableStateOf("✨ Tap any unlocked sticker below to decorate $childNameBn's Playroom!")
    }

    val unlockedStickers = remember(totalStars) {
        CurriculumCatalog.rewardStickers.filter { it.requiredStars <= totalStars }
    }
    val categoryStickers = remember(selectedCategory) {
        CurriculumCatalog.rewardStickers.filter { it.category == selectedCategory }
    }
    val stickerLookup = remember {
        CurriculumCatalog.rewardStickers.associateBy { it.id }
    }

    fun persistRoom(nextList: List<PlacedRoomSticker>, nextTheme: String = sceneTheme) {
        placedStickers = nextList
        sceneTheme = nextTheme
        onSaveRoomLayout(encodePlacedStickers(nextList), nextTheme)
    }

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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ext.surfaceCard)
                            .testTag("sticker_room_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play Hub")
                    }
                    Column {
                        Text(
                            text = "Sticker Playroom",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${unlockedStickers.size}/${CurriculumCatalog.rewardStickers.size} stickers unlocked!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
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
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFF141413),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$totalStars",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF141413)
                        )
                    }
                }
            }
        }

        // 3 Switchable Playroom Scene Themes (95% Spring Tabs)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("cozy_room", "🏠 Room", PlasmaPink),
                    Triple("magic_garden", "🌈 Garden", PlasmaMint),
                    Triple("cosmic_sky", "🌌 Space", PlasmaViolet)
                ).forEachIndexed { idx, (themeId, label, accent) ->
                    PlasmorphicSpringSegmentTab(
                        label = label,
                        selected = sceneTheme == themeId,
                        activeColor = accent,
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.playTabPop(0.96 + idx * 0.1)
                            persistRoom(placedStickers, themeId)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sticker_scene_$themeId")
                    )
                }
            }
        }

        // Interactive Custom Decorated Playroom Stage
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.78f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .testTag("sticker_playroom_canvas")
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

                    PlayroomSceneBackground(sceneTheme = sceneTheme)

                    if (placedStickers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xAA160C2E))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Tap a sticker below to place it here! ✨",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    placedStickers.forEachIndexed { idx, placed ->
                        val stickerDef = stickerLookup[placed.stickerId]
                        if (stickerDef != null) {
                            DraggableAnimatedRoomSticker(
                                placed = placed,
                                sticker = stickerDef,
                                phaseOffset = idx * 0.65f,
                                roomWidthPx = widthPx,
                                roomHeightPx = heightPx,
                                voiceEngine = voiceEngine,
                                onDragFinished = { newX, newY ->
                                    val updated = placedStickers.map {
                                        if (it.instanceId == placed.instanceId) {
                                            it.copy(xNorm = newX, yNorm = newY)
                                        } else it
                                    }
                                    persistRoom(updated)
                                },
                                onTapped = {
                                    statusBanner = "${stickerDef.emoji} ${stickerDef.nameEnglish} (${stickerDef.nameBangla})!"
                                }
                            )
                        }
                    }

                    // Compact Corner Room Actions (Undo & Clear)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (placedStickers.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playTabPop(0.88)
                                    persistRoom(placedStickers.dropLast(1))
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xBB1A103D))
                                    .testTag("sticker_undo_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Undo last sticker",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    voiceEngine.vibrateGentle()
                                    voiceEngine.playTabPop(0.80)
                                    persistRoom(emptyList())
                                    statusBanner = "Clean playroom ready for new stickers!"
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xBBD90429))
                                    .testTag("sticker_clear_button")
                            ) {
                                Icon(
                                    Icons.Default.DeleteSweep,
                                    contentDescription = "Clear all stickers",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Friendly Status Line
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.surfaceCard,
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Sticker Category Spring Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StickerCategory.entries.forEachIndexed { idx, cat ->
                    val accent = when (cat) {
                        StickerCategory.ANIMALS -> PlasmaOrange
                        StickerCategory.HEROES -> PlasmaCyan
                        StickerCategory.FRUITS -> PlasmaPink
                        StickerCategory.FLAGS -> PlasmaMint
                    }
                    PlasmorphicSpringSegmentTab(
                        label = cat.label,
                        selected = selectedCategory == cat,
                        activeColor = accent,
                        onClick = {
                            voiceEngine.vibrateGentle()
                            voiceEngine.playTabPop(0.95 + idx * 0.08)
                            selectedCategory = cat
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sticker_cat_${cat.name.lowercase()}")
                    )
                }
            }
        }

        // Scrollable Sticker Shelf
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categoryStickers, key = { it.id }) { sticker ->
                    val unlocked = totalStars >= sticker.requiredStars
                    StickerTrayTile(
                        sticker = sticker,
                        unlocked = unlocked,
                        onTap = {
                            if (unlocked) {
                                if (placedStickers.size >= 20) {
                                    statusBanner = "Playroom is full of 20 stickers! Drag them or tap Undo."
                                    voiceEngine.playGentleTryAgain()
                                } else {
                                    val count = placedStickers.size
                                    val spawnX = (0.24f + (count * 0.17f) % 0.54f).coerceIn(0.18f, 0.82f)
                                    val spawnY = (0.28f + ((count / 3) * 0.19f) % 0.46f).coerceIn(0.22f, 0.78f)
                                    val newItem = PlacedRoomSticker(
                                        instanceId = "s_${System.nanoTime()}",
                                        stickerId = sticker.id,
                                        xNorm = spawnX,
                                        yNorm = spawnY
                                    )
                                    persistRoom(placedStickers + newItem)
                                    voiceEngine.vibrateGentle(strong = true)
                                    voiceEngine.playStickerPopSound(0.95 + (count % 5) * 0.09)
                                    voiceEngine.speak(sticker.spokenPhrase, "en-US")
                                    statusBanner = "Added ${sticker.emoji} ${sticker.nameEnglish} (${sticker.nameBangla})! Drag to move!"
                                }
                            } else {
                                voiceEngine.vibrateGentle()
                                voiceEngine.playGentleTryAgain()
                                val needed = (sticker.requiredStars - totalStars).coerceAtLeast(1)
                                statusBanner = "🔒 Earn $needed more stars to unlock ${sticker.nameEnglish}!"
                                voiceEngine.speak("Earn $needed more stars to unlock ${sticker.nameEnglish}, Yusuf!", "en-US")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayroomSceneBackground(sceneTheme: String) {
    val twinkleAnim = rememberInfiniteTransition(label = "room_twinkle")
    val twinklePhaseState = twinkleAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing)),
        label = "twinkle_phase"
    )

    when (sceneTheme) {
        "cozy_room" -> {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_playroom_bg_1796557456937),
                    contentDescription = "Yusuf's Cozy 3D Sticker Playroom",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val phase = twinklePhaseState.value
                    for (i in 0 until 8) {
                        val alpha = 0.25f + 0.55f * ((sin(phase + i * 1.1f) + 1f) * 0.5f)
                        val x = size.width * (0.14f + i * 0.105f)
                        val y = size.height * (0.12f + (i % 3) * 0.06f)
                        drawCircle(PlasmaGold.copy(alpha = alpha), radius = 4.5f, center = Offset(x, y))
                    }
                }
            }
        }
        "magic_garden" -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val phase = twinklePhaseState.value
                // Sunny Pastel Sky
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF4CC9F0), Color(0xFF90E0EF), Color(0xFFFFF1C1))
                    )
                )
                // Soft Rainbow Arc
                val rainbowColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet)
                rainbowColors.forEachIndexed { idx, col ->
                    val r = w * (0.58f - idx * 0.032f)
                    drawCircle(
                        color = col.copy(alpha = 0.42f),
                        radius = r,
                        center = Offset(w * 0.5f, h * 0.78f)
                    )
                }
                // Lush Rolling Green Hills
                drawCircle(Color(0xFF52B788), radius = w * 0.62f, center = Offset(w * 0.25f, h * 1.25f))
                drawCircle(Color(0xFF2D6A4F), radius = w * 0.65f, center = Offset(w * 0.78f, h * 1.32f))
                // Glowing Sun
                drawCircle(PlasmaGold, radius = w * 0.09f, center = Offset(w * 0.85f, h * 0.18f))
                // Floating Fireflies
                for (i in 0 until 9) {
                    val x = w * ((0.1f + i * 0.1f) % 0.9f)
                    val y = h * (0.3f + (i % 4) * 0.13f) + sin(phase + i) * 8f
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = 4f, center = Offset(x, y))
                }
            }
        }
        else -> {
            // Cosmic Space Galaxy Scene
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val phase = twinklePhaseState.value
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF0D0628), Color(0xFF240B52), Color(0xFF3C096C))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(PlasmaCyan.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.28f),
                        radius = w * 0.42f
                    ),
                    radius = w * 0.42f,
                    center = Offset(w * 0.22f, h * 0.28f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(PlasmaPink.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.65f),
                        radius = w * 0.45f
                    ),
                    radius = w * 0.45f,
                    center = Offset(w * 0.78f, h * 0.65f)
                )
                // Glowing Planet & Ring
                drawCircle(Color(0xFFFF9F1C), radius = w * 0.085f, center = Offset(w * 0.80f, h * 0.24f))
                // Twinkling Stars
                for (i in 0 until 18) {
                    val alpha = 0.3f + 0.7f * ((sin(phase + i * 0.9f) + 1f) * 0.5f)
                    val sx = w * (((i * 37 + 13) % 92 + 4) / 100f)
                    val sy = h * (((i * 53 + 11) % 86 + 6) / 100f)
                    drawCircle(Color.White.copy(alpha = alpha), radius = 2.5f + (i % 3) * 1.5f, center = Offset(sx, sy))
                }
            }
        }
    }
}

@Composable
private fun DraggableAnimatedRoomSticker(
    placed: PlacedRoomSticker,
    sticker: RewardStickerItem,
    phaseOffset: Float,
    roomWidthPx: Float,
    roomHeightPx: Float,
    voiceEngine: VoiceAndMusicEngine,
    onDragFinished: (Float, Float) -> Unit,
    onTapped: () -> Unit
) {
    var xNorm by remember(placed.instanceId, placed.xNorm) { mutableFloatStateOf(placed.xNorm) }
    var yNorm by remember(placed.instanceId, placed.yNorm) { mutableFloatStateOf(placed.yNorm) }
    var isDragging by remember { mutableStateOf(false) }
    var spinCount by remember { mutableIntStateOf(0) }
    var justSpawned by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(220L)
        justSpawned = false
    }

    val idleAnim = rememberInfiniteTransition(label = "stk_idle_${placed.instanceId}")
    val bobState = idleAnim.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            tween(1800 + (phaseOffset * 180).toInt().coerceIn(0, 700), easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "stk_bob"
    )
    val scaleState = animateFloatAsState(
        targetValue = when {
            justSpawned -> 1.24f
            isDragging -> 1.22f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "stk_scale"
    )
    val spinState = animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "stk_spin"
    )

    val stickerPx = with(LocalDensity.current) { 58.dp.toPx() }
    val half = stickerPx / 2f

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (xNorm * roomWidthPx - half).roundToInt(),
                    y = (yNorm * roomHeightPx - half).roundToInt()
                )
            }
            .size(58.dp)
            .graphicsLayer {
                translationY = if (isDragging) 0f else bobState.value
                val s = scaleState.value
                scaleX = s
                scaleY = s
                rotationZ = spinState.value
            }
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .border(2.5.dp, sticker.accentColor, CircleShape)
            .pointerInput(placed.instanceId, roomWidthPx, roomHeightPx) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragCancel = { isDragging = false },
                    onDragEnd = {
                        isDragging = false
                        onDragFinished(xNorm, yNorm)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        if (roomWidthPx > 1f && roomHeightPx > 1f) {
                            xNorm = (xNorm + amount.x / roomWidthPx).coerceIn(0.08f, 0.92f)
                            yNorm = (yNorm + amount.y / roomHeightPx).coerceIn(0.10f, 0.90f)
                        }
                    }
                )
            }
            .clickable {
                spinCount++
                voiceEngine.vibrateGentle()
                voiceEngine.playStickerPopSound(1.12)
                voiceEngine.speak(sticker.spokenPhrase, "en-US")
                onTapped()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = sticker.emoji, fontSize = 32.sp)
    }
}

@Composable
private fun StickerTrayTile(
    sticker: RewardStickerItem,
    unlocked: Boolean,
    onTap: () -> Unit
) {
    val ext = LocalEditorialColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) sticker.accentColor.copy(alpha = 0.20f) else ext.surfaceCard,
        border = BorderStroke(
            width = if (unlocked) 2.dp else 1.dp,
            color = if (unlocked) sticker.accentColor else ext.hairline
        ),
        modifier = Modifier
            .width(96.dp)
            .height(106.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onTap)
            .testTag("sticker_tray_${sticker.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = sticker.emoji,
                    fontSize = 34.sp,
                    modifier = Modifier.graphicsLayer { alpha = if (unlocked) 1f else 0.35f }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sticker.nameEnglish,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (unlocked) sticker.nameBangla else "⭐ ${sticker.requiredStars}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) sticker.accentColor else ext.mutedText,
                    maxLines = 1
                )
            }
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = ext.mutedText,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                )
            }
        }
    }
}
