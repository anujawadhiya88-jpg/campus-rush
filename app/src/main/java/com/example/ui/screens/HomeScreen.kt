package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.PlayerProgress
import com.example.ui.canvas.drawStudentOnBike
import com.example.ui.components.CoinPill
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicCircleIconButton
import com.example.ui.components.KeyPill
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    onPlayStory: () -> Unit,
    onPlayEndless: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenRouteMap: () -> Unit,
    onOpenKeyShop: () -> Unit,
    onOpenInstallQr: () -> Unit,
    onToggleRotation: () -> Unit,
    onToggleSound: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "home_anim")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "rider_bob"
    )
    val bobDp by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "hero_bob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyAzure, Color(0xFFBAE6FD), CreamCanvas)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Coins, Revival Keys, Rotate & Sound toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinPill(coins = progress.coins)
                    KeyPill(keys = progress.revivalKeys, onClick = onOpenKeyShop)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ComicCircleIconButton(
                        onClick = onOpenInstallQr,
                        contentDescription = "App Install QR Code",
                        containerColor = MangoYellow,
                        testTag = "home_install_qr_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            tint = ComicInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    ComicCircleIconButton(
                        onClick = onToggleRotation,
                        contentDescription = stringResource(R.string.cd_rotate_screen),
                        testTag = "home_rotate_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = null,
                            tint = ComicInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    ComicCircleIconButton(
                        onClick = onToggleSound,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        testTag = "sound_toggle_button"
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = ComicInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Game Logo Badge
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MangoYellow,
                border = BorderStroke(3.dp, ComicInk)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CAMPUS RUSH",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 36.sp,
                            letterSpacing = 1.sp
                        ),
                        color = ComicInk,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralRush,
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "GYAN GANGA COLLEGE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Artwork Card with live rider overlay pill
            ComicCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = WarmWhite,
                shadowOffset = 5.dp,
                cornerRadius = 26.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_hero_1797652024850),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Bottom gradient scrim for readability
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC1E1B2E))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "House → College Gate",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Dodge jams, stray animals, police & thugs!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFFF3C4)
                            )
                        }
                        if (progress.bestStars > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(ComicInk.copy(alpha = 0.72f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(3) { idx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < progress.bestStars) GoldCoin else Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compact live customized rider preview strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = WarmWhite,
                border = BorderStroke(2.5.dp, ComicInk)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF3D405B))
                            .border(2.dp, ComicInk, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawStudentOnBike(
                                centerX = size.width / 2f,
                                centerY = size.height / 2f + bobDp * 0.5f,
                                unitSize = size.minDimension * 0.52f,
                                loadout = progress.loadout,
                                tiltDegrees = 0f,
                                jumpHeight = 0f,
                                animTime = animTime,
                                shieldActive = false,
                                magnetActive = false,
                                turboActive = false
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ready to roll!",
                            style = MaterialTheme.typography.titleMedium,
                            color = ComicInk
                        )
                        Text(
                            text = "4 Lifelines • ${progress.unlockedIds.size} gear items • ${progress.completedJourneys} runs",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Play CTA
            ComicButton(
                onClick = onPlayStory,
                containerColor = SunsetOrange,
                contentColor = Color.White,
                shadowOffset = 5.dp,
                testTag = "play_story_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_play),
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.8.sp),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Secondary Endless Rush CTA
            ComicButton(
                onClick = onPlayEndless,
                containerColor = TealPop,
                contentColor = ComicInk,
                shadowOffset = 4.dp,
                testTag = "play_endless_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AllInclusive,
                    contentDescription = null,
                    tint = ComicInk,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_endless),
                    style = MaterialTheme.typography.labelLarge,
                    color = ComicInk
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Garage + Route Map Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ComicButton(
                    onClick = onOpenGarage,
                    containerColor = MangoYellow,
                    contentColor = ComicInk,
                    shadowOffset = 4.dp,
                    testTag = "open_garage_button",
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brush,
                        contentDescription = null,
                        tint = ComicInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_garage),
                        style = MaterialTheme.typography.labelLarge,
                        color = ComicInk
                    )
                }
                ComicButton(
                    onClick = onOpenRouteMap,
                    containerColor = WarmWhite,
                    contentColor = ComicInk,
                    shadowOffset = 4.dp,
                    testTag = "open_route_map_button",
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = CoralRush,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_route_map),
                        style = MaterialTheme.typography.labelLarge,
                        color = ComicInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Swipe ◄ ► Steer • ▲ Hop • ▼ Horn/Drop • Double-Tap Nitro",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF334155),
                textAlign = TextAlign.Center
            )
            if (progress.bestScore > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Best Score: ${progress.bestScore}  •  10 Keys = ₹80  •  1000 Coins = 1 Key",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
