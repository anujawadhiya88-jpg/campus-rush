package com.example.ui.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationCategory
import com.example.model.EntityKind
import com.example.model.RiderLoadout
import com.example.model.RoadsideProp
import com.example.model.WorldEntity
import com.example.model.Zone
import com.example.ui.theme.ChaiBrown
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.PoliceRed
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import kotlin.math.cos
import kotlin.math.sin

private val ShadowColor = Color(0x441E1B2E)

fun DrawScope.drawStudentOnBike(
    centerX: Float,
    centerY: Float,
    unitSize: Float,
    loadout: RiderLoadout,
    tiltDegrees: Float,
    jumpHeight: Float,
    animTime: Float,
    shieldActive: Boolean,
    magnetActive: Boolean,
    turboActive: Boolean,
    nitroActive: Boolean = false,
    alpha: Float = 1f
) {
    val paint = CustomizationCatalog.find(CustomizationCategory.PAINT, loadout.paintId)
    val outfit = CustomizationCatalog.find(CustomizationCategory.OUTFIT, loadout.outfitId)
    val helmet = CustomizationCatalog.find(CustomizationCategory.HELMET, loadout.helmetId)
    val bag = CustomizationCatalog.find(CustomizationCategory.BAG, loadout.bagId)
    val rider = CustomizationCatalog.find(CustomizationCategory.RIDER, loadout.riderId)

    val outline = Stroke(width = (unitSize * 0.065f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
    val jumpScale = 1f + jumpHeight * 0.28f
    val shadowScale = (1f - jumpHeight * 0.35f).coerceAtLeast(0.45f)

    // Ground shadow
    drawOval(
        color = ShadowColor,
        topLeft = Offset(
            centerX - unitSize * 0.44f * shadowScale,
            centerY - unitSize * 0.12f + jumpHeight * unitSize * 0.25f
        ),
        size = Size(unitSize * 0.88f * shadowScale, unitSize * 1.15f * shadowScale)
    )

    translate(left = centerX, top = centerY - jumpHeight * unitSize * 0.65f) {
        rotate(degrees = tiltDegrees, pivot = Offset.Zero) {
            scale(scale = jumpScale, pivot = Offset.Zero) {
                // Turbo / Nitro plasma exhaust flames behind bike
                if (nitroActive) {
                    val flicker = 0.90f + sin(animTime * 54f) * 0.24f
                    // Twin electric cyan plasma jets!
                    listOf(-unitSize * 0.18f, unitSize * 0.18f).forEach { jx ->
                        val outerJet = Path().apply {
                            moveTo(jx - unitSize * 0.14f, unitSize * 0.58f)
                            lineTo(jx, unitSize * (1.58f * flicker))
                            lineTo(jx + unitSize * 0.14f, unitSize * 0.58f)
                            close()
                        }
                        drawPath(outerJet, color = ShieldCyan.copy(alpha = alpha * 0.95f))
                        val coreJet = Path().apply {
                            moveTo(jx - unitSize * 0.07f, unitSize * 0.58f)
                            lineTo(jx, unitSize * (1.26f * flicker))
                            lineTo(jx + unitSize * 0.07f, unitSize * 0.58f)
                            close()
                        }
                        drawPath(coreJet, color = Color.White.copy(alpha = alpha))
                    }
                    // Speed shockwave aura around bike nose
                    drawArc(
                        color = ShieldCyan.copy(alpha = 0.72f),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(-unitSize * 0.70f, -unitSize * 0.90f),
                        size = Size(unitSize * 1.40f, unitSize * 0.90f),
                        style = Stroke(width = unitSize * 0.09f, cap = StrokeCap.Round)
                    )
                } else if (turboActive) {
                    val flicker = 0.85f + sin(animTime * 42f) * 0.22f
                    val flamePath = Path().apply {
                        moveTo(-unitSize * 0.20f, unitSize * 0.60f)
                        lineTo(0f, unitSize * (1.28f * flicker))
                        lineTo(unitSize * 0.20f, unitSize * 0.60f)
                        close()
                    }
                    drawPath(flamePath, color = SunsetOrange.copy(alpha = alpha))
                    val innerFlame = Path().apply {
                        moveTo(-unitSize * 0.11f, unitSize * 0.60f)
                        lineTo(0f, unitSize * (1.02f * flicker))
                        lineTo(unitSize * 0.11f, unitSize * 0.60f)
                        close()
                    }
                    drawPath(innerFlame, color = GoldCoin.copy(alpha = alpha))
                }

                // Rear & Front Tires
                val tireW = if (loadout.bikeId == "bike_racer") unitSize * 0.28f else unitSize * 0.22f
                drawRoundRect(
                    color = Color(0xFF1F2433).copy(alpha = alpha),
                    topLeft = Offset(-tireW / 2f, -unitSize * 0.72f),
                    size = Size(tireW, unitSize * 0.44f),
                    cornerRadius = CornerRadius(unitSize * 0.10f)
                )
                drawRoundRect(
                    color = Color(0xFF1F2433).copy(alpha = alpha),
                    topLeft = Offset(-tireW / 2f, unitSize * 0.30f),
                    size = Size(tireW, unitSize * 0.42f),
                    cornerRadius = CornerRadius(unitSize * 0.10f)
                )

                // Exhaust pipes
                drawRoundRect(
                    color = Color(0xFFCBD5E1).copy(alpha = alpha),
                    topLeft = Offset(unitSize * 0.20f, unitSize * 0.18f),
                    size = Size(unitSize * 0.10f, unitSize * 0.46f),
                    cornerRadius = CornerRadius(unitSize * 0.05f)
                )
                drawRoundRect(
                    color = ComicInk.copy(alpha = alpha),
                    topLeft = Offset(unitSize * 0.20f, unitSize * 0.18f),
                    size = Size(unitSize * 0.10f, unitSize * 0.46f),
                    cornerRadius = CornerRadius(unitSize * 0.05f),
                    style = outline
                )

                // Bike Body silhouette varies by Bike Model!
                val bodyW = when (loadout.bikeId) {
                    "bike_racer" -> unitSize * 0.56f
                    "bike_ev" -> unitSize * 0.52f
                    "bike_cafe" -> unitSize * 0.48f
                    else -> unitSize * 0.46f
                }
                val bodyTop = -unitSize * 0.56f
                val bodyH = unitSize * 1.12f

                // Bike fairing / tank
                drawRoundRect(
                    color = paint.color.copy(alpha = alpha),
                    topLeft = Offset(-bodyW / 2f, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(
                        if (loadout.bikeId == "bike_ev") unitSize * 0.28f else unitSize * 0.18f
                    )
                )
                // Racing stripe decal
                drawRoundRect(
                    color = paint.secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(-bodyW * 0.12f, bodyTop + unitSize * 0.04f),
                    size = Size(bodyW * 0.24f, bodyH * 0.86f),
                    cornerRadius = CornerRadius(unitSize * 0.06f)
                )
                drawRoundRect(
                    color = ComicInk.copy(alpha = alpha),
                    topLeft = Offset(-bodyW / 2f, bodyTop),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(
                        if (loadout.bikeId == "bike_ev") unitSize * 0.28f else unitSize * 0.18f
                    ),
                    style = outline
                )

                // Headlight cone glow
                val beamPath = Path().apply {
                    moveTo(-unitSize * 0.15f, -unitSize * 0.62f)
                    lineTo(-unitSize * 0.55f, -unitSize * 1.65f)
                    lineTo(unitSize * 0.55f, -unitSize * 1.65f)
                    lineTo(unitSize * 0.15f, -unitSize * 0.62f)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x00FFF3B0), Color(0x55FFF3B0)),
                        startY = -unitSize * 1.65f,
                        endY = -unitSize * 0.62f
                    )
                )

                // Headlight lens
                drawOval(
                    color = Color(0xFFFFF8C5).copy(alpha = alpha),
                    topLeft = Offset(-unitSize * 0.16f, -unitSize * 0.64f),
                    size = Size(unitSize * 0.32f, unitSize * 0.18f)
                )
                drawOval(
                    color = ComicInk.copy(alpha = alpha),
                    topLeft = Offset(-unitSize * 0.16f, -unitSize * 0.64f),
                    size = Size(unitSize * 0.32f, unitSize * 0.18f),
                    style = outline
                )

                // Handlebars & Mirrors
                drawLine(
                    color = ComicInk.copy(alpha = alpha),
                    start = Offset(-unitSize * 0.50f, -unitSize * 0.36f),
                    end = Offset(unitSize * 0.50f, -unitSize * 0.36f),
                    strokeWidth = unitSize * 0.10f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFF94A3B8).copy(alpha = alpha),
                    radius = unitSize * 0.08f,
                    center = Offset(-unitSize * 0.52f, -unitSize * 0.42f)
                )
                drawCircle(
                    color = Color(0xFF94A3B8).copy(alpha = alpha),
                    radius = unitSize * 0.08f,
                    center = Offset(unitSize * 0.52f, -unitSize * 0.42f)
                )

                // Flowing scarf / hair flutter
                val flutter = sin(animTime * 16f) * unitSize * 0.10f
                val scarfPath = Path().apply {
                    moveTo(-unitSize * 0.08f, -unitSize * 0.05f)
                    quadraticTo(-unitSize * 0.25f + flutter, unitSize * 0.25f, -unitSize * 0.12f - flutter, unitSize * 0.52f)
                    lineTo(unitSize * 0.08f - flutter * 0.6f, unitSize * 0.48f)
                    quadraticTo(-unitSize * 0.02f + flutter, unitSize * 0.22f, unitSize * 0.08f, -unitSize * 0.05f)
                    close()
                }
                drawPath(scarfPath, color = outfit.color.copy(alpha = alpha * 0.92f))

                // Student Arms reaching handlebars
                drawLine(
                    color = outfit.color.copy(alpha = alpha),
                    start = Offset(-unitSize * 0.28f, -unitSize * 0.02f),
                    end = Offset(-unitSize * 0.38f, -unitSize * 0.34f),
                    strokeWidth = unitSize * 0.17f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = outfit.color.copy(alpha = alpha),
                    start = Offset(unitSize * 0.28f, -unitSize * 0.02f),
                    end = Offset(unitSize * 0.38f, -unitSize * 0.34f),
                    strokeWidth = unitSize * 0.17f,
                    cap = StrokeCap.Round
                )
                // Hands
                drawCircle(rider.color.copy(alpha = alpha), unitSize * 0.08f, Offset(-unitSize * 0.38f, -unitSize * 0.35f))
                drawCircle(rider.color.copy(alpha = alpha), unitSize * 0.08f, Offset(unitSize * 0.38f, -unitSize * 0.35f))

                // Student Torso / Jacket
                drawRoundRect(
                    color = outfit.color.copy(alpha = alpha),
                    topLeft = Offset(-unitSize * 0.32f, -unitSize * 0.14f),
                    size = Size(unitSize * 0.64f, unitSize * 0.46f),
                    cornerRadius = CornerRadius(unitSize * 0.22f)
                )
                drawRoundRect(
                    color = ComicInk.copy(alpha = alpha),
                    topLeft = Offset(-unitSize * 0.32f, -unitSize * 0.14f),
                    size = Size(unitSize * 0.64f, unitSize * 0.46f),
                    cornerRadius = CornerRadius(unitSize * 0.22f),
                    style = outline
                )

                // Backpack (Guitar Case, Rocket Pack, Laptop Pack, Canvas Bag)
                when (loadout.bagId) {
                    "bag_guitar" -> {
                        rotate(degrees = -14f, pivot = Offset(0f, unitSize * 0.15f)) {
                            drawRoundRect(
                                color = bag.color.copy(alpha = alpha),
                                topLeft = Offset(-unitSize * 0.14f, -unitSize * 0.02f),
                                size = Size(unitSize * 0.28f, unitSize * 0.56f),
                                cornerRadius = CornerRadius(unitSize * 0.12f)
                            )
                            drawRoundRect(
                                color = ComicInk.copy(alpha = alpha),
                                topLeft = Offset(-unitSize * 0.14f, -unitSize * 0.02f),
                                size = Size(unitSize * 0.28f, unitSize * 0.56f),
                                cornerRadius = CornerRadius(unitSize * 0.12f),
                                style = outline
                            )
                            drawCircle(bag.secondaryColor.copy(alpha = alpha), unitSize * 0.06f, Offset(0f, unitSize * 0.32f))
                        }
                    }
                    "bag_jet" -> {
                        listOf(-unitSize * 0.16f, unitSize * 0.16f).forEach { rx ->
                            drawRoundRect(
                                color = bag.color.copy(alpha = alpha),
                                topLeft = Offset(rx - unitSize * 0.11f, unitSize * 0.02f),
                                size = Size(unitSize * 0.22f, unitSize * 0.36f),
                                cornerRadius = CornerRadius(unitSize * 0.09f)
                            )
                            drawRoundRect(
                                color = ComicInk.copy(alpha = alpha),
                                topLeft = Offset(rx - unitSize * 0.11f, unitSize * 0.02f),
                                size = Size(unitSize * 0.22f, unitSize * 0.36f),
                                cornerRadius = CornerRadius(unitSize * 0.09f),
                                style = outline
                            )
                            drawCircle(bag.secondaryColor.copy(alpha = alpha), unitSize * 0.055f, Offset(rx, unitSize * 0.36f))
                        }
                    }
                    else -> {
                        drawRoundRect(
                            color = bag.color.copy(alpha = alpha),
                            topLeft = Offset(-unitSize * 0.24f, unitSize * 0.05f),
                            size = Size(unitSize * 0.48f, unitSize * 0.34f),
                            cornerRadius = CornerRadius(unitSize * 0.12f)
                        )
                        drawRoundRect(
                            color = ComicInk.copy(alpha = alpha),
                            topLeft = Offset(-unitSize * 0.24f, unitSize * 0.05f),
                            size = Size(unitSize * 0.48f, unitSize * 0.34f),
                            cornerRadius = CornerRadius(unitSize * 0.12f),
                            style = outline
                        )
                        drawLine(
                            color = bag.secondaryColor.copy(alpha = alpha * 0.7f),
                            start = Offset(-unitSize * 0.16f, unitSize * 0.19f),
                            end = Offset(unitSize * 0.16f, unitSize * 0.19f),
                            strokeWidth = unitSize * 0.05f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Helmet / Headgear
                when (loadout.helmetId) {
                    "helmet_grad" -> {
                        drawCircle(rider.secondaryColor.copy(alpha = alpha), unitSize * 0.24f, Offset(0f, -unitSize * 0.12f))
                        rotate(degrees = 12f, pivot = Offset(0f, -unitSize * 0.14f)) {
                            drawRoundRect(
                                color = helmet.color.copy(alpha = alpha),
                                topLeft = Offset(-unitSize * 0.28f, -unitSize * 0.38f),
                                size = Size(unitSize * 0.56f, unitSize * 0.48f),
                                cornerRadius = CornerRadius(unitSize * 0.04f)
                            )
                            drawRoundRect(
                                color = ComicInk.copy(alpha = alpha),
                                topLeft = Offset(-unitSize * 0.28f, -unitSize * 0.38f),
                                size = Size(unitSize * 0.56f, unitSize * 0.48f),
                                cornerRadius = CornerRadius(unitSize * 0.04f),
                                style = outline
                            )
                            drawCircle(helmet.secondaryColor.copy(alpha = alpha), unitSize * 0.07f, Offset(0f, -unitSize * 0.14f))
                            drawLine(
                                color = helmet.secondaryColor.copy(alpha = alpha),
                                start = Offset(0f, -unitSize * 0.14f),
                                end = Offset(unitSize * 0.32f, -unitSize * 0.04f + sin(animTime * 14f) * unitSize * 0.04f),
                                strokeWidth = unitSize * 0.05f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    "helmet_crown" -> {
                        drawCircle(rider.secondaryColor.copy(alpha = alpha), unitSize * 0.25f, Offset(0f, -unitSize * 0.12f))
                        drawCircle(helmet.color.copy(alpha = alpha), unitSize * 0.22f, Offset(0f, -unitSize * 0.14f))
                        drawCircle(ComicInk.copy(alpha = alpha), unitSize * 0.22f, Offset(0f, -unitSize * 0.14f), style = outline)
                        drawCircle(helmet.secondaryColor.copy(alpha = alpha), unitSize * 0.06f, Offset(0f, -unitSize * 0.30f))
                        drawCircle(SkyAzure.copy(alpha = alpha), unitSize * 0.05f, Offset(-unitSize * 0.14f, -unitSize * 0.18f))
                        drawCircle(SkyAzure.copy(alpha = alpha), unitSize * 0.05f, Offset(unitSize * 0.14f, -unitSize * 0.18f))
                    }
                    else -> {
                        drawCircle(
                            color = helmet.color.copy(alpha = alpha),
                            radius = unitSize * 0.27f,
                            center = Offset(0f, -unitSize * 0.14f)
                        )
                        // Visor curve
                        drawArc(
                            color = helmet.secondaryColor.copy(alpha = alpha),
                            startAngle = 205f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(-unitSize * 0.20f, -unitSize * 0.36f),
                            size = Size(unitSize * 0.40f, unitSize * 0.24f),
                            style = Stroke(width = unitSize * 0.09f, cap = StrokeCap.Round)
                        )
                        // Gloss highlight
                        drawOval(
                            color = Color.White.copy(alpha = 0.55f * alpha),
                            topLeft = Offset(-unitSize * 0.14f, -unitSize * 0.25f),
                            size = Size(unitSize * 0.13f, unitSize * 0.08f)
                        )
                        drawCircle(
                            color = ComicInk.copy(alpha = alpha),
                            radius = unitSize * 0.27f,
                            center = Offset(0f, -unitSize * 0.14f),
                            style = outline
                        )
                    }
                }

                // Active Helmet Shield Bubble
                if (shieldActive) {
                    val pulse = 1f + sin(animTime * 8f) * 0.06f
                    drawCircle(
                        color = ShieldCyan.copy(alpha = 0.22f),
                        radius = unitSize * 0.90f * pulse,
                        center = Offset(0f, 0f)
                    )
                    drawCircle(
                        color = ShieldCyan.copy(alpha = 0.92f),
                        radius = unitSize * 0.90f * pulse,
                        center = Offset(0f, 0f),
                        style = Stroke(width = unitSize * 0.08f)
                    )
                }

                // Active Magnet Ring Aura
                if (magnetActive) {
                    val rPulse = 1f + (animTime * 2f) % 0.5f
                    drawCircle(
                        color = CoralRush.copy(alpha = 0.5f * (1.5f - rPulse)),
                        radius = unitSize * 1.1f * rPulse,
                        center = Offset.Zero,
                        style = Stroke(width = unitSize * 0.05f)
                    )
                }
            }
        }
    }
}

fun DrawScope.drawWorldEntity(entity: WorldEntity, centerX: Float, centerY: Float, laneWidth: Float, animTime: Float) {
    val u = laneWidth * 0.52f
    val outline = Stroke(width = (u * 0.065f).coerceAtLeast(2f), cap = StrokeCap.Round)

    translate(left = centerX, top = centerY) {
        if (entity.knockedAway) {
            rotate(degrees = entity.phase * 28f, pivot = Offset.Zero) {
                drawEntityBody(entity, u, outline, animTime)
            }
        } else {
            drawEntityBody(entity, u, outline, animTime)
        }
    }
}

private fun DrawScope.drawEntityBody(entity: WorldEntity, u: Float, outline: Stroke, animTime: Float) {
    when (entity.kind) {
        EntityKind.AUTO_RICKSHAW -> {
            // Iconic yellow & green Indian auto-rickshaw
            drawRoundRect(ShadowColor, Offset(-u * 0.64f, -u * 0.85f), Size(u * 1.28f, u * 1.85f), CornerRadius(u * 0.30f))
            // Yellow lower body
            drawRoundRect(MangoYellow, Offset(-u * 0.58f, -u * 0.90f), Size(u * 1.16f, u * 1.72f), CornerRadius(u * 0.30f))
            // Green hood roof
            drawRoundRect(Color(0xFF16A34A), Offset(-u * 0.54f, -u * 0.50f), Size(u * 1.08f, u * 1.24f), CornerRadius(u * 0.24f))
            // Black front windshield
            drawRoundRect(Color(0xFF1E293B), Offset(-u * 0.44f, -u * 0.78f), Size(u * 0.88f, u * 0.30f), CornerRadius(u * 0.12f))
            // Rear brake lights
            drawCircle(PoliceRed, u * 0.09f, Offset(-u * 0.36f, u * 0.74f))
            drawCircle(PoliceRed, u * 0.09f, Offset(u * 0.36f, u * 0.74f))
            // Outline
            drawRoundRect(ComicInk, Offset(-u * 0.58f, -u * 0.90f), Size(u * 1.16f, u * 1.72f), CornerRadius(u * 0.30f), style = outline)
            // Roof stripe highlight
            drawRoundRect(Color(0x44FFFFFF), Offset(-u * 0.32f, -u * 0.34f), Size(u * 0.64f, u * 0.20f), CornerRadius(u * 0.08f))
        }

        EntityKind.CAR -> {
            val carColors = listOf(CoralRush, SkyAzure, Color(0xFFF97316))
            val bodyColor = carColors[entity.variant % carColors.size]
            drawRoundRect(ShadowColor, Offset(-u * 0.68f, -u * 1.02f), Size(u * 1.36f, u * 2.18f), CornerRadius(u * 0.28f))
            drawRoundRect(bodyColor, Offset(-u * 0.62f, -u * 1.08f), Size(u * 1.24f, u * 2.10f), CornerRadius(u * 0.28f))
            // Windshield & rear glass
            drawRoundRect(Color(0xFF1E293B), Offset(-u * 0.48f, -u * 0.56f), Size(u * 0.96f, u * 0.44f), CornerRadius(u * 0.12f))
            drawRoundRect(Color(0xFF1E293B), Offset(-u * 0.46f, u * 0.46f), Size(u * 0.92f, u * 0.34f), CornerRadius(u * 0.10f))
            // Roof
            drawRoundRect(bodyColor, Offset(-u * 0.48f, -u * 0.18f), Size(u * 0.96f, u * 0.68f), CornerRadius(u * 0.14f))
            drawRoundRect(Color(0x33FFFFFF), Offset(-u * 0.36f, -u * 0.08f), Size(u * 0.36f, u * 0.46f), CornerRadius(u * 0.08f))
            // Lights
            drawRoundRect(Color(0xFFFFF3B0), Offset(-u * 0.48f, -u * 1.04f), Size(u * 0.24f, u * 0.10f), CornerRadius(u * 0.04f))
            drawRoundRect(Color(0xFFFFF3B0), Offset(u * 0.24f, -u * 1.04f), Size(u * 0.24f, u * 0.10f), CornerRadius(u * 0.04f))
            drawRoundRect(PoliceRed, Offset(-u * 0.50f, u * 0.92f), Size(u * 0.26f, u * 0.10f), CornerRadius(u * 0.04f))
            drawRoundRect(PoliceRed, Offset(u * 0.24f, u * 0.92f), Size(u * 0.26f, u * 0.10f), CornerRadius(u * 0.04f))
            drawRoundRect(ComicInk, Offset(-u * 0.62f, -u * 1.08f), Size(u * 1.24f, u * 2.10f), CornerRadius(u * 0.28f), style = outline)
        }

        EntityKind.CITY_BUS -> {
            val busColor = if (entity.variant % 2 == 0) Color(0xFFE63946) else Color(0xFF2563EB)
            drawRoundRect(ShadowColor, Offset(-u * 0.78f, -u * 1.75f), Size(u * 1.56f, u * 3.60f), CornerRadius(u * 0.24f))
            drawRoundRect(busColor, Offset(-u * 0.70f, -u * 1.80f), Size(u * 1.40f, u * 3.55f), CornerRadius(u * 0.24f))
            // Roof panel
            drawRoundRect(Color(0xFFFDF0D5), Offset(-u * 0.56f, -u * 1.50f), Size(u * 1.12f, u * 2.95f), CornerRadius(u * 0.16f))
            // AC hatches
            drawRoundRect(Color(0xFFCBD5E1), Offset(-u * 0.36f, -u * 1.00f), Size(u * 0.72f, u * 0.56f), CornerRadius(u * 0.08f))
            drawRoundRect(Color(0xFFCBD5E1), Offset(-u * 0.36f, u * 0.38f), Size(u * 0.72f, u * 0.56f), CornerRadius(u * 0.08f))
            drawRoundRect(ComicInk, Offset(-u * 0.70f, -u * 1.80f), Size(u * 1.40f, u * 3.55f), CornerRadius(u * 0.24f), style = outline)
        }

        EntityKind.STRAY_COW -> {
            val wag = sin(animTime * 6f + entity.phase) * u * 0.12f
            drawOval(ShadowColor, Offset(-u * 0.65f, -u * 0.34f), Size(u * 1.30f, u * 0.85f))
            // Tail
            drawLine(ComicInk, Offset(-u * 0.58f, 0f), Offset(-u * 0.82f, wag), strokeWidth = u * 0.08f, cap = StrokeCap.Round)
            // White body with brown spots
            drawRoundRect(Color(0xFFFFFBEB), Offset(-u * 0.58f, -u * 0.38f), Size(u * 1.16f, u * 0.76f), CornerRadius(u * 0.34f))
            drawOval(ChaiBrown, Offset(-u * 0.36f, -u * 0.24f), Size(u * 0.42f, u * 0.30f))
            drawOval(ChaiBrown, Offset(u * 0.08f, -u * 0.05f), Size(u * 0.34f, u * 0.28f))
            drawRoundRect(ComicInk, Offset(-u * 0.58f, -u * 0.38f), Size(u * 1.16f, u * 0.76f), CornerRadius(u * 0.34f), style = outline)
            // Head facing slightly forward/side
            drawCircle(Color(0xFFFFFBEB), u * 0.28f, Offset(u * 0.48f, -u * 0.06f))
            drawCircle(ComicInk, u * 0.28f, Offset(u * 0.48f, -u * 0.06f), style = outline)
            // Pink muzzle
            drawOval(Color(0xFFFDA4AF), Offset(u * 0.56f, -u * 0.18f), Size(u * 0.22f, u * 0.24f))
            // Cute curved horns
            drawLine(MangoYellow, Offset(u * 0.40f, -u * 0.30f), Offset(u * 0.28f, -u * 0.50f), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
            drawLine(MangoYellow, Offset(u * 0.54f, -u * 0.30f), Offset(u * 0.64f, -u * 0.50f), strokeWidth = u * 0.09f, cap = StrokeCap.Round)
            // Eyes
            drawCircle(ComicInk, u * 0.05f, Offset(u * 0.54f, -u * 0.16f))
            drawCircle(ComicInk, u * 0.05f, Offset(u * 0.54f, u * 0.04f))
        }

        EntityKind.STRAY_DOG -> {
            val bounce = sin(animTime * 14f + entity.phase) * u * 0.06f
            drawOval(ShadowColor, Offset(-u * 0.42f, -u * 0.24f), Size(u * 0.84f, u * 0.58f))
            // Wagging tail
            drawLine(ChaiBrown, Offset(-u * 0.34f, bounce), Offset(-u * 0.56f, -u * 0.22f + sin(animTime * 22f) * u * 0.14f), strokeWidth = u * 0.10f, cap = StrokeCap.Round)
            // Golden-brown body
            drawRoundRect(Color(0xFFD97706), Offset(-u * 0.38f, -u * 0.22f + bounce), Size(u * 0.76f, u * 0.46f), CornerRadius(u * 0.22f))
            drawRoundRect(ComicInk, Offset(-u * 0.38f, -u * 0.22f + bounce), Size(u * 0.76f, u * 0.46f), CornerRadius(u * 0.22f), style = outline)
            // Cute head + floppy ears
            drawCircle(Color(0xFFD97706), u * 0.24f, Offset(u * 0.28f, -u * 0.12f + bounce))
            drawOval(Color(0xFF78350F), Offset(u * 0.14f, -u * 0.38f + bounce), Size(u * 0.16f, u * 0.22f))
            drawOval(Color(0xFF78350F), Offset(u * 0.32f, -u * 0.36f + bounce), Size(u * 0.16f, u * 0.22f))
            drawCircle(ComicInk, u * 0.24f, Offset(u * 0.28f, -u * 0.12f + bounce), style = outline)
            drawCircle(ComicInk, u * 0.055f, Offset(u * 0.44f, -u * 0.10f + bounce))
        }

        EntityKind.POLICE_BARRICADE -> {
            drawRoundRect(ShadowColor, Offset(-u * 0.80f, -u * 0.22f), Size(u * 1.60f, u * 0.56f), CornerRadius(u * 0.08f))
            // Striped barricade board
            drawRoundRect(Color.White, Offset(-u * 0.78f, -u * 0.28f), Size(u * 1.56f, u * 0.48f), CornerRadius(u * 0.08f))
            for (i in -2..2) {
                val sx = i * u * 0.30f - u * 0.08f
                drawRoundRect(SunsetOrange, Offset(sx, -u * 0.28f), Size(u * 0.16f, u * 0.48f), CornerRadius(2f))
            }
            drawRoundRect(ComicInk, Offset(-u * 0.78f, -u * 0.28f), Size(u * 1.56f, u * 0.48f), CornerRadius(u * 0.08f), style = outline)
            // Flashing police lights on ends
            val flashRed = (animTime * 8f).toInt() % 2 == 0
            drawCircle(if (flashRed) PoliceRed else PoliceBlue, u * 0.14f, Offset(-u * 0.64f, -u * 0.36f))
            drawCircle(if (flashRed) PoliceBlue else PoliceRed, u * 0.14f, Offset(u * 0.64f, -u * 0.36f))
        }

        EntityKind.THUG_SCOOTER -> {
            // Cheeky street thug on dark purple scooter
            drawOval(ShadowColor, Offset(-u * 0.40f, -u * 0.65f), Size(u * 0.80f, u * 1.38f))
            // Dark scooter
            drawRoundRect(Color(0xFF3B0764), Offset(-u * 0.30f, -u * 0.68f), Size(u * 0.60f, u * 1.26f), CornerRadius(u * 0.22f))
            drawRoundRect(ComicInk, Offset(-u * 0.30f, -u * 0.68f), Size(u * 0.60f, u * 1.26f), CornerRadius(u * 0.22f), style = outline)
            // Handlebar
            drawLine(ComicInk, Offset(-u * 0.46f, -u * 0.36f), Offset(u * 0.46f, -u * 0.36f), strokeWidth = u * 0.10f, cap = StrokeCap.Round)
            // Thug black leather jacket
            drawRoundRect(Color(0xFF1E1B2E), Offset(-u * 0.32f, -u * 0.14f), Size(u * 0.64f, u * 0.46f), CornerRadius(u * 0.20f))
            // Red bandana head
            drawCircle(Color(0xFFD97706), u * 0.23f, Offset(0f, -u * 0.14f))
            drawArc(PoliceRed, 180f, 180f, true, Offset(-u * 0.23f, -u * 0.37f), Size(u * 0.46f, u * 0.42f))
            drawCircle(ComicInk, u * 0.23f, Offset(0f, -u * 0.14f), style = outline)
            // Yellow warning halo
            drawCircle(
                MangoYellow.copy(alpha = 0.55f + sin(animTime * 10f) * 0.25f),
                radius = u * 0.66f,
                style = Stroke(width = u * 0.06f)
            )
        }

        EntityKind.POTHOLE -> {
            drawOval(Color(0xFF1F2937), Offset(-u * 0.56f, -u * 0.34f), Size(u * 1.12f, u * 0.68f))
            drawOval(Color(0xFF334155), Offset(-u * 0.42f, -u * 0.24f), Size(u * 0.84f, u * 0.48f))
            drawOval(Color(0xFF0EA5E9).copy(alpha = 0.45f), Offset(-u * 0.26f, -u * 0.14f), Size(u * 0.50f, u * 0.28f))
            drawOval(ComicInk, Offset(-u * 0.56f, -u * 0.34f), Size(u * 1.12f, u * 0.68f), style = outline)
        }

        EntityKind.SPEED_PAD -> {
            val pulse = 0.5f + sin(animTime * 12f) * 0.5f
            drawRoundRect(TealPop.copy(alpha = 0.32f), Offset(-u * 0.56f, -u * 0.72f), Size(u * 1.12f, u * 1.44f), CornerRadius(u * 0.18f))
            for (i in 0..2) {
                val cy = -u * 0.36f + i * u * 0.38f
                val chevron = Path().apply {
                    moveTo(-u * 0.36f, cy + u * 0.18f)
                    lineTo(0f, cy - u * 0.18f)
                    lineTo(u * 0.36f, cy + u * 0.18f)
                }
                val alpha = if (i == ((animTime * 6f).toInt() % 3)) 1f else 0.5f + pulse * 0.25f
                drawPath(chevron, color = Color(0xFF00F5D4).copy(alpha = alpha), style = Stroke(u * 0.14f, cap = StrokeCap.Round))
            }
        }

        EntityKind.COIN -> {
            val spin = (0.35f + 0.65f * kotlin.math.abs(cos(animTime * 5f + entity.phase)))
            drawOval(ShadowColor, Offset(-u * 0.26f * spin, u * 0.18f), Size(u * 0.52f * spin, u * 0.16f))
            drawOval(GoldCoin, Offset(-u * 0.32f * spin, -u * 0.32f), Size(u * 0.64f * spin, u * 0.64f))
            drawOval(Color(0xFFFFF8C5), Offset(-u * 0.20f * spin, -u * 0.20f), Size(u * 0.40f * spin, u * 0.40f))
            drawOval(ComicInk, Offset(-u * 0.32f * spin, -u * 0.32f), Size(u * 0.64f * spin, u * 0.64f), style = outline)
        }

        EntityKind.TEXTBOOK -> {
            val bob = sin(animTime * 6f) * u * 0.08f
            drawCircle(SkyAzure.copy(alpha = 0.28f), u * 0.55f, Offset(0f, bob))
            drawRoundRect(RoyalCobaltColor, Offset(-u * 0.34f, -u * 0.42f + bob), Size(u * 0.68f, u * 0.84f), CornerRadius(u * 0.10f))
            drawRoundRect(Color.White, Offset(-u * 0.20f, -u * 0.28f + bob), Size(u * 0.42f, u * 0.24f), CornerRadius(u * 0.06f))
            drawRoundRect(GoldCoin, Offset(-u * 0.34f, -u * 0.42f + bob), Size(u * 0.14f, u * 0.84f), CornerRadius(u * 0.06f))
            drawRoundRect(ComicInk, Offset(-u * 0.34f, -u * 0.42f + bob), Size(u * 0.68f, u * 0.84f), CornerRadius(u * 0.10f), style = outline)
        }

        EntityKind.MASALA_CHAI -> {
            val bob = sin(animTime * 7f) * u * 0.08f
            drawCircle(SunsetOrange.copy(alpha = 0.28f), u * 0.58f, Offset(0f, bob))
            // Kulhad clay cup
            val cup = Path().apply {
                moveTo(-u * 0.28f, -u * 0.20f + bob)
                lineTo(u * 0.28f, -u * 0.20f + bob)
                lineTo(u * 0.20f, u * 0.38f + bob)
                lineTo(-u * 0.20f, u * 0.38f + bob)
                close()
            }
            drawPath(cup, color = ChaiBrown)
            drawOval(Color(0xFFFFD166), Offset(-u * 0.28f, -u * 0.28f + bob), Size(u * 0.56f, u * 0.18f))
            drawPath(cup, color = ComicInk, style = outline)
            // Steam curls
            drawLine(Color.White, Offset(-u * 0.10f, -u * 0.34f + bob), Offset(-u * 0.04f, -u * 0.58f + bob), strokeWidth = u * 0.07f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(u * 0.10f, -u * 0.36f + bob), Offset(u * 0.16f, -u * 0.60f + bob), strokeWidth = u * 0.07f, cap = StrokeCap.Round)
        }

        EntityKind.NITRO_CAN -> {
            val bob = sin(animTime * 9f) * u * 0.09f
            // Electric glow halo
            drawCircle(ShieldCyan.copy(alpha = 0.36f + sin(animTime * 12f) * 0.12f), u * 0.64f, Offset(0f, bob))
            // N2O racing canister body
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(-u * 0.26f, -u * 0.38f + bob),
                size = Size(u * 0.52f, u * 0.80f),
                cornerRadius = CornerRadius(u * 0.22f)
            )
            // Bright cyan glossy stripe
            drawRoundRect(
                color = ShieldCyan,
                topLeft = Offset(-u * 0.26f, -u * 0.08f + bob),
                size = Size(u * 0.52f, u * 0.28f),
                cornerRadius = CornerRadius(u * 0.06f)
            )
            // Specular highlight
            drawRoundRect(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(-u * 0.16f, -u * 0.28f + bob),
                size = Size(u * 0.10f, u * 0.52f),
                cornerRadius = CornerRadius(u * 0.05f)
            )
            // Valve neck
            drawRoundRect(
                color = GoldCoin,
                topLeft = Offset(-u * 0.14f, -u * 0.54f + bob),
                size = Size(u * 0.28f, u * 0.20f),
                cornerRadius = CornerRadius(u * 0.06f)
            )
            drawRoundRect(
                color = ComicInk,
                topLeft = Offset(-u * 0.26f, -u * 0.38f + bob),
                size = Size(u * 0.52f, u * 0.80f),
                cornerRadius = CornerRadius(u * 0.22f),
                style = outline
            )
            drawRoundRect(
                color = ComicInk,
                topLeft = Offset(-u * 0.14f, -u * 0.54f + bob),
                size = Size(u * 0.28f, u * 0.20f),
                cornerRadius = CornerRadius(u * 0.06f),
                style = outline
            )
        }

        EntityKind.HELMET_SHIELD -> {
            val bob = sin(animTime * 6f) * u * 0.08f
            drawCircle(ShieldCyan.copy(alpha = 0.34f), u * 0.60f, Offset(0f, bob))
            drawCircle(ShieldCyan, u * 0.36f, Offset(0f, bob))
            drawCircle(Color.White, u * 0.18f, Offset(-u * 0.08f, -u * 0.10f + bob))
            drawCircle(ComicInk, u * 0.36f, Offset(0f, bob), style = outline)
        }

        EntityKind.MAGNET -> {
            val bob = sin(animTime * 6f) * u * 0.08f
            drawCircle(CoralRush.copy(alpha = 0.28f), u * 0.60f, Offset(0f, bob))
            drawArc(
                color = CoralRush,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(-u * 0.30f, -u * 0.30f + bob),
                size = Size(u * 0.60f, u * 0.64f),
                style = Stroke(width = u * 0.18f, cap = StrokeCap.Butt)
            )
            drawRect(Color.White, Offset(-u * 0.39f, u * 0.02f + bob), Size(u * 0.18f, u * 0.16f))
            drawRect(Color.White, Offset(u * 0.21f, u * 0.02f + bob), Size(u * 0.18f, u * 0.16f))
        }

        EntityKind.TURBO_ROCKET -> {
            val bob = sin(animTime * 10f) * u * 0.08f
            drawCircle(GoldCoin.copy(alpha = 0.32f), u * 0.62f, Offset(0f, bob))
            val rocket = Path().apply {
                moveTo(0f, -u * 0.48f + bob)
                lineTo(u * 0.24f, -u * 0.10f + bob)
                lineTo(u * 0.24f, u * 0.32f + bob)
                lineTo(-u * 0.24f, u * 0.32f + bob)
                lineTo(-u * 0.24f, -u * 0.10f + bob)
                close()
            }
            drawPath(rocket, color = CoralRush)
            drawCircle(SkyAzure, u * 0.11f, Offset(0f, -u * 0.04f + bob))
            drawPath(rocket, color = ComicInk, style = outline)
            drawCircle(GoldCoin, u * 0.14f, Offset(0f, u * 0.42f + bob))
        }

        EntityKind.WHISTLE_JAMMER -> {
            val bob = sin(animTime * 8f) * u * 0.08f
            drawCircle(PoliceBlue.copy(alpha = 0.34f), u * 0.58f, Offset(0f, bob))
            drawCircle(PoliceBlue, u * 0.30f, Offset(-u * 0.06f, bob))
            drawRoundRect(PoliceBlue, Offset(0f, -u * 0.20f + bob), Size(u * 0.40f, u * 0.24f), CornerRadius(u * 0.08f))
            drawCircle(Color.White, u * 0.10f, Offset(-u * 0.06f, bob))
            drawCircle(ComicInk, u * 0.30f, Offset(-u * 0.06f, bob), style = outline)
        }
    }
}

private val RoyalCobaltColor = Color(0xFF2563EB)

fun DrawScope.drawPoliceChaser(
    centerX: Float,
    centerY: Float,
    unitSize: Float,
    flashPhase: Float
) {
    val outline = Stroke(width = (unitSize * 0.06f).coerceAtLeast(2f), cap = StrokeCap.Round)
    val redOn = sin(flashPhase) > 0f

    translate(left = centerX, top = centerY) {
        // Flashing siren cones reaching forward toward player!
        drawCircle(
            color = (if (redOn) PoliceRed else PoliceBlue).copy(alpha = 0.35f),
            radius = unitSize * 1.15f,
            center = Offset(if (redOn) -unitSize * 0.35f else unitSize * 0.35f, -unitSize * 0.55f)
        )
        // Patrol bike body
        drawRoundRect(Color.White, Offset(-unitSize * 0.30f, -unitSize * 0.56f), Size(unitSize * 0.60f, unitSize * 1.10f), CornerRadius(unitSize * 0.20f))
        drawRoundRect(PoliceBlue, Offset(-unitSize * 0.24f, -unitSize * 0.30f), Size(unitSize * 0.48f, unitSize * 0.56f), CornerRadius(unitSize * 0.12f))
        drawRoundRect(ComicInk, Offset(-unitSize * 0.30f, -unitSize * 0.56f), Size(unitSize * 0.60f, unitSize * 1.10f), CornerRadius(unitSize * 0.20f), style = outline)

        // Siren bar
        drawCircle(if (redOn) PoliceRed else Color(0xFF7F1D1D), unitSize * 0.11f, Offset(-unitSize * 0.24f, -unitSize * 0.46f))
        drawCircle(if (!redOn) PoliceBlue else Color(0xFF1E3A8A), unitSize * 0.11f, Offset(unitSize * 0.24f, -unitSize * 0.46f))

        // Officer helmet
        drawCircle(Color(0xFF0C4A6E), unitSize * 0.24f, Offset(0f, -unitSize * 0.10f))
        drawCircle(Color.White, unitSize * 0.18f, Offset(0f, -unitSize * 0.12f))
        drawCircle(ComicInk, unitSize * 0.24f, Offset(0f, -unitSize * 0.10f), style = outline)
    }
}

fun DrawScope.drawRoadsideProp(
    prop: RoadsideProp,
    zone: Zone,
    roadLeft: Float,
    roadRight: Float,
    height: Float
) {
    val sz = ((roadRight - roadLeft) * 0.125f).coerceIn(28f, 68f)
    val margin = (sz * 0.72f).coerceAtLeast(24f)
    val cx = if (prop.side < 0) (roadLeft - margin).coerceAtLeast(18f) else (roadRight + margin).coerceAtMost(size.width - 18f)
    val cy = prop.y * height
    val outline = Stroke(width = 2.6f)

    when (prop.kind % 4) {
        0 -> {
            // Layered lush cartoon tree with dappled highlight
            drawCircle(ShadowColor, sz * 0.58f, Offset(cx + 5f, cy + 6f))
            drawCircle(zone.grassAccent, sz * 0.54f, Offset(cx, cy))
            drawCircle(zone.grassColor, sz * 0.42f, Offset(cx - sz * 0.10f, cy - sz * 0.10f))
            drawCircle(Color.White.copy(alpha = 0.25f), sz * 0.16f, Offset(cx - sz * 0.20f, cy - sz * 0.20f))
            drawCircle(ComicInk, sz * 0.54f, Offset(cx, cy), style = outline)
        }
        1 -> {
            // Colorful Indian house / market roof awning with skylight
            val roofs = listOf(CoralRush, SunsetOrange, SkyAzure, MangoYellow)
            val color = roofs[prop.colorIdx % roofs.size]
            drawRoundRect(ShadowColor, Offset(cx - sz * 0.58f + 5f, cy - sz * 0.50f + 6f), Size(sz * 1.16f, sz * 1.0f), CornerRadius(sz * 0.14f))
            drawRoundRect(color, Offset(cx - sz * 0.58f, cy - sz * 0.50f), Size(sz * 1.16f, sz * 1.0f), CornerRadius(sz * 0.14f))
            drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(cx - sz * 0.48f, cy - sz * 0.42f), Size(sz * 0.96f, sz * 0.30f), CornerRadius(sz * 0.08f))
            drawLine(ComicInk, Offset(cx - sz * 0.58f, cy), Offset(cx + sz * 0.58f, cy), strokeWidth = 2.5f)
            drawRoundRect(ComicInk, Offset(cx - sz * 0.58f, cy - sz * 0.50f), Size(sz * 1.16f, sz * 1.0f), CornerRadius(sz * 0.14f), style = outline)
        }
        2 -> {
            // Warm glowing street lamp post
            drawCircle(Color(0x38FFF3B0), sz * 0.72f, Offset(cx, cy))
            drawCircle(Color(0xFFFFF3B0), sz * 0.26f, Offset(cx, cy))
            drawCircle(ComicInk, sz * 0.26f, Offset(cx, cy), style = outline)
        }
        else -> {
            // Vibrant marigold / campus bush cluster
            val accent = if (zone == Zone.GYAN_GANGA_AVENUE) TealPop else MangoYellow
            drawCircle(ShadowColor, sz * 0.46f, Offset(cx + 4f, cy + 5f))
            drawCircle(accent, sz * 0.40f, Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.42f), sz * 0.16f, Offset(cx - sz * 0.10f, cy - sz * 0.10f))
            drawCircle(ComicInk, sz * 0.40f, Offset(cx, cy), style = outline)
        }
    }
}

fun DrawScope.drawOverheadBuntings(
    roadLeft: Float,
    roadRight: Float,
    y: Float,
    zone: Zone
) {
    val roadW = roadRight - roadLeft
    val colors = if (zone == Zone.GYAN_GANGA_AVENUE) {
        listOf(GoldCoin, TealPop, CoralRush, SkyAzure)
    } else {
        listOf(MangoYellow, CoralRush, Color.White, SunsetOrange)
    }
    val flags = 9
    val fw = roadW / flags
    // Gentle string droop
    val stringPath = Path().apply {
        moveTo(roadLeft, y)
        quadraticTo(roadLeft + roadW * 0.5f, y + 20f, roadRight, y)
    }
    drawPath(stringPath, color = ComicInk.copy(alpha = 0.7f), style = Stroke(width = 3f))
    for (i in 0 until flags) {
        val t = (i + 0.5f) / flags
        val droop = 4f * t * (1f - t) * 20f
        val x0 = roadLeft + i * fw + 4f
        val x1 = roadLeft + (i + 1) * fw - 4f
        val ym = y + droop
        val tri = Path().apply {
            moveTo(x0, ym)
            lineTo(x1, ym)
            lineTo((x0 + x1) * 0.5f, ym + 20f)
            close()
        }
        drawPath(tri, color = colors[i % colors.size].copy(alpha = 0.90f))
        drawPath(tri, color = ComicInk.copy(alpha = 0.75f), style = Stroke(width = 1.8f))
    }
}

fun DrawScope.drawCollegeFinishGate(gateY: Float, roadLeft: Float, roadRight: Float, height: Float) {
    val roadW = roadRight - roadLeft
    val cy = gateY * height
    val archH = roadW * 0.19f

    // Checkered finish line painted on road
    val cols = 12
    val sq = roadW / cols
    for (r in 0..1) {
        for (c in 0 until cols) {
            drawRect(
                color = if ((r + c) % 2 == 0) Color.White else ComicInk,
                topLeft = Offset(roadLeft + c * sq, cy + r * sq * 0.55f),
                size = Size(sq, sq * 0.55f)
            )
        }
    }

    // Golden Arch Pillars
    drawRoundRect(MangoYellow, Offset(roadLeft - 14f, cy - archH), Size(28f, archH + 16f), CornerRadius(8f))
    drawRoundRect(ComicInk, Offset(roadLeft - 14f, cy - archH), Size(28f, archH + 16f), CornerRadius(8f), style = Stroke(4f))

    drawRoundRect(MangoYellow, Offset(roadRight - 14f, cy - archH), Size(28f, archH + 16f), CornerRadius(8f))
    drawRoundRect(ComicInk, Offset(roadRight - 14f, cy - archH), Size(28f, archH + 16f), CornerRadius(8f), style = Stroke(4f))

    // Banner crossbeam
    drawRoundRect(SunsetOrange, Offset(roadLeft - 18f, cy - archH - 12f), Size(roadW + 36f, archH * 0.55f), CornerRadius(14f))
    drawRoundRect(ComicInk, Offset(roadLeft - 18f, cy - archH - 12f), Size(roadW + 36f, archH * 0.55f), CornerRadius(14f), style = Stroke(4f))

    // Festive triangular flags
    val flagColors = listOf(GoldCoin, TealPop, CoralRush, SkyAzure)
    val flagCount = 10
    val fw = roadW / flagCount
    for (i in 0 until flagCount) {
        val fx = roadLeft + i * fw
        val flag = Path().apply {
            moveTo(fx, cy - archH * 0.45f)
            lineTo(fx + fw * 0.9f, cy - archH * 0.45f)
            lineTo(fx + fw * 0.45f, cy - archH * 0.12f)
            close()
        }
        drawPath(flag, color = flagColors[i % flagColors.size])
    }
}
