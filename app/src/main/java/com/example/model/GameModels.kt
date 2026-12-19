package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppScreen {
    HOME,
    GAME,
    GARAGE,
    ROUTE_MAP
}

enum class GameMode {
    STORY_TO_COLLEGE,
    ENDLESS_RUSH
}

enum class GamePhase {
    COUNTDOWN,
    RUNNING,
    PAUSED,
    CRASHED,
    VICTORY
}

enum class Zone(
    val index: Int,
    val title: String,
    val shortTitle: String,
    val startMeters: Float,
    val endMeters: Float,
    val roadColor: Color,
    val shoulderColor: Color,
    val grassColor: Color,
    val grassAccent: Color,
    val tip: String,
    val hazardSummary: String,
    val mapXFraction: Float,
    val mapYFraction: Float
) {
    HOME_COLONY(
        index = 0,
        title = "Home Colony",
        shortTitle = "Home",
        startMeters = 0f,
        endMeters = 600f,
        roadColor = Color(0xFF454961),
        shoulderColor = Color(0xFFFFD166),
        grassColor = Color(0xFF70E000),
        grassAccent = Color(0xFF4CAF50),
        tip = "Grab Masala Chai early and tap HORN to shoo stray pups out of your lane!",
        hazardSummary = "Stray dogs, parked autos & morning potholes",
        mapXFraction = 0.25f,
        mapYFraction = 0.87f
    ),
    BAZAAR_TRAFFIC(
        index = 1,
        title = "Bazaar Crossing",
        shortTitle = "Bazaar",
        startMeters = 600f,
        endMeters = 1200f,
        roadColor = Color(0xFF3E4157),
        shoulderColor = Color(0xFFFF9F1C),
        grassColor = Color(0xFF8AC926),
        grassAccent = Color(0xFF55A630),
        tip = "Auto-rickshaws love weaving! Look two lanes ahead and bunny-hop puddles.",
        hazardSummary = "Traffic jams, auto-rickshaws & cheeky street thugs",
        mapXFraction = 0.34f,
        mapYFraction = 0.65f
    ),
    POLICE_CHECKPOST(
        index = 2,
        title = "Police Checkpost",
        shortTitle = "Checkpost",
        startMeters = 1200f,
        endMeters = 1800f,
        roadColor = Color(0xFF36394D),
        shoulderColor = Color(0xFFFF595E),
        grassColor = Color(0xFF52B788),
        grassAccent = Color(0xFF2D6A4F),
        tip = "Watch the red & blue patrol bike! Collect the Whistle Jammer or Helmet Shield.",
        hazardSummary = "Police barricades, chasing patrol bike & city buses",
        mapXFraction = 0.69f,
        mapYFraction = 0.48f
    ),
    GYAN_GANGA_AVENUE(
        index = 3,
        title = "Gyan Ganga College of Excellence",
        shortTitle = "Campus",
        startMeters = 1800f,
        endMeters = 2400f,
        roadColor = Color(0xFF3D405B),
        shoulderColor = Color(0xFF06D6A0),
        grassColor = Color(0xFF66D17A),
        grassAccent = Color(0xFF2B9348),
        tip = "Final sprint! Chain Turbo Rockets & golden textbooks for an A+ Early Bird stamp.",
        hazardSummary = "Stray cows, fast thugs & final rush traffic",
        mapXFraction = 0.56f,
        mapYFraction = 0.21f
    );

    companion object {
        const val TOTAL_JOURNEY_METERS = 2400f

        fun forDistance(meters: Float): Zone {
            val wrapped = meters.coerceAtLeast(0f) % TOTAL_JOURNEY_METERS
            return when {
                wrapped < 600f -> HOME_COLONY
                wrapped < 1200f -> BAZAAR_TRAFFIC
                wrapped < 1800f -> POLICE_CHECKPOST
                else -> GYAN_GANGA_AVENUE
            }
        }
    }
}

enum class CustomizationCategory(val label: String) {
    RIDER("Rider"),
    HELMET("Helmet"),
    OUTFIT("Outfit"),
    BAG("Bag"),
    BIKE("Bike"),
    PAINT("Paint"),
    HORN("Horn")
}

data class CustomOption(
    val id: String,
    val label: String,
    val category: CustomizationCategory,
    val cost: Int,
    val color: Color,
    val secondaryColor: Color = Color.White,
    val badge: String = ""
)

object CustomizationCatalog {
    val riders = listOf(
        CustomOption("rider_alex", "Aarav", CustomizationCategory.RIDER, 0, Color(0xFFD99B6B), Color(0xFF1E1B2E), "Sporty"),
        CustomOption("rider_priya", "Priya", CustomizationCategory.RIDER, 0, Color(0xFFE0A77C), Color(0xFF2D1B2E), "Hoodie"),
        CustomOption("rider_rohan", "Rohan", CustomizationCategory.RIDER, 120, Color(0xFFC88759), Color(0xFF2B2D42), "Varsity"),
        CustomOption("rider_ananya", "Ananya", CustomizationCategory.RIDER, 180, Color(0xFFE4B089), Color(0xFF5A189A), "Fest Star")
    )

    val helmets = listOf(
        CustomOption("helmet_red", "Classic Red", CustomizationCategory.HELMET, 0, Color(0xFFFF4D6D), Color(0xFFFFFFFF), "Safe"),
        CustomOption("helmet_teal", "Teal Visor", CustomizationCategory.HELMET, 0, Color(0xFF06D6A0), Color(0xFF1E1B2E), "Cool"),
        CustomOption("helmet_neon", "Neon Racer", CustomizationCategory.HELMET, 150, Color(0xFF38BDF8), Color(0xFFFFD60A), "Pro"),
        CustomOption("helmet_grad", "Grad Cap", CustomizationCategory.HELMET, 260, Color(0xFF2B2D42), Color(0xFFFFB703), "Topper"),
        CustomOption("helmet_crown", "Fest Crown", CustomizationCategory.HELMET, 400, Color(0xFFFFD60A), Color(0xFFFF4D6D), "Legend")
    )

    val outfits = listOf(
        CustomOption("outfit_coral", "Coral Rush", CustomizationCategory.OUTFIT, 0, Color(0xFFFF4D6D)),
        CustomOption("outfit_teal", "Teal Pop", CustomizationCategory.OUTFIT, 0, Color(0xFF06D6A0)),
        CustomOption("outfit_mango", "Mango Gold", CustomizationCategory.OUTFIT, 80, Color(0xFFFFB703)),
        CustomOption("outfit_cobalt", "Royal Blue", CustomizationCategory.OUTFIT, 100, Color(0xFF2563EB)),
        CustomOption("outfit_berry", "Berry Fizz", CustomizationCategory.OUTFIT, 140, Color(0xFFA855F7)),
        CustomOption("outfit_mint", "Varsity Ink", CustomizationCategory.OUTFIT, 160, Color(0xFF2B2D42), Color(0xFFFFB703))
    )

    val bags = listOf(
        CustomOption("bag_canvas", "Canvas Pack", CustomizationCategory.BAG, 0, Color(0xFFFFB703), Color(0xFF1E1B2E)),
        CustomOption("bag_laptop", "Coder Pack", CustomizationCategory.BAG, 90, Color(0xFF38BDF8), Color(0xFF1E1B2E)),
        CustomOption("bag_guitar", "Guitar Case", CustomizationCategory.BAG, 220, Color(0xFF9C5221), Color(0xFFFFD60A)),
        CustomOption("bag_jet", "Mini Rocket", CustomizationCategory.BAG, 350, Color(0xFFFF4D6D), Color(0xFF00E5FF))
    )

    val bikes = listOf(
        CustomOption("bike_commuter", "Street 110", CustomizationCategory.BIKE, 0, Color(0xFFFF7A00), badge = "Balanced"),
        CustomOption("bike_racer", "Apex GT", CustomizationCategory.BIKE, 180, Color(0xFFFF4D6D), badge = "Sleek"),
        CustomOption("bike_ev", "Volt Zap", CustomizationCategory.BIKE, 260, Color(0xFF06D6A0), badge = "Futuristic"),
        CustomOption("bike_cafe", "Cafe Retro", CustomizationCategory.BIKE, 320, Color(0xFF2563EB), badge = "Classic")
    )

    val paints = listOf(
        CustomOption("paint_orange", "Flame Orange", CustomizationCategory.PAINT, 0, Color(0xFFFF7A00), Color(0xFFFFD60A)),
        CustomOption("paint_red", "Chilli Red", CustomizationCategory.PAINT, 0, Color(0xFFFF2E4C), Color(0xFFFFFFFF)),
        CustomOption("paint_teal", "Aqua Mint", CustomizationCategory.PAINT, 80, Color(0xFF06D6A0), Color(0xFF1E1B2E)),
        CustomOption("paint_blue", "Sky Cobalt", CustomizationCategory.PAINT, 110, Color(0xFF2563EB), Color(0xFF38BDF8)),
        CustomOption("paint_purple", "Grape Neon", CustomizationCategory.PAINT, 150, Color(0xFF9333EA), Color(0xFFFFD60A)),
        CustomOption("paint_gold", "Golden Star", CustomizationCategory.PAINT, 280, Color(0xFFFFB703), Color(0xFF2B2D42))
    )

    val horns = listOf(
        CustomOption("horn_peep", "Classic Peep", CustomizationCategory.HORN, 0, Color(0xFFFFD60A), badge = "Bright"),
        CustomOption("horn_truck", "Desi Double", CustomizationCategory.HORN, 120, Color(0xFFFF7A00), badge = "Loud"),
        CustomOption("horn_melody", "Musical Ding", CustomizationCategory.HORN, 200, Color(0xFF38BDF8), badge = "Funky")
    )

    fun optionsFor(category: CustomizationCategory): List<CustomOption> = when (category) {
        CustomizationCategory.RIDER -> riders
        CustomizationCategory.HELMET -> helmets
        CustomizationCategory.OUTFIT -> outfits
        CustomizationCategory.BAG -> bags
        CustomizationCategory.BIKE -> bikes
        CustomizationCategory.PAINT -> paints
        CustomizationCategory.HORN -> horns
    }

    val freeStarterIds: Set<String> = (riders + helmets + outfits + bags + bikes + paints + horns)
        .filter { it.cost == 0 }
        .map { it.id }
        .toSet()

    fun find(category: CustomizationCategory, id: String): CustomOption =
        optionsFor(category).firstOrNull { it.id == id } ?: optionsFor(category).first()
}

data class RiderLoadout(
    val riderId: String = "rider_alex",
    val helmetId: String = "helmet_teal",
    val outfitId: String = "outfit_coral",
    val bagId: String = "bag_canvas",
    val bikeId: String = "bike_commuter",
    val paintId: String = "paint_orange",
    val hornId: String = "horn_peep"
) {
    fun idFor(category: CustomizationCategory): String = when (category) {
        CustomizationCategory.RIDER -> riderId
        CustomizationCategory.HELMET -> helmetId
        CustomizationCategory.OUTFIT -> outfitId
        CustomizationCategory.BAG -> bagId
        CustomizationCategory.BIKE -> bikeId
        CustomizationCategory.PAINT -> paintId
        CustomizationCategory.HORN -> hornId
    }

    fun withOption(category: CustomizationCategory, id: String): RiderLoadout = when (category) {
        CustomizationCategory.RIDER -> copy(riderId = id)
        CustomizationCategory.HELMET -> copy(helmetId = id)
        CustomizationCategory.OUTFIT -> copy(outfitId = id)
        CustomizationCategory.BAG -> copy(bagId = id)
        CustomizationCategory.BIKE -> copy(bikeId = id)
        CustomizationCategory.PAINT -> copy(paintId = id)
        CustomizationCategory.HORN -> copy(hornId = id)
    }
}

data class PaymentLedgerEntry(
    val id: String,
    val timestampLabel: String,
    val packLabel: String,
    val keysAdded: Int,
    val grossAmountInr: Double,
    val taxableBaseInr: Double,
    val gstInr: Double,
    val gatewayFeeInr: Double,
    val netPayoutInr: Double,
    val utrRef: String,
    val status: String
)

data class TaxBreakdown(
    val grossAmountInr: Double,
    val taxableBaseInr: Double,
    val cgstInr: Double,
    val sgstInr: Double,
    val totalGstInr: Double,
    val gatewayFeeInr: Double,
    val netPayoutInr: Double
) {
    companion object {
        private fun round2(v: Double): Double = kotlin.math.round(v * 100.0) / 100.0

        /**
         * Illustrative GST-inclusive breakdown (18% GST = 9% CGST + 9% SGST)
         * plus an estimated 2% payment gateway processing fee.
         */
        fun forGrossAmount(grossInr: Double, gstRate: Double = 0.18, feeRate: Double = 0.02): TaxBreakdown {
            val base = round2(grossInr / (1.0 + gstRate))
            val totalGst = round2(grossInr - base)
            val cgst = round2(totalGst / 2.0)
            val sgst = round2(totalGst - cgst)
            val fee = round2(grossInr * feeRate)
            val net = round2((base - fee).coerceAtLeast(0.0))
            return TaxBreakdown(
                grossAmountInr = round2(grossInr),
                taxableBaseInr = base,
                cgstInr = cgst,
                sgstInr = sgst,
                totalGstInr = totalGst,
                gatewayFeeInr = fee,
                netPayoutInr = net
            )
        }
    }
}

data class PlayerProgress(
    val coins: Int = 120,
    val revivalKeys: Int = 2,
    val bestScore: Int = 0,
    val bestTimeSeconds: Float = 0f,
    val highestZoneReached: Int = 0,
    val completedJourneys: Int = 0,
    val bestStars: Int = 0,
    val unlockedIds: Set<String> = CustomizationCatalog.freeStarterIds,
    val loadout: RiderLoadout = RiderLoadout(),
    val soundEnabled: Boolean = true,
    val paymentLedger: List<PaymentLedgerEntry> = emptyList()
)

enum class EntityKind(
    val isObstacle: Boolean,
    val isCollectible: Boolean,
    val isJumpable: Boolean,
    val isScaredByHorn: Boolean,
    val widthRatio: Float, // relative to lane width
    val heightPxRef: Float // normalized height in world units (screen height = 1f)
) {
    // Obstacles
    AUTO_RICKSHAW(true, false, false, false, 0.72f, 0.115f),
    CAR(true, false, false, false, 0.74f, 0.135f),
    CITY_BUS(true, false, false, false, 0.80f, 0.21f),
    STRAY_COW(true, false, false, true, 0.66f, 0.088f),
    STRAY_DOG(true, false, true, true, 0.46f, 0.068f),
    POLICE_BARRICADE(true, false, true, false, 0.82f, 0.062f),
    THUG_SCOOTER(true, false, false, false, 0.56f, 0.105f),
    POTHOLE(true, false, true, false, 0.64f, 0.056f),
    SPEED_PAD(false, false, false, false, 0.72f, 0.09f),

    // Collectibles & Power-Ups
    COIN(false, true, false, false, 0.36f, 0.044f),
    TEXTBOOK(false, true, false, false, 0.44f, 0.052f),
    MASALA_CHAI(false, true, false, false, 0.44f, 0.058f),
    NITRO_CAN(false, true, false, false, 0.46f, 0.064f),
    HELMET_SHIELD(false, true, false, false, 0.46f, 0.058f),
    MAGNET(false, true, false, false, 0.46f, 0.058f),
    TURBO_ROCKET(false, true, false, false, 0.46f, 0.064f),
    WHISTLE_JAMMER(false, true, false, false, 0.46f, 0.058f)
}

data class WorldEntity(
    val id: Long,
    val kind: EntityKind,
    val lane: Float, // 0f, 1f, 2f (smoothly interpolated when moving/scared)
    val targetLane: Float,
    val y: Float, // normalized screen Y: -0.25f (above top) to 1.25f (below bottom)
    val speedOffset: Float, // relative downward speed tweak
    val variant: Int = 0,
    val phase: Float = 0f,
    val scared: Boolean = false,
    val knockedAway: Boolean = false,
    val knockVx: Float = 0f,
    val knockVy: Float = 0f,
    val dodgedScored: Boolean = false,
    val nearMissScored: Boolean = false,
    val collected: Boolean = false
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val isSquare: Boolean = false,
    val rotation: Float = 0f
)

data class FloatingCallout(
    val id: Long,
    val text: String,
    val x: Float, // normalized 0..1
    val y: Float, // normalized 0..1
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val scale: Float = 1f
)

data class HornWave(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val color: Color,
    val alpha: Float
)

data class PoliceChaser(
    val active: Boolean = false,
    val lane: Float = 1f,
    val y: Float = 1.15f, // approaches from behind bottom edge to 0.90f
    val flashPhase: Float = 0f,
    val calmTimer: Float = 0f
)

data class RoadsideProp(
    val id: Long,
    val side: Int, // -1 left, 1 right
    val y: Float,
    val kind: Int, // 0 tree, 1 house, 2 shop awning, 3 streetlamp, 4 tea stall, 5 fest pole
    val colorIdx: Int
)

data class RunSummary(
    val mode: GameMode,
    val distanceMeters: Int,
    val score: Int,
    val coinsCollected: Int,
    val timeSeconds: Float,
    val animalsHonked: Int,
    val obstaclesDodged: Int,
    val thugsDodged: Int,
    val revivesUsed: Int = 0,
    val closeCalls: Int = 0,
    val livesLeft: Int = 0,
    val zoneReached: Zone,
    val victory: Boolean,
    val grade: String,
    val stars: Int,
    val isNewBest: Boolean,
    val crashReason: String = ""
)

data class ActivePowerUps(
    val shieldActive: Boolean = false,
    val magnetTimer: Float = 0f,
    val turboTimer: Float = 0f,
    val nitroActive: Boolean = false,
    val whistleTimer: Float = 0f,
    val chaiSurgeTimer: Float = 0f
) {
    val isInvincible: Boolean get() = turboTimer > 0f || nitroActive
}

data class GameRenderState(
    val phase: GamePhase = GamePhase.COUNTDOWN,
    val mode: GameMode = GameMode.STORY_TO_COLLEGE,
    val countdownValue: Int = 3,
    val distanceMeters: Float = 0f,
    val roadScroll: Float = 0f,
    val speedKmh: Float = 42f,
    val speedFactor: Float = 1f, // normalized speed multiplier
    val elapsedTime: Float = 0f,
    val score: Int = 0,
    val runCoins: Int = 0,
    val combo: Int = 1,
    val comboTimer: Float = 0f,
    val boostMeter: Float = 0.25f, // 0..1
    val hornCooldown: Float = 0f, // 0 = ready
    val currentZone: Zone = Zone.HOME_COLONY,
    val zoneBannerTitle: String? = null,
    val zoneBannerTimer: Float = 0f,
    val finishGateY: Float = -0.6f,
    val finishGateVisible: Boolean = false,

    // Player physics
    val playerLane: Int = 1,
    val playerLanePos: Float = 1f, // smooth 0..2
    val playerTilt: Float = 0f, // degrees -18..18
    val playerJumpHeight: Float = 0f, // 0..1
    val isJumping: Boolean = false,
    val invulnerableFlashTimer: Float = 0f,
    val screenShake: Float = 0f,
    val hitFlashAlpha: Float = 0f,

    val powerUps: ActivePowerUps = ActivePowerUps(),
    val policeChaser: PoliceChaser = PoliceChaser(),
    val entities: List<WorldEntity> = emptyList(),
    val props: List<RoadsideProp> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val hornWaves: List<HornWave> = emptyList(),
    val animalsHonked: Int = 0,
    val obstaclesDodged: Int = 0,
    val thugsDodged: Int = 0,
    val closeCalls: Int = 0,
    val revivesUsed: Int = 0,
    val lives: Int = 4,
    val maxLives: Int = 4,
    val crashReason: String = "",
    val canRevive: Boolean = false,
    val nitroGlowAlpha: Float = 0f,
    val runSummary: RunSummary? = null,
    val animTime: Float = 0f
)
