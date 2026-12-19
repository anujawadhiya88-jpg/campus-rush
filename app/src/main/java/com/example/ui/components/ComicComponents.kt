package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ComicInk
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.WarmWhite

/**
 * Chunky Saturday-morning cartoon button with a solid comic ink border and tactile press-down offset shadow.
 */
@Composable
fun ComicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    shadowOffset: Dp = 4.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val currentOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) shadowOffset else 0.dp,
        label = "comic_btn_press"
    )
    val baseModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = baseModifier.defaultMinSize(minHeight = 52.dp, minWidth = 52.dp),
        contentAlignment = Alignment.Center
    ) {
        // Hard comic shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowOffset)
                .clip(shape)
                .background(ComicInk)
        )
        // Clickable foreground cap
        Row(
            modifier = Modifier
                .matchParentSize()
                .offset(y = currentOffset)
                .clip(shape)
                .background(if (enabled) containerColor else containerColor.copy(alpha = 0.55f))
                .border(BorderStroke(2.5.dp, ComicInk), shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = contentColor.copy(alpha = 0.25f)),
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmWhite,
    shadowOffset: Dp = 4.dp,
    cornerRadius: Dp = 22.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = shadowOffset)
                .clip(shape)
                .background(ComicInk)
        )
        Surface(
            modifier = Modifier.fillParentWidthCompat(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(2.5.dp, ComicInk)
        ) {
            content()
        }
    }
}

private fun Modifier.fillParentWidthCompat(): Modifier = this

@Composable
fun CoinPill(
    coins: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = WarmWhite,
        border = BorderStroke(2.5.dp, ComicInk)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(GoldCoin)
                    .border(1.5.dp, ComicInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = stringResource(R.string.cd_coin_icon),
                    tint = ComicInk,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ComicInk
            )
        }
    }
}

@Composable
fun KeyPill(
    keys: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = "key_pill_button"
) {
    val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier
    Surface(
        modifier = baseMod
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = WarmWhite,
        border = BorderStroke(2.5.dp, ComicInk)
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00E5FF))
                    .border(1.5.dp, ComicInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VpnKey,
                    contentDescription = stringResource(R.string.cd_key_icon),
                    tint = ComicInk,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = keys.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ComicInk
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF06D6A0))
                    .border(1.5.dp, ComicInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Get more keys",
                    tint = ComicInk,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun ComicCircleIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    containerColor: Color = WarmWhite,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier
    val cd = contentDescription
    Box(
        modifier = baseMod
            .size(48.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(2.5.dp, ComicInk, CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = cd },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
