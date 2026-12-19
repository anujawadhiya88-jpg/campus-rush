package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ComicInk
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

const val DEFAULT_APP_SHARE_URL =
    "https://ais-pre-rgxnq2dccfgpb6qsr6kt7x-940760944144.asia-southeast1.run.app"

/**
 * Generates a real scannable QR code bitmap using ZXing.
 * Strictly validates that user-provided custom URLs use http/https before encoding.
 */
private fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) return null
    return runCatching {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1
        )
        val matrix = QRCodeWriter().encode(trimmed, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bmp
    }.getOrNull()
}

private fun isValidHttpsUrl(url: String): Boolean {
    val trimmed = url.trim()
    return trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
}

@Composable
fun InstallQrDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf(DEFAULT_APP_SHARE_URL) }
    val validUrl = isValidHttpsUrl(urlInput)
    val qrBitmap = remember(urlInput) {
        if (validUrl) generateQrBitmap(urlInput.trim(), 512) else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC61E1B2E)),
        contentAlignment = Alignment.Center
    ) {
        ComicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            containerColor = WarmWhite,
            shadowOffset = 6.dp,
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MangoYellow)
                                .border(2.5.dp, ComicInk, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.QrCode2, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("INSTALL & SHARE QR", style = MaterialTheme.typography.titleLarge, color = ComicInk)
                            Text("Scan to open or install Campus Rush", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF475569))
                        }
                    }
                    ComicCircleIconButton(
                        onClick = onDismiss,
                        contentDescription = "Close Install QR",
                        testTag = "close_install_qr_button"
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = ComicInk)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, ComicInk)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Scannable QR code for installing or opening Campus Rush",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(220.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Enter a valid https:// link\nto generate QR code",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MangoYellow,
                            border = BorderStroke(1.5.dp, ComicInk)
                        ) {
                            Text(
                                "CAMPUS RUSH • ANDROID APP",
                                style = MaterialTheme.typography.labelSmall,
                                color = ComicInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it.take(300) },
                    label = { Text("App / APK Download URL") },
                    supportingText = {
                        Text(
                            if (validUrl) "Swap with your Play Store or hosted APK link anytime."
                            else "Link must start with https:// or http://",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    },
                    singleLine = true,
                    isError = !validUrl,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComicButton(
                        onClick = {
                            if (validUrl) {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Campus Rush Link", urlInput.trim()))
                                Toast.makeText(context, "Link copied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = validUrl,
                        containerColor = MangoYellow,
                        contentColor = ComicInk,
                        testTag = "copy_install_link_button",
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = ComicInk, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("COPY", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                    }
                    ComicButton(
                        onClick = {
                            if (validUrl) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Play Campus Rush!")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Check out Campus Rush — ride from home to Gyan Ganga College of Excellence! ${urlInput.trim()}"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Campus Rush"))
                            }
                        },
                        enabled = validUrl,
                        containerColor = TealPop,
                        contentColor = ComicInk,
                        testTag = "share_install_link_button",
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = ComicInk, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHARE", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Tip: Export an APK/AAB from AI Studio Settings → upload to Google Play or a host → paste that link above to share an install QR.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))
                ComicButton(
                    onClick = onDismiss,
                    containerColor = SunsetOrange,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("DONE", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }
}
