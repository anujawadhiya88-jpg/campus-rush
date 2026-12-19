package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayerProgress
import com.example.model.Zone
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicCircleIconButton
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite
import kotlin.math.roundToInt

@Composable
fun RouteMapScreen(
    progress: PlayerProgress,
    onPlayStory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedZone by remember { mutableStateOf(Zone.GYAN_GANGA_AVENUE) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyAzure, CreamCanvas)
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
                    testTag = "map_back_button"
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = ComicInk)
                }
                Text(
                    text = "JOURNEY ROUTE",
                    style = MaterialTheme.typography.titleLarge,
                    color = ComicInk
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Illustrated Cartoon World Map!
            ComicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 26.dp,
                shadowOffset = 5.dp
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val mapW = constraints.maxWidth.toFloat()
                    val mapH = constraints.maxHeight.toFloat()

                    Image(
                        painter = painterResource(id = R.drawable.img_route_map_1797652026661),
                        contentDescription = stringResource(R.string.cd_route_map),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Dashed route overlay linking all 4 stops
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pts = Zone.entries.map {
                            Offset(it.mapXFraction * size.width, it.mapYFraction * size.height)
                        }
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                        for (i in 0 until pts.size - 1) {
                            val reached = progress.highestZoneReached >= i + 1
                            drawLine(
                                color = if (reached) TealPop else MangoYellow,
                                start = pts[i],
                                end = pts[i + 1],
                                strokeWidth = 10f,
                                pathEffect = dashEffect
                            )
                        }
                    }

                    // Interactive Checkpoint Pins
                    Zone.entries.forEach { zone ->
                        val isSelected = zone == selectedZone
                        val isReached = progress.highestZoneReached >= zone.index
                        val pinColor = when {
                            zone == Zone.GYAN_GANGA_AVENUE -> SunsetOrange
                            isSelected -> MangoYellow
                            isReached -> TealPop
                            else -> WarmWhite
                        }
                        val pinIcon = when (zone) {
                            Zone.HOME_COLONY -> Icons.Rounded.Home
                            Zone.BAZAAR_TRAFFIC -> Icons.Rounded.Storefront
                            Zone.POLICE_CHECKPOST -> Icons.Rounded.LocalPolice
                            Zone.GYAN_GANGA_AVENUE -> Icons.Rounded.School
                        }

                        val offsetX = (zone.mapXFraction * mapW).roundToInt() - 28
                        val offsetY = (zone.mapYFraction * mapH).roundToInt() - 28

                        Column(
                            modifier = Modifier
                                .offset { IntOffset(offsetX, offsetY) }
                                .semantics { contentDescription = "Route stop: ${zone.title}" }
                                .clickable { selectedZone = zone },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 54.dp else 48.dp)
                                    .clip(CircleShape)
                                    .background(pinColor)
                                    .border(3.dp, ComicInk, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = pinIcon,
                                    contentDescription = null,
                                    tint = if (zone == Zone.GYAN_GANGA_AVENUE) Color.White else ComicInk,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ComicInk,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = zone.shortTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Google Maps real destination chip in corner
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = WarmWhite,
                        border = BorderStroke(2.dp, ComicInk),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clickable {
                                val geoUri = Uri.parse("geo:0,0?q=Gyan+Ganga+College+of+Excellence+Jabalpur")
                                val intent = Intent(Intent.ACTION_VIEW, geoUri)
                                try {
                                    context.startActivity(intent)
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.maps_not_found),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationOn, null, tint = CoralRush, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Maps",
                                style = MaterialTheme.typography.labelSmall,
                                color = ComicInk
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(Icons.Rounded.OpenInNew, null, tint = ComicInk, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected Checkpoint Info Card
            ComicCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = WarmWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedZone.startMeters.toInt()}m – ${selectedZone.endMeters.toInt()}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = PoliceBlue
                            )
                            Text(
                                text = selectedZone.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = ComicInk
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (progress.highestZoneReached >= selectedZone.index) TealPop else Color(0xFFE2E8F0),
                            border = BorderStroke(2.dp, ComicInk)
                        ) {
                            Text(
                                text = if (progress.highestZoneReached >= selectedZone.index) "REACHED" else "AHEAD",
                                style = MaterialTheme.typography.labelSmall,
                                color = ComicInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Watch out: ${selectedZone.hazardSummary}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralRush
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedZone.tip,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ComicInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ComicButton(
                onClick = onPlayStory,
                containerColor = SunsetOrange,
                contentColor = Color.White,
                testTag = "map_race_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_play),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}
