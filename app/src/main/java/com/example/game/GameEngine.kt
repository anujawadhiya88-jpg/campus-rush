package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.GameAudioEngine
import com.example.model.ActivePowerUps
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationCategory
import com.example.model.EntityKind
import com.example.model.FloatingCallout
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.GameRenderState
import com.example.model.HornWave
import com.example.model.Particle
import com.example.model.PoliceChaser
import com.example.model.RiderLoadout
import com.example.model.RoadsideProp
import com.example.model.RunSummary
import com.example.model.WorldEntity
import com.example.model.Zone
import com.example.ui.theme.CoralRush
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.PoliceRed
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    private val audioEngine: GameAudioEngine,
    private val onRunFinished: (RunSummary) -> Unit
) {
    companion object {
        const val PLAYER_Y = 0.77f
        const val ROAD_LEFT_FRACTION = 0.12f
        const val ROAD_RIGHT_FRACTION = 0.88f
        const val HORN_COOLDOWN_SECONDS = 2.4f
        const val JUMP_DURATION_SECONDS = 0.60f
        const val COUNTDOWN_TOTAL = 2.2f
        const val NITRO_MIN_TO_IGNITE = 0.30f
        const val NITRO_DRAIN_PER_SEC = 0.25f
    }

    var state: GameRenderState = GameRenderState()
        private set

    private var bestScoreSnapshot: Int = 0
    private var loadout: RiderLoadout = RiderLoadout()
    private var nextEntityId = 1L
    private var nextCalloutId = 1L
    private var nextPropId = 1L
    private var spawnTimer = 0.85f
    private var coinWaveTimer = 1.6f
    private var powerUpTimer = 4.5f
    private var propSpawnTimer = 0.1f
    private var countdownTimer = COUNTDOWN_TOTAL
    private var lastCountdownBeep = 4
    private var jumpTimer = 0f
    private var exhaustTimer = 0f
    private var runReported = false

    fun configure(loadout: RiderLoadout, bestScore: Int) {
        this.loadout = loadout
        this.bestScoreSnapshot = bestScore
    }

    fun startNewRun(mode: GameMode, loadout: RiderLoadout, bestScore: Int) {
        this.loadout = loadout
        this.bestScoreSnapshot = bestScore
        spawnTimer = 0.82f
        coinWaveTimer = 1.25f
        powerUpTimer = 3.8f
        propSpawnTimer = 0f
        countdownTimer = COUNTDOWN_TOTAL
        lastCountdownBeep = 4
        jumpTimer = 0f
        exhaustTimer = 0f
        runReported = false

        val initialProps = mutableListOf<RoadsideProp>()
        for (i in 0..8) {
            val y = i * 0.15f - 0.12f
            initialProps.add(createProp(-1, y))
            initialProps.add(createProp(1, y + 0.05f))
        }

        state = GameRenderState(
            phase = GamePhase.COUNTDOWN,
            mode = mode,
            countdownValue = 3,
            currentZone = Zone.HOME_COLONY,
            zoneBannerTitle = "Home Colony",
            zoneBannerTimer = 2.2f,
            props = initialProps,
            boostMeter = 0.50f,
            lives = 4,
            maxLives = 4
        )
    }

    /**
     * Revives the student right where they crashed after spending 1 Revival Key.
     * Restores all 4 lifelines, clears nearby obstacles, and gives invulnerability.
     */
    fun reviveCurrentRun() {
        if (state.phase != GamePhase.CRASHED) return
        runReported = false
        val playerX = laneToScreenX(state.playerLanePos)

        val clearedEntities = state.entities.map { entity ->
            if (entity.kind.isObstacle && entity.y in (PLAYER_Y - 0.36f)..(PLAYER_Y + 0.24f)) {
                val dir = if (entity.lane >= state.playerLanePos) 4.2f else -4.2f
                entity.copy(knockedAway = true, knockVx = dir, knockVy = -0.9f)
            } else {
                entity
            }
        }

        val reviveParticles = makeBurst(playerX, PLAYER_Y, GoldCoin, 18, 0.36f) +
            makeBurst(playerX, PLAYER_Y, ShieldCyan, 14, 0.26f)

        state = state.copy(
            phase = GamePhase.RUNNING,
            entities = clearedEntities,
            lives = 4,
            maxLives = 4,
            invulnerableFlashTimer = 2.8f,
            hitFlashAlpha = 0f,
            screenShake = 0.008f,
            boostMeter = (state.boostMeter + 0.25f).coerceAtMost(1f),
            revivesUsed = state.revivesUsed + 1,
            crashReason = "",
            runSummary = null,
            particles = state.particles + reviveParticles,
            callouts = state.callouts + FloatingCallout(
                id = nextCalloutId++,
                text = "4 LIVES RESTORED!",
                x = playerX,
                y = PLAYER_Y - 0.12f,
                color = GoldCoin,
                life = 1.2f,
                maxLife = 1.2f,
                scale = 1.22f
            )
        )
    }

    /**
     * Finalizes the crashed run's coins/score when the player declines to revive.
     */
    fun finalizeCrashRun() {
        val summary = state.runSummary
        if (summary != null && !runReported) {
            runReported = true
            onRunFinished(summary)
        }
    }

    fun pause() {
        if (state.phase == GamePhase.RUNNING) {
            state = state.copy(phase = GamePhase.PAUSED)
        }
    }

    fun resume() {
        if (state.phase == GamePhase.PAUSED) {
            state = state.copy(phase = GamePhase.RUNNING)
        }
    }

    fun steerLeft() {
        if (state.phase != GamePhase.RUNNING) return
        val next = (state.playerLane - 1).coerceAtLeast(0)
        if (next != state.playerLane) {
            state = state.copy(playerLane = next)
            audioEngine.playLaneSwipe()
        }
    }

    fun steerRight() {
        if (state.phase != GamePhase.RUNNING) return
        val next = (state.playerLane + 1).coerceAtMost(2)
        if (next != state.playerLane) {
            state = state.copy(playerLane = next)
            audioEngine.playLaneSwipe()
        }
    }

    fun jump() {
        if (state.phase != GamePhase.RUNNING || state.isJumping) return
        jumpTimer = JUMP_DURATION_SECONDS
        state = state.copy(isJumping = true)
        audioEngine.playJump()
        addCallout("HOP!", laneToScreenX(state.playerLanePos), PLAYER_Y - 0.09f, SkyAzure, 0.9f)
        emitBurst(laneToScreenX(state.playerLanePos), PLAYER_Y + 0.03f, Color.White, 6, 0.14f)
    }

    /**
     * Phone-style Down Swipe: if mid-air, slams straight back down quickly;
     * if grounded, blasts the Desi Horn to scare stray animals!
     */
    fun swipeDownAction() {
        if (state.phase != GamePhase.RUNNING) return
        if (state.isJumping && jumpTimer > 0.08f) {
            jumpTimer = 0.04f
            emitBurst(laneToScreenX(state.playerLanePos), PLAYER_Y + 0.03f, MangoYellow, 8, 0.18f)
            addCallout("DROP!", laneToScreenX(state.playerLanePos), PLAYER_Y - 0.06f, TealPop, 0.85f)
        } else {
            honkHorn()
        }
    }

    fun honkHorn() {
        if (state.phase != GamePhase.RUNNING || state.hornCooldown > 0f) return
        val hornOption = CustomizationCatalog.find(CustomizationCategory.HORN, loadout.hornId)
        audioEngine.playHorn(loadout.hornId)

        val playerX = laneToScreenX(state.playerLanePos)
        val wave = HornWave(
            x = playerX,
            y = PLAYER_Y - 0.03f,
            radius = 0.03f,
            maxRadius = 0.36f,
            color = hornOption.color,
            alpha = 1f
        )

        val hornLabel = when (loadout.hornId) {
            "horn_truck" -> "POOO-PONK!"
            "horn_melody" -> "TRING-TRING!"
            else -> "HONK HONK!"
        }
        addCallout(hornLabel, playerX, PLAYER_Y - 0.11f, hornOption.color, 1.05f)

        var scaredCount = 0
        val updatedEntities = state.entities.map { entity ->
            if (entity.kind.isScaredByHorn && !entity.scared && !entity.knockedAway &&
                entity.y in (PLAYER_Y - 0.46f)..(PLAYER_Y + 0.05f)
            ) {
                scaredCount++
                val escapeLane = when {
                    entity.lane <= 0.5f -> -1.4f
                    entity.lane >= 1.5f -> 3.4f
                    else -> if (Random.nextBoolean()) -1.4f else 3.4f
                }
                val animalWord = if (entity.kind == EntityKind.STRAY_COW) "MOO!" else "WOOF!"
                addCallout(animalWord, laneToScreenX(entity.lane), entity.y - 0.05f, Color.White, 0.95f)
                entity.copy(scared = true, targetLane = escapeLane)
            } else {
                entity
            }
        }

        val bonusScore = scaredCount * 40 * state.combo
        val nextBoost = (state.boostMeter + scaredCount * 0.14f).coerceAtMost(1f)
        state = state.copy(
            hornCooldown = HORN_COOLDOWN_SECONDS,
            hornWaves = state.hornWaves + wave,
            entities = updatedEntities,
            animalsHonked = state.animalsHonked + scaredCount,
            score = state.score + bonusScore,
            boostMeter = nextBoost,
            comboTimer = if (scaredCount > 0) 4f else state.comboTimer,
            combo = if (scaredCount > 0) (state.combo + 1).coerceAtMost(8) else state.combo
        )
    }

    /**
     * Dedicated Nitro Overdrive System: burns the Nitro gauge smoothly down to 0,
     * giving invincible smash-through, double score, blue-gold exhaust & speed glow!
     */
    fun activateBoost() {
        if (state.phase != GamePhase.RUNNING) return
        if (state.powerUps.nitroActive) return
        if (state.boostMeter < NITRO_MIN_TO_IGNITE) return
        audioEngine.playNitroIgnite()
        state = state.copy(
            powerUps = state.powerUps.copy(nitroActive = true),
            nitroGlowAlpha = 0.85f,
            screenShake = 0.011f
        )
        addCallout(
            "NITRO OVERDRIVE!",
            laneToScreenX(state.playerLanePos),
            PLAYER_Y - 0.13f,
            ShieldCyan,
            1.28f
        )
        emitBurst(laneToScreenX(state.playerLanePos), PLAYER_Y + 0.04f, ShieldCyan, 16, 0.34f)
        emitBurst(laneToScreenX(state.playerLanePos), PLAYER_Y + 0.04f, GoldCoin, 12, 0.28f)
    }

    fun tick(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        if (dt <= 0f) return

        val nextAnimTime = state.animTime + dt
        if (state.phase == GamePhase.PAUSED) return

        if (state.phase == GamePhase.VICTORY || state.phase == GamePhase.CRASHED) {
            state = state.copy(
                animTime = nextAnimTime,
                particles = updateParticles(state.particles, dt),
                callouts = updateCallouts(state.callouts, dt),
                screenShake = (state.screenShake - dt * 0.04f).coerceAtLeast(0f),
                hitFlashAlpha = (state.hitFlashAlpha - dt * 2.2f).coerceAtLeast(0f),
                nitroGlowAlpha = (state.nitroGlowAlpha - dt * 2.0f).coerceAtLeast(0f)
            )
            return
        }

        if (state.phase == GamePhase.COUNTDOWN) {
            countdownTimer -= dt
            val value = when {
                countdownTimer > 1.45f -> 3
                countdownTimer > 0.72f -> 2
                countdownTimer > 0f -> 1
                else -> 0
            }
            if (value != lastCountdownBeep && value >= 0) {
                lastCountdownBeep = value
                audioEngine.playCountdownTick(go = value == 0)
            }
            state = state.copy(
                animTime = nextAnimTime,
                countdownValue = value,
                zoneBannerTimer = (state.zoneBannerTimer - dt).coerceAtLeast(0f),
                phase = if (countdownTimer <= 0f) GamePhase.RUNNING else GamePhase.COUNTDOWN
            )
            return
        }

        // === RUNNING ===
        val p = state.powerUps
        var nitroActive = p.nitroActive
        var boostMeter = state.boostMeter
        if (nitroActive) {
            boostMeter = (boostMeter - NITRO_DRAIN_PER_SEC * dt).coerceAtLeast(0f)
            if (boostMeter <= 0f) {
                nitroActive = false
            }
        } else {
            boostMeter = (boostMeter + dt * 0.018f).coerceAtMost(1f)
        }

        val newPowerUps = ActivePowerUps(
            shieldActive = p.shieldActive,
            magnetTimer = (p.magnetTimer - dt).coerceAtLeast(0f),
            turboTimer = (p.turboTimer - dt).coerceAtLeast(0f),
            nitroActive = nitroActive,
            whistleTimer = (p.whistleTimer - dt).coerceAtLeast(0f),
            chaiSurgeTimer = (p.chaiSurgeTimer - dt).coerceAtLeast(0f)
        )

        val isSuperFast = newPowerUps.isInvincible
        val baseProgression = 1f + (state.distanceMeters / 2800f).coerceAtMost(0.68f)
        val surgeMultiplier = when {
            newPowerUps.nitroActive -> 1.92f
            newPowerUps.turboTimer > 0f -> 1.78f
            newPowerUps.chaiSurgeTimer > 0f -> 1.38f
            else -> 1f
        }
        val speedFactor = baseProgression * surgeMultiplier
        val speedKmh = 42f * speedFactor + (sin(nextAnimTime * 2f) * 1.4f)
        val roadVelocity = 0.56f * speedFactor
        val metersPerSec = 26f * speedFactor

        val newDistance = state.distanceMeters + metersPerSec * dt
        val newElapsed = state.elapsedTime + dt
        val newZone = Zone.forDistance(newDistance)

        var bannerTitle = state.zoneBannerTitle
        var bannerTimer = (state.zoneBannerTimer - dt).coerceAtLeast(0f)
        if (newZone != state.currentZone) {
            bannerTitle = newZone.title
            bannerTimer = 2.6f
            addCallout(newZone.shortTitle.uppercase() + "!", 0.5f, 0.30f, MangoYellow, 1.3f)
        }

        // Smooth lane interpolation & lean tilt
        val targetLanePos = state.playerLane.toFloat()
        val laneDelta = targetLanePos - state.playerLanePos
        val newLanePos = state.playerLanePos + laneDelta * (dt * 16f).coerceAtMost(1f)
        val targetTilt = (laneDelta * 28f).coerceIn(-19f, 19f)
        val newTilt = state.playerTilt + (targetTilt - state.playerTilt) * (dt * 15f).coerceAtMost(1f)

        // Jump arc
        var jumpHeight = 0f
        var isJumping = state.isJumping
        if (isJumping) {
            jumpTimer -= dt
            if (jumpTimer <= 0f) {
                isJumping = false
                jumpHeight = 0f
            } else {
                val progress = 1f - (jumpTimer / JUMP_DURATION_SECONDS)
                jumpHeight = sin(progress * PI).toFloat()
            }
        }

        var combo = state.combo
        var comboTimer = state.comboTimer - dt
        if (comboTimer <= 0f) {
            combo = 1
            comboTimer = 0f
        }

        val hornCooldown = (state.hornCooldown - dt).coerceAtLeast(0f)
        val invulnFlash = (state.invulnerableFlashTimer - dt).coerceAtLeast(0f)

        // Finish Gate handling in Story mode
        var finishGateVisible = state.finishGateVisible
        var finishGateY = state.finishGateY
        val approachingFinish = state.mode == GameMode.STORY_TO_COLLEGE &&
            newDistance >= (Zone.TOTAL_JOURNEY_METERS - 110f)
        if (approachingFinish && !finishGateVisible) {
            finishGateVisible = true
            finishGateY = -0.25f
        }
        if (finishGateVisible) {
            finishGateY += roadVelocity * dt * 0.92f
        }

        // Spawn entities
        val entities = state.entities.toMutableList()
        if (!finishGateVisible) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                spawnObstacleWave(newZone, entities, speedFactor)
                val baseInterval = when (newZone) {
                    Zone.HOME_COLONY -> 1.36f
                    Zone.BAZAAR_TRAFFIC -> 1.14f
                    Zone.POLICE_CHECKPOST -> 1.04f
                    Zone.GYAN_GANGA_AVENUE -> 1.0f
                }
                spawnTimer = (baseInterval / (0.85f + speedFactor * 0.25f)).coerceAtLeast(0.64f)
            }

            coinWaveTimer -= dt
            if (coinWaveTimer <= 0f) {
                spawnCoinPattern(entities)
                coinWaveTimer = Random.nextFloat() * 1.35f + 1.8f
            }

            powerUpTimer -= dt
            if (powerUpTimer <= 0f) {
                spawnPowerUp(entities, newZone)
                powerUpTimer = Random.nextFloat() * 2.8f + 4.8f
            }
        }

        // Update Props
        propSpawnTimer -= dt
        val props = state.props.mapNotNull { prop ->
            val ny = prop.y + roadVelocity * dt
            if (ny > 1.25f) null else prop.copy(y = ny)
        }.toMutableList()
        if (propSpawnTimer <= 0f) {
            props.add(createProp(-1, -0.14f))
            props.add(createProp(1, -0.12f))
            propSpawnTimer = 0.22f / speedFactor.coerceAtLeast(0.8f)
        }

        // Exhaust particles (blue/cyan plasma sparks during Nitro!)
        exhaustTimer -= dt
        val particles = state.particles.toMutableList()
        if (exhaustTimer <= 0f) {
            val px = laneToScreenX(newLanePos)
            val particleColor = when {
                newPowerUps.nitroActive -> if (Random.nextBoolean()) ShieldCyan else Color(0xFF38BDF8)
                newPowerUps.turboTimer > 0f || newPowerUps.chaiSurgeTimer > 0f ->
                    if (Random.nextBoolean()) SunsetOrange else GoldCoin
                else -> Color(0xCCFFFFFF)
            }
            particles.add(
                Particle(
                    x = px + (Random.nextFloat() - 0.5f) * 0.025f,
                    y = PLAYER_Y + 0.055f,
                    vx = (Random.nextFloat() - 0.5f) * (if (isSuperFast) 0.08f else 0.04f),
                    vy = if (isSuperFast) 0.44f else 0.16f,
                    size = if (isSuperFast) Random.nextFloat() * 10f + 7f else Random.nextFloat() * 5f + 4f,
                    color = particleColor,
                    life = if (isSuperFast) 0.28f else 0.34f,
                    maxLife = if (isSuperFast) 0.28f else 0.34f
                )
            )
            exhaustTimer = if (isSuperFast) 0.024f else 0.08f
        }

        val updatedPolice = updatePoliceChaser(
            state.policeChaser,
            newZone,
            newLanePos,
            newPowerUps,
            dt
        )

        val nitroScoreMult = if (newPowerUps.nitroActive) 2 else 1
        var score = state.score + (metersPerSec * dt * 1.4f * combo * nitroScoreMult).toInt()
        var runCoins = state.runCoins
        var obstaclesDodged = state.obstaclesDodged
        var thugsDodged = state.thugsDodged
        var closeCalls = state.closeCalls
        var activeShield = newPowerUps.shieldActive
        var magnetTimer = newPowerUps.magnetTimer
        var turboTimer = newPowerUps.turboTimer
        var whistleTimer = newPowerUps.whistleTimer
        var chaiSurgeTimer = newPowerUps.chaiSurgeTimer
        var screenShake = (state.screenShake - dt * 0.045f).coerceAtLeast(0f)
        var hitFlashAlpha = (state.hitFlashAlpha - dt * 2.5f).coerceAtLeast(0f)
        val nitroGlowTarget = if (newPowerUps.nitroActive) 0.65f + sin(nextAnimTime * 16f) * 0.15f else 0f
        var nitroGlowAlpha = state.nitroGlowAlpha + (nitroGlowTarget - state.nitroGlowAlpha) * (dt * 6f).coerceAtMost(1f)
        var lives = state.lives
        var crashReason = ""
        var crashed = false
        var newInvulnFlash = invulnFlash
        val callouts = state.callouts.toMutableList()

        val playerX = laneToScreenX(newLanePos)
        val updatedEntities = mutableListOf<WorldEntity>()

        for (raw in entities) {
            var e = raw
            if (e.knockedAway) {
                e = e.copy(
                    lane = e.lane + e.knockVx * dt,
                    y = e.y + e.knockVy * dt,
                    phase = e.phase + dt * 12f
                )
                if (e.y > -0.4f && e.y < 1.35f && e.lane > -2f && e.lane < 4f) {
                    updatedEntities.add(e)
                }
                continue
            }

            var nextY = e.y + (roadVelocity + e.speedOffset) * dt
            var nextLane = e.lane
            var targetLane = e.targetLane

            if (e.scared) {
                val dir = if (targetLane > e.lane) 1f else -1f
                nextLane += dir * dt * 3.8f
            } else if (e.kind == EntityKind.THUG_SCOOTER && e.y in 0.1f..0.62f) {
                if (abs(e.targetLane - e.lane) < 0.04f && Random.nextFloat() < dt * 0.8f) {
                    targetLane = state.playerLane.toFloat()
                }
                nextLane += (targetLane - nextLane) * (dt * 1.4f).coerceAtMost(1f)
            } else if (e.kind == EntityKind.STRAY_DOG && e.y in 0.18f..0.65f) {
                val sway = sin(e.phase * 3f) * 0.16f
                nextLane = (e.targetLane + sway).coerceIn(0f, 2f)
            } else if (e.kind == EntityKind.STRAY_COW && e.y in 0.12f..0.7f) {
                nextLane += sin(e.phase * 0.9f) * dt * 0.16f
            }

            if (magnetTimer > 0f && (e.kind == EntityKind.COIN || e.kind == EntityKind.TEXTBOOK)) {
                val distY = abs(nextY - PLAYER_Y)
                if (distY < 0.36f) {
                    nextLane += (newLanePos - nextLane) * (dt * 9.5f).coerceAtMost(1f)
                    nextY += (PLAYER_Y - nextY) * (dt * 5.2f).coerceAtMost(1f)
                }
            }

            e = e.copy(
                y = nextY,
                lane = nextLane,
                targetLane = targetLane,
                phase = e.phase + dt * 4f
            )

            if (e.y > 1.24f || e.lane < -1.8f || e.lane > 3.8f) continue

            // Orientation-independent collision detection in normalized lane units!
            val entityX = laneToScreenX(e.lane)
            val dLane = abs(e.lane - newLanePos)
            val dy = abs(e.y - PLAYER_Y)
            val hitLane = (e.kind.widthRatio * 0.44f) + 0.18f
            val hitY = (e.kind.heightPxRef * 0.42f) + 0.036f

            if (!e.collected && !e.scared && dLane < hitLane && dy < hitY) {
                when (e.kind) {
                    EntityKind.SPEED_PAD -> {
                        chaiSurgeTimer = 2.0f
                        score += 60 * combo * nitroScoreMult
                        boostMeter = (boostMeter + 0.20f).coerceAtMost(1f)
                        audioEngine.playBoost()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "ZOOM!", playerX, PLAYER_Y - 0.1f, TealPop, 0.85f, 0.85f, 1.15f)
                        )
                        e = e.copy(collected = true)
                    }
                    EntityKind.COIN -> {
                        runCoins += 10
                        score += 20 * combo * nitroScoreMult
                        boostMeter = (boostMeter + 0.045f).coerceAtMost(1f)
                        audioEngine.playCoin()
                        particles.addAll(makeBurst(entityX, e.y, GoldCoin, 6, 0.18f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.TEXTBOOK -> {
                        runCoins += 25
                        score += 120 * combo * nitroScoreMult
                        combo = (combo + 1).coerceAtMost(8)
                        comboTimer = 4.5f
                        boostMeter = (boostMeter + 0.12f).coerceAtMost(1f)
                        audioEngine.playTextbook()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "A+ NOTES! x$combo", entityX, e.y - 0.05f, MangoYellow, 0.95f, 0.95f, 1.05f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, SkyAzure, 9, 0.22f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.NITRO_CAN -> {
                        boostMeter = (boostMeter + 0.42f).coerceAtMost(1f)
                        score += 110 * combo
                        audioEngine.playPowerUp()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "+NITRO N₂O!", entityX, e.y - 0.06f, ShieldCyan, 1.0f, 1.0f, 1.18f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, ShieldCyan, 14, 0.28f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.MASALA_CHAI -> {
                        chaiSurgeTimer = 3.2f
                        boostMeter = (boostMeter + 0.32f).coerceAtMost(1f)
                        score += 90 * combo
                        audioEngine.playPowerUp()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "CHAI BOOST!", entityX, e.y - 0.05f, SunsetOrange, 1.0f, 1.0f, 1.15f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, SunsetOrange, 11, 0.25f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.HELMET_SHIELD -> {
                        activeShield = true
                        score += 80
                        audioEngine.playPowerUp()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "SHIELD ON!", entityX, e.y - 0.05f, ShieldCyan, 1.0f, 1.0f, 1.15f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, ShieldCyan, 12, 0.25f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.MAGNET -> {
                        magnetTimer = 7.0f
                        score += 80
                        audioEngine.playPowerUp()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "COIN MAGNET!", entityX, e.y - 0.05f, CoralRush, 1.0f, 1.0f, 1.15f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, CoralRush, 12, 0.25f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.TURBO_ROCKET -> {
                        turboTimer = 4.6f
                        score += 120
                        audioEngine.playBoost()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "ROCKET RUSH!", entityX, e.y - 0.06f, GoldCoin, 1.1f, 1.1f, 1.25f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, MangoYellow, 16, 0.34f))
                        e = e.copy(collected = true)
                    }
                    EntityKind.WHISTLE_JAMMER -> {
                        whistleTimer = 6.5f
                        score += 100
                        audioEngine.playPowerUp()
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "CHALLAN PASS!", entityX, e.y - 0.05f, PoliceBlue, 1.0f, 1.0f, 1.15f)
                        )
                        particles.addAll(makeBurst(entityX, e.y, PoliceBlue, 12, 0.25f))
                        e = e.copy(collected = true)
                    }
                    else -> {
                        val clearedByJump = e.kind.isJumpable && jumpHeight > 0.28f
                        when {
                            clearedByJump -> {
                                if (!e.dodgedScored) {
                                    score += 65 * combo
                                    boostMeter = (boostMeter + 0.09f).coerceAtMost(1f)
                                    obstaclesDodged++
                                    e = e.copy(dodgedScored = true)
                                    callouts.add(
                                        FloatingCallout(nextCalloutId++, "CLEAN HOP!", playerX, PLAYER_Y - 0.11f, TealPop, 0.8f, 0.8f, 1.05f)
                                    )
                                }
                            }
                            isSuperFast -> {
                                val dir = if (e.lane >= newLanePos) 4.4f else -4.4f
                                e = e.copy(knockedAway = true, knockVx = dir, knockVy = -0.95f)
                                score += 110 * combo * nitroScoreMult
                                obstaclesDodged++
                                if (e.kind == EntityKind.THUG_SCOOTER) thugsDodged++
                                screenShake = 0.012f
                                particles.addAll(makeBurst(entityX, e.y, if (nitroActive) ShieldCyan else SunsetOrange, 14, 0.30f))
                                callouts.add(
                                    FloatingCallout(
                                        nextCalloutId++,
                                        if (nitroActive) "SMASH!" else "BOOM!",
                                        entityX,
                                        e.y - 0.04f,
                                        if (nitroActive) ShieldCyan else GoldCoin,
                                        0.85f,
                                        0.85f,
                                        1.18f
                                    )
                                )
                            }
                            newInvulnFlash > 0f -> {
                                // Post-revive or post-shield grace period
                            }
                            activeShield -> {
                                activeShield = false
                                newInvulnFlash = 1.6f
                                screenShake = 0.014f
                                hitFlashAlpha = 0.45f
                                val dir = if (e.lane >= newLanePos) 3.8f else -3.8f
                                e = e.copy(knockedAway = true, knockVx = dir, knockVy = -0.6f)
                                audioEngine.playShieldSave()
                                particles.addAll(makeBurst(playerX, PLAYER_Y, ShieldCyan, 16, 0.30f))
                                callouts.add(
                                    FloatingCallout(nextCalloutId++, "SAVED!", playerX, PLAYER_Y - 0.1f, ShieldCyan, 1.0f, 1.0f, 1.2f)
                                )
                            }
                            lives > 1 -> {
                                // Lose 1 lifeline out of 4 and keep riding!
                                lives -= 1
                                newInvulnFlash = 2.2f
                                screenShake = 0.018f
                                hitFlashAlpha = 0.60f
                                val dir = if (e.lane >= newLanePos) 4.0f else -4.0f
                                e = e.copy(knockedAway = true, knockVx = dir, knockVy = -0.75f)
                                audioEngine.playShieldSave()
                                particles.addAll(makeBurst(playerX, PLAYER_Y, CoralRush, 14, 0.28f))
                                callouts.add(
                                    FloatingCallout(
                                        nextCalloutId++,
                                        "OUCH! $lives LEFT",
                                        playerX,
                                        PLAYER_Y - 0.10f,
                                        CoralRush,
                                        1.05f,
                                        1.05f,
                                        1.18f
                                    )
                                )
                            }
                            else -> {
                                lives = 0
                                crashed = true
                                crashReason = crashLabelFor(e.kind)
                                screenShake = 0.022f
                                hitFlashAlpha = 0.7f
                                audioEngine.playCrash()
                                particles.addAll(makeBurst(playerX, PLAYER_Y, CoralRush, 20, 0.35f))
                                callouts.add(
                                    FloatingCallout(nextCalloutId++, "NO LIVES!", playerX, PLAYER_Y - 0.08f, PoliceRed, 1.2f, 1.2f, 1.32f)
                                )
                            }
                        }
                    }
                }
            } else {
                // Close Call / Near-Miss detection in adjacent lane charges Nitro!
                if (e.kind.isObstacle && !e.nearMissScored && !e.scared &&
                    e.y in (PLAYER_Y - 0.04f)..(PLAYER_Y + 0.05f) &&
                    dLane in hitLane..1.18f &&
                    e.kind != EntityKind.POTHOLE
                ) {
                    closeCalls++
                    boostMeter = (boostMeter + 0.12f).coerceAtMost(1f)
                    score += 75 * combo
                    audioEngine.playCloseCall()
                    callouts.add(
                        FloatingCallout(nextCalloutId++, "CLOSE +NITRO!", playerX, PLAYER_Y - 0.13f, ShieldCyan, 0.85f, 0.85f, 0.98f)
                    )
                    e = e.copy(nearMissScored = true)
                }

                if (e.kind.isObstacle && !e.dodgedScored && e.y > PLAYER_Y + 0.08f) {
                    obstaclesDodged++
                    if (e.kind == EntityKind.THUG_SCOOTER) {
                        thugsDodged++
                        score += 65 * combo
                        callouts.add(
                            FloatingCallout(nextCalloutId++, "OUTRUN!", playerX, PLAYER_Y - 0.09f, MangoYellow, 0.75f, 0.75f, 0.95f)
                        )
                    }
                    e = e.copy(dodgedScored = true)
                }
            }

            if (!e.collected) {
                updatedEntities.add(e)
            }
        }

        val hornWaves = state.hornWaves.mapNotNull { w ->
            val nr = w.radius + dt * 0.95f
            if (nr >= w.maxRadius) null
            else w.copy(radius = nr, alpha = (1f - nr / w.maxRadius).coerceIn(0f, 1f))
        }

        // Victory Arrival at Gyan Ganga College of Excellence!
        val reachedCollegeGate = state.mode == GameMode.STORY_TO_COLLEGE &&
            (finishGateVisible && finishGateY >= PLAYER_Y - 0.04f)

        if (reachedCollegeGate && !runReported) {
            runReported = true
            audioEngine.playVictory()
            val grade = computeGrade(newElapsed)
            val stars = computeStars(newElapsed, runCoins)
            val finalScore = score + 500 + stars * 150
            val summary = RunSummary(
                mode = state.mode,
                distanceMeters = Zone.TOTAL_JOURNEY_METERS.toInt(),
                score = finalScore,
                coinsCollected = runCoins,
                timeSeconds = newElapsed,
                animalsHonked = state.animalsHonked,
                obstaclesDodged = obstaclesDodged,
                thugsDodged = thugsDodged,
                revivesUsed = state.revivesUsed,
                closeCalls = closeCalls,
                livesLeft = lives,
                zoneReached = Zone.GYAN_GANGA_AVENUE,
                victory = true,
                grade = grade,
                stars = stars,
                isNewBest = finalScore > bestScoreSnapshot
            )
            repeat(48) {
                val colors = listOf(MangoYellow, CoralRush, TealPop, SkyAzure, SunsetOrange, GoldCoin)
                particles.add(
                    Particle(
                        x = Random.nextFloat(),
                        y = PLAYER_Y - 0.2f - Random.nextFloat() * 0.25f,
                        vx = (Random.nextFloat() - 0.5f) * 0.6f,
                        vy = -0.25f - Random.nextFloat() * 0.4f,
                        size = Random.nextFloat() * 10f + 7f,
                        color = colors[it % colors.size],
                        life = 2.6f,
                        maxLife = 2.6f,
                        isSquare = true,
                        rotation = Random.nextFloat() * 360f
                    )
                )
            }
            onRunFinished(summary)
            state = state.copy(
                phase = GamePhase.VICTORY,
                distanceMeters = Zone.TOTAL_JOURNEY_METERS,
                score = finalScore,
                runCoins = runCoins,
                elapsedTime = newElapsed,
                finishGateY = finishGateY,
                finishGateVisible = true,
                entities = emptyList(),
                props = props,
                particles = particles,
                callouts = updateCallouts(callouts, dt),
                hornWaves = hornWaves,
                animTime = nextAnimTime,
                closeCalls = closeCalls,
                runSummary = summary
            )
            return
        }

        if (crashed) {
            // Defer recording run summary until player declines revival!
            val summary = RunSummary(
                mode = state.mode,
                distanceMeters = newDistance.toInt(),
                score = score,
                coinsCollected = runCoins,
                timeSeconds = newElapsed,
                animalsHonked = state.animalsHonked,
                obstaclesDodged = obstaclesDodged,
                thugsDodged = thugsDodged,
                revivesUsed = state.revivesUsed,
                closeCalls = closeCalls,
                livesLeft = 0,
                zoneReached = newZone,
                victory = false,
                grade = if (newDistance > 1500f) "Almost There" else "Detour!",
                stars = 0,
                isNewBest = score > bestScoreSnapshot,
                crashReason = crashReason
            )
            state = state.copy(
                phase = GamePhase.CRASHED,
                score = score,
                runCoins = runCoins,
                elapsedTime = newElapsed,
                distanceMeters = newDistance,
                screenShake = screenShake,
                hitFlashAlpha = hitFlashAlpha,
                crashReason = crashReason,
                lives = 0,
                canRevive = true,
                particles = updateParticles(particles, dt),
                callouts = updateCallouts(callouts, dt),
                animTime = nextAnimTime,
                closeCalls = closeCalls,
                runSummary = summary
            )
            return
        }

        state = state.copy(
            phase = GamePhase.RUNNING,
            distanceMeters = newDistance,
            roadScroll = (state.roadScroll + roadVelocity * dt) % 10f,
            speedKmh = speedKmh,
            speedFactor = speedFactor,
            elapsedTime = newElapsed,
            score = score,
            runCoins = runCoins,
            combo = combo,
            comboTimer = comboTimer,
            boostMeter = boostMeter,
            hornCooldown = hornCooldown,
            currentZone = newZone,
            zoneBannerTitle = if (bannerTimer > 0f) bannerTitle else null,
            zoneBannerTimer = bannerTimer,
            finishGateVisible = finishGateVisible,
            finishGateY = finishGateY,
            playerLanePos = newLanePos,
            playerTilt = newTilt,
            playerJumpHeight = jumpHeight,
            isJumping = isJumping,
            invulnerableFlashTimer = newInvulnFlash,
            screenShake = screenShake,
            hitFlashAlpha = hitFlashAlpha,
            nitroGlowAlpha = nitroGlowAlpha,
            powerUps = newPowerUps,
            policeChaser = updatedPolice,
            entities = updatedEntities,
            props = props,
            particles = updateParticles(particles, dt),
            callouts = updateCallouts(callouts, dt),
            hornWaves = hornWaves,
            obstaclesDodged = obstaclesDodged,
            thugsDodged = thugsDodged,
            closeCalls = closeCalls,
            lives = lives,
            animTime = nextAnimTime
        )
    }

    private fun spawnObstacleWave(zone: Zone, entities: MutableList<WorldEntity>, speedFactor: Float) {
        val availableLanes = mutableListOf(0, 1, 2).shuffled()
        val obstacleCount = when {
            zone == Zone.HOME_COLONY -> if (Random.nextFloat() < 0.35f) 2 else 1
            Random.nextFloat() < (0.48f + (speedFactor - 1f) * 0.2f) -> 2
            else -> 1
        }

        for (i in 0 until obstacleCount) {
            val lane = availableLanes[i]
            val kind = pickObstacleForZone(zone, alreadyUsedTwo = i == 1)
            val stagger = if (i == 1) -Random.nextFloat() * 0.10f else 0f
            val speedOffset = when (kind) {
                EntityKind.AUTO_RICKSHAW -> -0.09f
                EntityKind.CAR -> -0.06f
                EntityKind.CITY_BUS -> -0.14f
                EntityKind.THUG_SCOOTER -> 0.04f
                EntityKind.STRAY_COW -> -0.22f
                EntityKind.STRAY_DOG -> -0.14f
                EntityKind.POLICE_BARRICADE, EntityKind.POTHOLE -> 0f
                else -> 0f
            }
            entities.add(
                WorldEntity(
                    id = nextEntityId++,
                    kind = kind,
                    lane = lane.toFloat(),
                    targetLane = lane.toFloat(),
                    y = -0.20f + stagger,
                    speedOffset = speedOffset,
                    variant = Random.nextInt(3),
                    phase = Random.nextFloat() * 6f
                )
            )
        }

        if (Random.nextFloat() < 0.26f) {
            val safeLane = availableLanes.last()
            entities.add(
                WorldEntity(
                    id = nextEntityId++,
                    kind = EntityKind.SPEED_PAD,
                    lane = safeLane.toFloat(),
                    targetLane = safeLane.toFloat(),
                    y = -0.18f,
                    speedOffset = 0f
                )
            )
        }
    }

    private fun pickObstacleForZone(zone: Zone, alreadyUsedTwo: Boolean): EntityKind {
        val r = Random.nextFloat()
        return when (zone) {
            Zone.HOME_COLONY -> when {
                r < 0.28f -> EntityKind.STRAY_DOG
                r < 0.50f -> EntityKind.AUTO_RICKSHAW
                r < 0.68f -> EntityKind.POTHOLE
                r < 0.85f -> EntityKind.CAR
                else -> EntityKind.STRAY_COW
            }
            Zone.BAZAAR_TRAFFIC -> when {
                r < 0.26f -> EntityKind.AUTO_RICKSHAW
                r < 0.48f -> EntityKind.CAR
                r < 0.64f -> EntityKind.THUG_SCOOTER
                r < 0.78f && !alreadyUsedTwo -> EntityKind.CITY_BUS
                r < 0.90f -> EntityKind.POTHOLE
                else -> EntityKind.STRAY_COW
            }
            Zone.POLICE_CHECKPOST -> when {
                r < 0.28f -> EntityKind.POLICE_BARRICADE
                r < 0.48f -> EntityKind.CAR
                r < 0.64f -> EntityKind.THUG_SCOOTER
                r < 0.80f && !alreadyUsedTwo -> EntityKind.CITY_BUS
                r < 0.91f -> EntityKind.AUTO_RICKSHAW
                else -> EntityKind.POTHOLE
            }
            Zone.GYAN_GANGA_AVENUE -> when {
                r < 0.24f -> EntityKind.STRAY_COW
                r < 0.44f -> EntityKind.THUG_SCOOTER
                r < 0.62f -> EntityKind.CAR
                r < 0.77f -> EntityKind.POLICE_BARRICADE
                r < 0.90f -> EntityKind.STRAY_DOG
                else -> EntityKind.AUTO_RICKSHAW
            }
        }
    }

    private fun spawnCoinPattern(entities: MutableList<WorldEntity>) {
        val lane = Random.nextInt(3).toFloat()
        val count = Random.nextInt(3, 6)
        for (i in 0 until count) {
            entities.add(
                WorldEntity(
                    id = nextEntityId++,
                    kind = EntityKind.COIN,
                    lane = lane,
                    targetLane = lane,
                    y = -0.14f - i * 0.068f,
                    speedOffset = 0f,
                    phase = i * 0.5f
                )
            )
        }
        if (Random.nextFloat() < 0.42f) {
            entities.add(
                WorldEntity(
                    id = nextEntityId++,
                    kind = EntityKind.TEXTBOOK,
                    lane = lane,
                    targetLane = lane,
                    y = -0.14f - count * 0.072f,
                    speedOffset = 0f
                )
            )
        }
    }

    private fun spawnPowerUp(entities: MutableList<WorldEntity>, zone: Zone) {
        val lane = Random.nextInt(3).toFloat()
        val kind = when {
            zone == Zone.POLICE_CHECKPOST && Random.nextFloat() < 0.30f -> EntityKind.WHISTLE_JAMMER
            else -> when (Random.nextInt(6)) {
                0, 1 -> EntityKind.NITRO_CAN
                2 -> EntityKind.MASALA_CHAI
                3 -> EntityKind.HELMET_SHIELD
                4 -> EntityKind.MAGNET
                else -> EntityKind.TURBO_ROCKET
            }
        }
        entities.add(
            WorldEntity(
                id = nextEntityId++,
                kind = kind,
                lane = lane,
                targetLane = lane,
                y = -0.22f,
                speedOffset = 0f
            )
        )
    }

    private fun updatePoliceChaser(
        current: PoliceChaser,
        zone: Zone,
        playerLanePos: Float,
        powerUps: ActivePowerUps,
        dt: Float
    ): PoliceChaser {
        val shouldChase = (zone == Zone.POLICE_CHECKPOST || zone == Zone.GYAN_GANGA_AVENUE) &&
            powerUps.whistleTimer <= 0f && !powerUps.isInvincible

        val targetY = if (shouldChase) 0.93f else 1.22f
        val newY = current.y + (targetY - current.y) * (dt * 1.8f).coerceAtMost(1f)
        val newLane = current.lane + (playerLanePos - current.lane) * (dt * 2.1f).coerceAtMost(1f)
        return PoliceChaser(
            active = newY < 1.18f,
            lane = newLane,
            y = newY,
            flashPhase = current.flashPhase + dt * 9f,
            calmTimer = powerUps.whistleTimer
        )
    }

    private fun createProp(side: Int, y: Float): RoadsideProp {
        return RoadsideProp(
            id = nextPropId++,
            side = side,
            y = y,
            kind = Random.nextInt(6),
            colorIdx = Random.nextInt(4)
        )
    }

    private fun addCallout(text: String, x: Float, y: Float, color: Color, scale: Float = 1f) {
        val updated = state.callouts + FloatingCallout(
            id = nextCalloutId++,
            text = text,
            x = x,
            y = y,
            color = color,
            life = 0.85f,
            maxLife = 0.85f,
            scale = scale
        )
        state = state.copy(callouts = updated)
    }

    private fun emitBurst(x: Float, y: Float, color: Color, count: Int, speed: Float) {
        state = state.copy(particles = state.particles + makeBurst(x, y, color, count, speed))
    }

    private fun makeBurst(x: Float, y: Float, color: Color, count: Int, speed: Float): List<Particle> {
        return List(count) { i ->
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + Random.nextFloat() * 0.4f
            val spd = speed * (0.5f + Random.nextFloat() * 0.7f)
            Particle(
                x = x,
                y = y,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                size = Random.nextFloat() * 7f + 4f,
                color = color,
                life = 0.45f,
                maxLife = 0.45f
            )
        }
    }

    private fun updateParticles(list: List<Particle>, dt: Float): List<Particle> {
        return list.mapNotNull { pt ->
            val nl = pt.life - dt
            if (nl <= 0f) null
            else pt.copy(
                x = pt.x + pt.vx * dt,
                y = pt.y + pt.vy * dt + (if (pt.isSquare) dt * 0.14f else 0f),
                vy = pt.vy + (if (pt.isSquare) dt * 0.35f else 0f),
                life = nl,
                rotation = pt.rotation + if (pt.isSquare) dt * 220f else 0f
            )
        }
    }

    private fun updateCallouts(list: List<FloatingCallout>, dt: Float): List<FloatingCallout> {
        return list.mapNotNull { c ->
            val nl = c.life - dt
            if (nl <= 0f) null
            else c.copy(y = c.y - dt * 0.08f, life = nl)
        }
    }

    private fun computeGrade(timeSeconds: Float): String = when {
        timeSeconds <= 66f -> "A+ Early Bird"
        timeSeconds <= 78f -> "A On Time"
        timeSeconds <= 92f -> "B Just Made It"
        else -> "C Late Bell"
    }

    private fun computeStars(timeSeconds: Float, coins: Int): Int = when {
        timeSeconds <= 68f && coins >= 120 -> 3
        timeSeconds <= 82f || coins >= 80 -> 2
        else -> 1
    }

    private fun crashLabelFor(kind: EntityKind): String = when (kind) {
        EntityKind.AUTO_RICKSHAW -> "Bumped a zooming Auto-Rickshaw!"
        EntityKind.CAR -> "Stuck in a Traffic Jam!"
        EntityKind.CITY_BUS -> "Cut off by the College Route Bus!"
        EntityKind.STRAY_COW -> "Startled a chill Stray Cow! Try the HORN!"
        EntityKind.STRAY_DOG -> "Tripped over a Stray Pup! HOP or HONK!"
        EntityKind.POLICE_BARRICADE -> "Hit a Police Barricade! Try jumping!"
        EntityKind.THUG_SCOOTER -> "Swiped by a cheeky Street Thug!"
        EntityKind.POTHOLE -> "Splashed into a giant Pothole! HOP next time!"
        else -> "Wiped out on the way to class!"
    }

    fun laneToScreenX(lanePos: Float): Float {
        val roadWidth = ROAD_RIGHT_FRACTION - ROAD_LEFT_FRACTION
        val laneWidth = roadWidth / 3f
        return ROAD_LEFT_FRACTION + laneWidth * (lanePos + 0.5f)
    }
}
