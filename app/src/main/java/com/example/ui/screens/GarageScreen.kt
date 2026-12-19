package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CustomOption
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationCategory
import com.example.model.PlayerProgress
import com.example.ui.canvas.drawStudentOnBike
import com.example.ui.components.CoinPill
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicCircleIconButton
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.RoadStripe
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun GarageScreen(
    progress: PlayerProgress,
    feedbackMessage: String?,
    onSelectOption: (CustomizationCategory, CustomOption) -> Unit,
    onClearMessage: () -> Unit,
    onPlayNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf(CustomizationCategory.HELMET) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(1800)
            onClearMessage()
        }
    }

    val infinite = rememberInfiniteTransition(label = "garage_anim")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "garage_time"
    )
    val roadScroll by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "garage_road"
    )

    val options = remember(selectedCategory) { CustomizationCatalog.optionsFor(selectedCategory) }
    val equippedId = progress.loadout.idFor(selectedCategory)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MangoYellow, Color(0xFFFFE599), CreamCanvas)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ComicCircleIconButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.cd_back),
                    testTag = "garage_back_button"
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = ComicInk)
                }
                Text(
                    text = "STUDENT GARAGE",
                    style = MaterialTheme.typography.titleLarge,
                    color = ComicInk
                )
                CoinPill(coins = progress.coins)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live animated Rider + Bike Showcase
            ComicCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFF3D405B),
                cornerRadius = 24.dp,
                shadowOffset = 5.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .semantics { contentDescription = "Live animated preview of your customized student and motorbike" }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Moving asphalt strip under preview rider
                        drawRect(Color(0xFF3D405B), size = size)
                        drawRect(Color(0xFF70E000), size = androidx.compose.ui.geometry.Size(size.width * 0.16f, size.height))
                        drawRect(
                            Color(0xFF70E000),
                            topLeft = Offset(size.width * 0.84f, 0f),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.16f, size.height)
                        )
                        val dashH = 38f
                        val gap = 36f
                        val period = dashH + gap
                        val offsetY = (roadScroll * period)
                        var y = -period + offsetY
                        while (y < size.height + period) {
                            drawLine(
                                color = RoadStripe.copy(alpha = 0.7f),
                                start = Offset(size.width * 0.5f, y),
                                end = Offset(size.width * 0.5f, y + dashH),
                                strokeWidth = 6f
                            )
                            y += period
                        }

                        drawStudentOnBike(
                            centerX = size.width / 2f,
                            centerY = size.height * 0.56f + sin(animTime * 2f) * 5f,
                            unitSize = size.minDimension * 0.36f,
                            loadout = progress.loadout,
                            tiltDegrees = sin(animTime) * 8f,
                            jumpHeight = 0f,
                            animTime = animTime,
                            shieldActive = selectedCategory == CustomizationCategory.HELMET && progress.loadout.helmetId == "helmet_neon",
                            magnetActive = false,
                            turboActive = progress.loadout.bagId == "bag_jet"
                        )
                    }

                    // Current Rider Name Tag
                    val riderName = CustomizationCatalog.find(CustomizationCategory.RIDER, progress.loadout.riderId).label
                    val bikeName = CustomizationCatalog.find(CustomizationCategory.BIKE, progress.loadout.bikeId).label
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = WarmWhite,
                        border = BorderStroke(2.dp, ComicInk),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "$riderName • $bikeName",
                            style = MaterialTheme.typography.labelSmall,
                            color = ComicInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    // Feedback toast pill
                    androidx.compose.animation.AnimatedVisibility(
                        visible = feedbackMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TealPop,
                            border = BorderStroke(2.dp, ComicInk)
                        ) {
                            Text(
                                text = feedbackMessage ?: "",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = ComicInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomizationCategory.entries.forEach { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) SunsetOrange else WarmWhite,
                        border = BorderStroke(2.5.dp, ComicInk),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = category }
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (isSelected) Color.White else ComicInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Customization Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(options, key = { it.id }) { option ->
                    val isUnlocked = option.id in progress.unlockedIds
                    val isEquipped = option.id == equippedId
                    val canAfford = progress.coins >= option.cost

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isEquipped -> Color(0xFFCFFAF0)
                            isUnlocked -> WarmWhite
                            else -> Color(0xFFF1F5F9)
                        },
                        border = BorderStroke(
                            width = if (isEquipped) 3.dp else 2.dp,
                            color = if (isEquipped) TealPop else ComicInk
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectOption(selectedCategory, option) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Color swatch
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(option.color)
                                        .border(2.dp, ComicInk, CircleShape)
                                )
                                when {
                                    isEquipped -> Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Equipped",
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    !isUnlocked -> Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = ComicInk,
                                textAlign = TextAlign.Center
                            )
                            if (option.badge.isNotEmpty()) {
                                Text(
                                    text = option.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            when {
                                isEquipped -> Surface(
                                    shape = RoundedCornerShape(50),
                                    color = TealPop,
                                    border = BorderStroke(1.5.dp, ComicInk)
                                ) {
                                    Text(
                                        text = "EQUIPPED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ComicInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                    )
                                }
                                isUnlocked -> Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SkyAzure.copy(alpha = 0.25f),
                                    border = BorderStroke(1.5.dp, ComicInk)
                                ) {
                                    Text(
                                        text = "TAP TO USE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ComicInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                    )
                                }
                                else -> Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (canAfford) GoldCoin else Color(0xFFE2E8F0),
                                    border = BorderStroke(1.5.dp, ComicInk)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.MonetizationOn, null, tint = ComicInk, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${option.cost}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ComicInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            ComicButton(
                onClick = onPlayNow,
                containerColor = SunsetOrange,
                contentColor = Color.White,
                testTag = "garage_race_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "TAKE IT FOR A RIDE!",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
