package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.audio.GameAudioEngine
import com.example.game.GameEngine
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.GameRenderState
import com.example.model.PlayerProgress
import com.example.model.RunSummary
import com.example.model.Zone
import com.example.ui.canvas.drawCollegeFinishGate
import com.example.ui.canvas.drawOverheadBuntings
import com.example.ui.canvas.drawPoliceChaser
import com.example.ui.canvas.drawRoadsideProp
import com.example.ui.canvas.drawStudentOnBike
import com.example.ui.canvas.drawWorldEntity
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicCircleIconButton
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.PoliceRed
import com.example.ui.theme.RoadStripe
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun GameScreen(
    mode: GameMode,
    progress: PlayerProgress,
    audioEngine: GameAudioEngine,
    onRunFinished: (RunSummary) -> Unit,
    onSpendKeyToRevive: (() -> Unit) -> Unit,
    onOpenKeyShop: () -> Unit,
    onToggleRotation: () -> Unit,
    onExitHome: () -> Unit,
    onToggleSound: () -> Unit,
    onSwitchToEndless: () -> Unit
) {
    val engine = remember(audioEngine) {
        GameEngine(audioEngine = audioEngine, onRunFinished = onRunFinished)
    }

    var renderState by remember { mutableStateOf(GameRenderState(mode = mode)) }

    LaunchedEffect(mode) {
        engine.startNewRun(mode, progress.loadout, progress.bestScore)
        renderState = engine.state
    }

    LaunchedEffect(progress.loadout, progress.bestScore) {
        engine.configure(progress.loadout, progress.bestScore)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine.pause()
                renderState = engine.state
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler {
        when (renderState.phase) {
            GamePhase.RUNNING -> {
                engine.pause()
                renderState = engine.state
            }
            GamePhase.CRASHED -> {
                engine.finalizeCrashRun()
                onExitHome()
            }
            else -> onExitHome()
        }
    }

    LaunchedEffect(engine, mode) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    engine.tick(dt)
                    renderState = engine.state
                }
                lastNanos = nanos
            }
        }
    }

    // Crisp DPI-scaled phone swipe controls + double-tap Nitro!
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 26.dp.toPx() }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var gestureConsumed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        engine.activateBoost()
                        renderState = engine.state
                    }
                )
            }
            .pointerInput(swipeThresholdPx) {
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        gestureConsumed = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                        if (gestureConsumed) {
                            // Allow continuous chaining left/right when dragging quickly
                            if (abs(dragAccumX) > swipeThresholdPx * 1.9f && abs(dragAccumX) > abs(dragAccumY)) {
                                if (dragAccumX > 0f) engine.steerRight() else engine.steerLeft()
                                dragAccumX = 0f
                                dragAccumY = 0f
                                renderState = engine.state
                            }
                            return@detectDragGestures
                        }
                        if (abs(dragAccumX) > swipeThresholdPx && abs(dragAccumX) > abs(dragAccumY)) {
                            if (dragAccumX > 0f) engine.steerRight() else engine.steerLeft()
                            gestureConsumed = true
                            dragAccumX = 0f
                            dragAccumY = 0f
                            renderState = engine.state
                        } else if (abs(dragAccumY) > swipeThresholdPx) {
                            if (dragAccumY < 0f) engine.jump() else engine.swipeDownAction()
                            gestureConsumed = true
                            dragAccumX = 0f
                            dragAccumY = 0f
                            renderState = engine.state
                        }
                    }
                )
            }
    ) {
        // === FULL-BLEED ASPECT-ADAPTIVE 2D CARTOON CANVAS ===
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val zone = renderState.currentZone

            // Keep road proportional in BOTH Portrait & Landscape!
            val roadHalf = minOf(w * 0.39f, h * 0.44f)
            val roadLeft = (w / 2f) - roadHalf
            val roadRight = (w / 2f) + roadHalf
            val roadWidth = roadRight - roadLeft
            val laneWidth = roadWidth / 3f

            fun laneToDrawX(lanePos: Float): Float = roadLeft + laneWidth * (lanePos + 0.5f)
            fun normToDrawX(normX: Float): Float {
                val frac = (normX - GameEngine.ROAD_LEFT_FRACTION) /
                    (GameEngine.ROAD_RIGHT_FRACTION - GameEngine.ROAD_LEFT_FRACTION)
                return roadLeft + roadWidth * frac
            }

            val shakeX = if (renderState.screenShake > 0f) (Random.nextFloat() - 0.5f) * w * renderState.screenShake else 0f
            val shakeY = if (renderState.screenShake > 0f) (Random.nextFloat() - 0.5f) * h * renderState.screenShake else 0f

            translate(left = shakeX, top = shakeY) {
                // Lush grass backdrop
                drawRect(color = zone.grassColor, size = size)

                // Soft moving lawn stripes for speed perception
                val grassBandH = h * 0.14f
                val bandOffset = (renderState.roadScroll * h * 0.65f) % (grassBandH * 2f)
                var by = -grassBandH * 2f + bandOffset
                while (by < h + grassBandH) {
                    drawRect(
                        color = zone.grassAccent.copy(alpha = 0.22f),
                        topLeft = Offset(0f, by),
                        size = Size(w, grassBandH)
                    )
                    by += grassBandH * 2f
                }

                // Roadside Shoulder Curbs (crisp striped blocks)
                val curbW = (roadWidth * 0.044f).coerceIn(14f, 26f)
                val curbH = h * 0.075f
                val curbOffset = (renderState.roadScroll * h) % (curbH * 2f)
                var cy = -curbH * 2f + curbOffset
                while (cy < h + curbH) {
                    drawRect(zone.shoulderColor, Offset(roadLeft - curbW, cy), Size(curbW, curbH))
                    drawRect(Color.White, Offset(roadLeft - curbW, cy + curbH), Size(curbW, curbH))
                    drawRect(zone.shoulderColor, Offset(roadRight, cy), Size(curbW, curbH))
                    drawRect(Color.White, Offset(roadRight, cy + curbH), Size(curbW, curbH))
                    cy += curbH * 2f
                }

                // Rich Asphalt Road with subtle edge vignette
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            zone.roadColor.copy(alpha = 0.92f),
                            zone.roadColor,
                            zone.roadColor,
                            zone.roadColor.copy(alpha = 0.92f)
                        ),
                        startX = roadLeft,
                        endX = roadRight
                    ),
                    topLeft = Offset(roadLeft, 0f),
                    size = Size(roadWidth, h)
                )

                // Subtle scrolling asphalt grain speckles
                val speckleScroll = (renderState.roadScroll * h) % h
                for (i in 0..28) {
                    val sx = roadLeft + ((i * 97 + 19) % roadWidth.toInt().coerceAtLeast(1)).toFloat()
                    val sy = (speckleScroll + i * 71f) % h
                    drawCircle(
                        color = if (i % 2 == 0) Color(0x18FFFFFF) else Color(0x1A000000),
                        radius = if (i % 3 == 0) 3.2f else 2f,
                        center = Offset(sx, sy)
                    )
                }

                // Bold comic road borders
                drawLine(ComicInk, Offset(roadLeft, 0f), Offset(roadLeft, h), strokeWidth = 4.5f)
                drawLine(ComicInk, Offset(roadRight, 0f), Offset(roadRight, h), strokeWidth = 4.5f)

                // Dashed Lane Dividers
                val dashH = h * 0.06f
                val dashGap = h * 0.055f
                val dashPeriod = dashH + dashGap
                val dashOffset = (renderState.roadScroll * h) % dashPeriod
                for (laneSep in 1..2) {
                    val sx = roadLeft + laneWidth * laneSep
                    var dy = -dashPeriod + dashOffset
                    while (dy < h + dashPeriod) {
                        drawLine(
                            color = RoadStripe.copy(alpha = 0.88f),
                            start = Offset(sx, dy),
                            end = Offset(sx, dy + dashH),
                            strokeWidth = 6f
                        )
                        dy += dashPeriod
                    }
                }

                // Roadside cartoon props (trees, houses, lamps)
                renderState.props.forEach { prop ->
                    drawRoadsideProp(prop, zone, roadLeft, roadRight, h)
                }

                // Overhead festive triangular bunting strings scrolling over the street!
                val buntingPeriod = h * 0.92f
                val buntingY = ((renderState.roadScroll * h * 0.85f) % buntingPeriod) - 40f
                drawOverheadBuntings(roadLeft, roadRight, buntingY, zone)

                // Grand College Finish Gate Arch!
                if (renderState.finishGateVisible) {
                    drawCollegeFinishGate(renderState.finishGateY, roadLeft, roadRight, h)
                }

                // Speed lines during Nitro / Turbo / Chai surge
                if (renderState.powerUps.isInvincible || renderState.powerUps.chaiSurgeTimer > 0f) {
                    val isNitro = renderState.powerUps.nitroActive
                    val lineAlpha = if (isNitro) 0.72f else 0.42f
                    val lineColor = if (isNitro) ShieldCyan else Color.White
                    for (i in 0..13) {
                        val lx = roadLeft + ((i * 73) % roadWidth.toInt().coerceAtLeast(1)).toFloat()
                        val ly = ((renderState.animTime * 2200f + i * 190f) % (h + 200f)) - 100f
                        drawLine(
                            color = lineColor.copy(alpha = lineAlpha),
                            start = Offset(lx, ly),
                            end = Offset(lx, ly + if (isNitro) 115f else 84f),
                            strokeWidth = if (isNitro) 5f else 3.5f
                        )
                    }
                }

                // Ground entities (speed pads, potholes)
                renderState.entities.filter {
                    it.kind == EntityKind.SPEED_PAD || it.kind == EntityKind.POTHOLE
                }.forEach { entity ->
                    drawWorldEntity(
                        entity = entity,
                        centerX = laneToDrawX(entity.lane),
                        centerY = entity.y * h,
                        laneWidth = laneWidth,
                        animTime = renderState.animTime
                    )
                }

                // Horn sound-wave rings
                renderState.hornWaves.forEach { wave ->
                    drawCircle(
                        color = wave.color.copy(alpha = wave.alpha * 0.85f),
                        radius = wave.radius * roadWidth,
                        center = Offset(normToDrawX(wave.x), wave.y * h),
                        style = Stroke(width = 10f * wave.alpha + 3f)
                    )
                }

                // Dynamic Entities back-to-front
                renderState.entities.filter {
                    it.kind != EntityKind.SPEED_PAD && it.kind != EntityKind.POTHOLE
                }.sortedBy { it.y }.forEach { entity ->
                    drawWorldEntity(
                        entity = entity,
                        centerX = laneToDrawX(entity.lane),
                        centerY = entity.y * h,
                        laneWidth = laneWidth,
                        animTime = renderState.animTime
                    )
                }

                // Chasing Police Patrol Bike!
                if (renderState.policeChaser.active) {
                    drawPoliceChaser(
                        centerX = laneToDrawX(renderState.policeChaser.lane),
                        centerY = renderState.policeChaser.y * h,
                        unitSize = laneWidth * 0.48f,
                        flashPhase = renderState.policeChaser.flashPhase
                    )
                }

                // Customized Student on Bike!
                val blinkAlpha = if (renderState.invulnerableFlashTimer > 0f &&
                    (renderState.animTime * 16f).toInt() % 2 == 0
                ) 0.45f else 1f
                drawStudentOnBike(
                    centerX = laneToDrawX(renderState.playerLanePos),
                    centerY = GameEngine.PLAYER_Y * h,
                    unitSize = laneWidth * 0.54f,
                    loadout = progress.loadout,
                    tiltDegrees = renderState.playerTilt,
                    jumpHeight = renderState.playerJumpHeight,
                    animTime = renderState.animTime,
                    shieldActive = renderState.powerUps.shieldActive,
                    magnetActive = renderState.powerUps.magnetTimer > 0f,
                    turboActive = renderState.powerUps.turboTimer > 0f || renderState.powerUps.chaiSurgeTimer > 0f,
                    nitroActive = renderState.powerUps.nitroActive,
                    alpha = blinkAlpha
                )

                // Particles & confetti
                renderState.particles.forEach { pt ->
                    val ratio = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    val px = normToDrawX(pt.x)
                    val py = pt.y * h
                    if (pt.isSquare) {
                        rotate(degrees = pt.rotation, pivot = Offset(px, py)) {
                            drawRect(
                                color = pt.color.copy(alpha = ratio),
                                topLeft = Offset(px - pt.size / 2f, py - pt.size / 2f),
                                size = Size(pt.size, pt.size * 0.65f)
                            )
                        }
                    } else {
                        drawCircle(
                            color = pt.color.copy(alpha = ratio),
                            radius = pt.size * (0.4f + ratio * 0.6f),
                            center = Offset(px, py)
                        )
                    }
                }
            }

            // Electric cyan Nitro Overdrive edge vignette!
            if (renderState.nitroGlowAlpha > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, ShieldCyan.copy(alpha = renderState.nitroGlowAlpha * 0.36f)),
                        center = Offset(w / 2f, h / 2f),
                        radius = maxOf(w, h) * 0.68f
                    ),
                    size = size
                )
            }

            // Hit flash
            if (renderState.hitFlashAlpha > 0f) {
                drawRect(color = CoralRush.copy(alpha = renderState.hitFlashAlpha * 0.45f), size = size)
            }
        }

        // === FLOATING COMIC CALLOUTS ===
        renderState.callouts.forEach { callout ->
            val progressAlpha = (callout.life / callout.maxLife).coerceIn(0f, 1f)
            Box(modifier = Modifier.fillMaxSize()) {
                val xAlign = when {
                    callout.x < 0.36f -> Alignment.TopStart
                    callout.x > 0.64f -> Alignment.TopEnd
                    else -> Alignment.TopCenter
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = callout.color.copy(alpha = progressAlpha),
                    border = BorderStroke(2.dp, ComicInk.copy(alpha = progressAlpha)),
                    modifier = Modifier
                        .align(xAlign)
                        .padding(
                            top = (callout.y * 500f).coerceIn(88f, 400f).dp,
                            start = 24.dp,
                            end = 24.dp
                        )
                ) {
                    Text(
                        text = callout.text,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = (13f * callout.scale).sp),
                        color = ComicInk.copy(alpha = progressAlpha),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // === TOP HUD ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Score & Speed
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WarmWhite.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, ComicInk)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${renderState.score}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ComicInk
                            )
                            Text(
                                text = "${renderState.speedKmh.roundToInt()} km/h",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (renderState.powerUps.nitroActive) Color(0xFF0284C7) else Color(0xFF475569)
                            )
                        }
                        if (renderState.combo > 1 || renderState.powerUps.nitroActive) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (renderState.powerUps.nitroActive) ShieldCyan else CoralRush,
                                border = BorderStroke(2.dp, ComicInk)
                            ) {
                                Text(
                                    text = if (renderState.powerUps.nitroActive) "2×N₂O" else "x${renderState.combo}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (renderState.powerUps.nitroActive) ComicInk else Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Coins + Keys + Rotate + Mute + Pause
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MangoYellow,
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, stringResource(R.string.cd_coin_icon), tint = ComicInk, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+${renderState.runCoins}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = ComicInk)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ShieldCyan,
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.VpnKey, stringResource(R.string.cd_key_icon), tint = ComicInk, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${progress.revivalKeys}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = ComicInk)
                        }
                    }
                    ComicCircleIconButton(
                        onClick = onToggleRotation,
                        contentDescription = stringResource(R.string.cd_rotate_screen),
                        containerColor = WarmWhite.copy(alpha = 0.94f),
                        testTag = "game_rotate_button"
                    ) {
                        Icon(Icons.Rounded.ScreenRotation, null, tint = ComicInk, modifier = Modifier.size(18.dp))
                    }
                    ComicCircleIconButton(
                        onClick = {
                            if (renderState.phase == GamePhase.RUNNING) engine.pause()
                            else if (renderState.phase == GamePhase.PAUSED) engine.resume()
                            renderState = engine.state
                        },
                        contentDescription = stringResource(R.string.cd_pause),
                        containerColor = WarmWhite.copy(alpha = 0.94f),
                        testTag = "pause_game_button"
                    ) {
                        Icon(Icons.Rounded.Pause, null, tint = ComicInk, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Row combining Journey Progress Bar + Dedicated Nitro Fuel Gauge!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == GameMode.STORY_TO_COLLEGE) {
                    val frac = (renderState.distanceMeters / Zone.TOTAL_JOURNEY_METERS).coerceIn(0f, 1f)
                    Surface(
                        modifier = Modifier.weight(1.15f),
                        shape = RoundedCornerShape(50),
                        color = WarmWhite.copy(alpha = 0.92f),
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Home, "Home", tint = SunsetOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFE2E8F0))
                                    .border(1.5.dp, ComicInk, RoundedCornerShape(50))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(10.dp)
                                        .background(Brush.horizontalGradient(listOf(MangoYellow, SunsetOrange, TealPop)))
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${(Zone.TOTAL_JOURNEY_METERS - renderState.distanceMeters).coerceAtLeast(0f).toInt()}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = ComicInk
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(Icons.Rounded.School, "Campus", tint = TealPop, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Glowing Nitro Gauge Bar!
                val nitroPct = renderState.boostMeter.coerceIn(0f, 1f)
                val nitroReady = nitroPct >= GameEngine.NITRO_MIN_TO_IGNITE
                Surface(
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(50),
                    color = WarmWhite.copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, if (renderState.powerUps.nitroActive) ShieldCyan else ComicInk)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Nitro Gauge",
                            tint = if (renderState.powerUps.nitroActive) ShieldCyan else if (nitroReady) SunsetOrange else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1E293B))
                                .border(1.5.dp, ComicInk, RoundedCornerShape(50))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(nitroPct)
                                    .height(10.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            if (renderState.powerUps.nitroActive) {
                                                listOf(Color(0xFF0284C7), ShieldCyan, Color.White)
                                            } else {
                                                listOf(SkyAzure, TealPop, MangoYellow, SunsetOrange)
                                            }
                                        )
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (renderState.powerUps.nitroActive) "MAX" else "${(nitroPct * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = ComicInk
                        )
                    }
                }
            }

            // Active Power-up Badges + 4-Lifeline Hearts Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = WarmWhite.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, ComicInk)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .semantics { contentDescription = "Lifelines remaining: ${renderState.lives} of ${renderState.maxLives}" },
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(renderState.maxLives) { idx ->
                            val filled = idx < renderState.lives
                            Icon(
                                imageVector = if (filled) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (filled) CoralRush else Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (renderState.powerUps.shieldActive) {
                        PowerBadge(label = "SHIELD", color = ShieldCyan, icon = Icons.Rounded.Shield)
                    }
                    if (renderState.powerUps.magnetTimer > 0f) {
                        PowerBadge(label = "MAGNET ${renderState.powerUps.magnetTimer.roundToInt()}s", color = CoralRush, icon = Icons.Rounded.Bolt)
                    }
                    if (renderState.powerUps.turboTimer > 0f) {
                        PowerBadge(label = "TURBO ${renderState.powerUps.turboTimer.roundToInt()}s", color = GoldCoin, icon = Icons.Rounded.Bolt)
                    }
                    if (renderState.powerUps.whistleTimer > 0f) {
                        PowerBadge(label = "NO POLICE ${renderState.powerUps.whistleTimer.roundToInt()}s", color = PoliceBlue, icon = Icons.Rounded.Shield)
                    }
                }
            }
        }

        // Zone Entry Banner
        AnimatedVisibility(
            visible = renderState.zoneBannerTitle != null && renderState.phase == GamePhase.RUNNING,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 132.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MangoYellow,
                border = BorderStroke(2.5.dp, ComicInk)
            ) {
                Text(
                    text = renderState.zoneBannerTitle ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    color = ComicInk,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        // Countdown Overlay with quick Swipe Tip
        if (renderState.phase == GamePhase.COUNTDOWN) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (renderState.countdownValue == 0) TealPop else MangoYellow,
                    border = BorderStroke(4.dp, ComicInk),
                    modifier = Modifier.size(120.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (renderState.countdownValue == 0) "GO!" else "${renderState.countdownValue}",
                            style = MaterialTheme.typography.displayLarge,
                            color = ComicInk
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ComicInk.copy(alpha = 0.85f),
                    border = BorderStroke(2.dp, MangoYellow)
                ) {
                    Text(
                        text = "Swipe ◄ ► • ▲ Hop • ▼ Horn/Drop • 2×Tap Nitro",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // === BOTTOM SMOOTH THUMB CONTROLS ===
        if (renderState.phase == GamePhase.RUNNING) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThumbControlButton(
                        color = WarmWhite.copy(alpha = 0.88f),
                        contentDescription = stringResource(R.string.cd_steer_left),
                        testTag = "steer_left_button",
                        onClick = { engine.steerLeft(); renderState = engine.state }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = ComicInk, modifier = Modifier.size(28.dp))
                    }
                    ThumbControlButton(
                        color = WarmWhite.copy(alpha = 0.88f),
                        contentDescription = stringResource(R.string.cd_steer_right),
                        testTag = "steer_right_button",
                        onClick = { engine.steerRight(); renderState = engine.state }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ComicInk, modifier = Modifier.size(28.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    val hornReady = renderState.hornCooldown <= 0f
                    ThumbControlButton(
                        color = if (hornReady) MangoYellow else Color(0xFFCBD5E1),
                        contentDescription = stringResource(R.string.cd_horn_button),
                        label = if (hornReady) "HORN" else "${renderState.hornCooldown.roundToInt()}s",
                        testTag = "horn_button",
                        onClick = { engine.honkHorn(); renderState = engine.state }
                    ) {
                        Icon(Icons.Rounded.Campaign, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                    }

                    ThumbControlButton(
                        color = SkyAzure,
                        contentDescription = stringResource(R.string.cd_jump_button),
                        label = "HOP",
                        testTag = "jump_button",
                        onClick = { engine.jump(); renderState = engine.state }
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                    }

                    val nitroReady = renderState.boostMeter >= GameEngine.NITRO_MIN_TO_IGNITE
                    ThumbControlButton(
                        color = when {
                            renderState.powerUps.nitroActive -> ShieldCyan
                            nitroReady -> SunsetOrange
                            else -> Color(0xFF94A3B8)
                        },
                        contentDescription = stringResource(R.string.cd_nitro_button),
                        label = if (renderState.powerUps.nitroActive) "ON!" else "NITRO",
                        testTag = "boost_button",
                        onClick = { engine.activateBoost(); renderState = engine.state }
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            null,
                            tint = if (renderState.powerUps.nitroActive) ComicInk else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // === PAUSE MODAL ===
        if (renderState.phase == GamePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA1E1B2E)),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 24.dp),
                    containerColor = WarmWhite
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("PAUSED", style = MaterialTheme.typography.displayMedium, color = ComicInk)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${renderState.currentZone.title} • ${renderState.distanceMeters.toInt()} m",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF475569)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        ComicButton(
                            onClick = { engine.resume(); renderState = engine.state },
                            containerColor = TealPop,
                            contentColor = ComicInk,
                            testTag = "resume_game_button",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = ComicInk)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge, color = ComicInk)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ComicButton(
                            onClick = onToggleSound,
                            containerColor = MangoYellow,
                            contentColor = ComicInk,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                null,
                                tint = ComicInk
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (progress.soundEnabled) "SOUND: ON" else "SOUND: OFF",
                                style = MaterialTheme.typography.labelLarge,
                                color = ComicInk
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ComicButton(
                            onClick = onExitHome,
                            containerColor = WarmWhite,
                            contentColor = ComicInk,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = ComicInk)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.labelLarge, color = ComicInk)
                        }
                    }
                }
            }
        }

        // === CRASH MODAL WITH KEY REVIVAL SYSTEM! ===
        if (renderState.phase == GamePhase.CRASHED && renderState.runSummary != null) {
            val summary = renderState.runSummary!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB1E1B2E)),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .padding(horizontal = 20.dp),
                    containerColor = WarmWhite
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PoliceRed,
                            border = BorderStroke(2.5.dp, ComicInk)
                        ) {
                            Text(
                                text = "SAVE YOUR RIDE?",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = summary.crashReason,
                            style = MaterialTheme.typography.titleMedium,
                            color = ComicInk,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SummaryStatGrid(summary)
                        Spacer(modifier = Modifier.height(14.dp))

                        // REVIVE WITH KEY (Primary action!)
                        if (progress.revivalKeys > 0) {
                            ComicButton(
                                onClick = {
                                    onSpendKeyToRevive {
                                        engine.reviveCurrentRun()
                                        renderState = engine.state
                                    }
                                },
                                containerColor = ShieldCyan,
                                contentColor = ComicInk,
                                testTag = "revive_with_key_button",
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Icon(Icons.Rounded.VpnKey, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "REVIVE • 4 LIVES (${progress.revivalKeys} Keys)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ComicInk
                                )
                            }
                        } else {
                            ComicButton(
                                onClick = onOpenKeyShop,
                                containerColor = MangoYellow,
                                contentColor = ComicInk,
                                testTag = "crash_get_keys_button",
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Icon(Icons.Rounded.VpnKey, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "GET KEYS (10 for ₹80 / 1000 coins)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = ComicInk
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ComicButton(
                                onClick = {
                                    engine.finalizeCrashRun()
                                    engine.startNewRun(mode, progress.loadout, maxOf(progress.bestScore, summary.score))
                                    renderState = engine.state
                                },
                                containerColor = SunsetOrange,
                                contentColor = Color.White,
                                testTag = "retry_game_button",
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Rounded.Replay, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_retry), style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            ComicButton(
                                onClick = {
                                    engine.finalizeCrashRun()
                                    onExitHome()
                                },
                                containerColor = WarmWhite,
                                contentColor = ComicInk,
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Rounded.Home, null, tint = ComicInk, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.labelLarge, color = ComicInk)
                            }
                        }
                    }
                }
            }
        }

        // === VICTORY: ARRIVED AT GYAN GANGA COLLEGE OF EXCELLENCE! ===
        if (renderState.phase == GamePhase.VICTORY && renderState.runSummary != null) {
            val summary = renderState.runSummary!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA1E1B2E)),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(horizontal = 20.dp),
                    containerColor = WarmWhite
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.5.dp, ComicInk, RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_college_gate_1797652026527),
                                contentDescription = stringResource(R.string.cd_victory_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MangoYellow,
                                border = BorderStroke(2.dp, ComicInk),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = summary.grade,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ComicInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("WELCOME TO", style = MaterialTheme.typography.labelSmall, color = SunsetOrange)
                        Text(
                            text = stringResource(R.string.label_college_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ComicInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < summary.stars) GoldCoin else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        SummaryStatGrid(summary, victoryBonus = 80 + summary.stars * 20)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ComicButton(
                                onClick = {
                                    engine.startNewRun(mode, progress.loadout, maxOf(progress.bestScore, summary.score))
                                    renderState = engine.state
                                },
                                containerColor = SunsetOrange,
                                contentColor = Color.White,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.btn_retry), style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            ComicButton(
                                onClick = onSwitchToEndless,
                                containerColor = TealPop,
                                contentColor = ComicInk,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ENDLESS", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ComicButton(
                            onClick = onExitHome,
                            containerColor = WarmWhite,
                            contentColor = ComicInk,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Home, null, tint = ComicInk)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_home), style = MaterialTheme.typography.labelLarge, color = ComicInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThumbControlButton(
    color: Color,
    contentDescription: String,
    label: String? = null,
    testTag: String? = null,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val mod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    val cd = contentDescription
    Box(
        modifier = mod
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .border(2.5.dp, ComicInk, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ComicInk.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .semantics { this.contentDescription = cd },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            icon()
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                    color = ComicInk
                )
            }
        }
    }
}

@Composable
private fun PowerBadge(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color,
        border = BorderStroke(2.dp, ComicInk)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ComicInk, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = ComicInk)
        }
    }
}

@Composable
private fun SummaryStatGrid(summary: RunSummary, victoryBonus: Int = 0) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFF3C4),
        border = BorderStroke(2.dp, ComicInk)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("SCORE", "${summary.score}")
            StatItem("COINS", "+${summary.coinsCollected + victoryBonus}")
            StatItem("CLOSES", "${summary.closeCalls}")
            StatItem("TIME", "${summary.timeSeconds.roundToInt()}s")
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = ComicInk)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
    }
}
