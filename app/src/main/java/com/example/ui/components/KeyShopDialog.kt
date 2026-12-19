package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PaymentLedgerEntry
import com.example.model.TaxBreakdown
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CoralRush
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MangoYellow
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealPop
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.delay
import java.util.Locale

private enum class KeyShopTab(val label: String) {
    BUY("Buy Keys"),
    QR_PAY("UPI QR & Tax"),
    LEDGER("Ledger")
}

@Composable
fun KeyShopDialog(
    coins: Int,
    keys: Int,
    paymentLedger: List<PaymentLedgerEntry>,
    message: String?,
    onBuyTenKeys: (utrRef: String) -> Unit,
    onExchangeCoins: () -> Unit,
    onClearMessage: () -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(KeyShopTab.BUY) }
    var utrText by remember { mutableStateOf("") }
    val taxBreakdown = remember { TaxBreakdown.forGrossAmount(80.0) }

    LaunchedEffect(message) {
        if (message != null) {
            delay(2800)
            onClearMessage()
        }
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
                .widthIn(max = 460.dp)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            containerColor = WarmWhite,
            shadowOffset = 6.dp,
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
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
                                .background(ShieldCyan)
                                .border(2.5.dp, ComicInk, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.VpnKey, null, tint = ComicInk, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("REVIVAL KEY SHOP", style = MaterialTheme.typography.titleLarge, color = ComicInk)
                            Text("Restores all 4 Lifelines on revive", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF475569))
                        }
                    }
                    ComicCircleIconButton(
                        onClick = onDismiss,
                        contentDescription = "Close Key Shop",
                        testTag = "close_key_shop_button"
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = ComicInk)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Balance pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFE0F2FE),
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.VpnKey, null, tint = ComicInk, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$keys Keys", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(2.dp, ComicInk)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = ComicInk, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$coins Coins", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyShopTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) SunsetOrange else Color(0xFFF1F5F9),
                            border = BorderStroke(2.dp, ComicInk),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { activeTab = tab }
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) Color.White else ComicInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (activeTab) {
                    KeyShopTab.BUY -> {
                        // Pack 1: 10 Keys for ₹80 (opens UPI QR tab)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.horizontalGradient(listOf(MangoYellow, Color(0xFFFFD166))))
                                .border(2.5.dp, ComicInk, RoundedCornerShape(20.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = SunsetOrange,
                                            border = BorderStroke(1.5.dp, ComicInk)
                                        ) {
                                            Text(
                                                "UPI QR • GST INCL.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "10 Revival Keys",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ComicInk
                                        )
                                        Text(
                                            "Est. net payout: ₹${fmt(taxBreakdown.netPayoutInr)} after tax & fee",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ComicInk.copy(alpha = 0.8f)
                                        )
                                    }
                                    ComicButton(
                                        onClick = { activeTab = KeyShopTab.QR_PAY },
                                        containerColor = SunsetOrange,
                                        contentColor = Color.White,
                                        shadowOffset = 3.dp,
                                        testTag = "buy_10_keys_button",
                                        modifier = Modifier.width(104.dp).height(50.dp)
                                    ) {
                                        Icon(Icons.Rounded.QrCode2, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("₹80", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Pack 2: Exchange 1,000 Coins for 1 Key
                        val canExchange = coins >= 1000
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = if (canExchange) Color(0xFFCFFAF0) else Color(0xFFF1F5F9),
                            border = BorderStroke(2.5.dp, ComicInk)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.SwapHoriz, null, tint = ComicInk, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Coin Exchange", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0F766E))
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("1 Revival Key", style = MaterialTheme.typography.titleLarge, color = ComicInk)
                                    Text(
                                        if (canExchange) "Trade your coins now!" else "Need ${1000 - coins} more coins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF475569)
                                    )
                                }
                                ComicButton(
                                    onClick = onExchangeCoins,
                                    containerColor = if (canExchange) TealPop else GoldCoin.copy(alpha = 0.55f),
                                    contentColor = ComicInk,
                                    shadowOffset = 3.dp,
                                    testTag = "exchange_coins_key_button",
                                    modifier = Modifier.width(120.dp).height(50.dp)
                                ) {
                                    Icon(Icons.Rounded.MonetizationOn, null, tint = ComicInk, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("1000", style = MaterialTheme.typography.labelLarge, color = ComicInk)
                                }
                            }
                        }
                    }

                    KeyShopTab.QR_PAY -> {
                        // Payee PhonePe QR Image
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF101014),
                            border = BorderStroke(2.5.dp, ComicInk),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Pay ₹80 via PhonePe / UPI",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Image(
                                    painter = painterResource(id = R.drawable.img_payment_qr),
                                    contentDescription = "PhonePe payment QR for Anuj Awadhiya",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(210.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Payee: ANUJ AWADHIYA  •  Amount: ₹80.00",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tax, GST & Net Bank Settlement Estimator Card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFFF8EB),
                            border = BorderStroke(2.dp, ComicInk),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AccountBalance, null, tint = SunsetOrange, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Estimated Tax & Bank Settlement (₹80 Pack)",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = ComicInk
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                BreakdownRow("Gross Price (incl. GST)", "₹${fmt(taxBreakdown.grossAmountInr)}")
                                BreakdownRow("Taxable Base Value", "₹${fmt(taxBreakdown.taxableBaseInr)}")
                                BreakdownRow("CGST (9%)", "-₹${fmt(taxBreakdown.cgstInr)}")
                                BreakdownRow("SGST (9%)", "-₹${fmt(taxBreakdown.sgstInr)}")
                                BreakdownRow("Est. Gateway Fee (2%)", "-₹${fmt(taxBreakdown.gatewayFeeInr)}")
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = ComicInk.copy(alpha = 0.25f))
                                BreakdownRow(
                                    "Est. Net Payout to Bank",
                                    "₹${fmt(taxBreakdown.netPayoutInr)}",
                                    bold = true,
                                    valueColor = Color(0xFF059669)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Note: Automatic bank transfer, payment verification, and tax deduction require a regulated payment gateway backend (e.g., Razorpay / PhonePe Business) or Google Play Billing. Consult a CA for actual GST/tax filing.",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color(0xFF475569)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = utrText,
                            onValueChange = { input ->
                                utrText = input.filter { it.isDigit() }.take(12)
                            },
                            label = { Text("12-digit UPI UTR Ref (optional for demo)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ComicButton(
                            onClick = {
                                onBuyTenKeys(utrText)
                                utrText = ""
                            },
                            containerColor = TealPop,
                            contentColor = ComicInk,
                            testTag = "submit_qr_payment_button",
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(
                                "LOG PAYMENT & GET 10 KEYS (DEMO)",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = ComicInk
                            )
                        }
                    }

                    KeyShopTab.LEDGER -> {
                        val totalGross = paymentLedger.sumOf { it.grossAmountInr }
                        val totalGst = paymentLedger.sumOf { it.gstInr }
                        val totalNet = paymentLedger.sumOf { it.netPayoutInr }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFE0F2FE),
                            border = BorderStroke(2.dp, ComicInk),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                LedgerStat("GROSS", "₹${fmt(totalGross)}")
                                LedgerStat("EST. GST", "₹${fmt(totalGst)}")
                                LedgerStat("EST. NET", "₹${fmt(totalNet)}")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (paymentLedger.isEmpty()) {
                            Column(
                                modifier = Modifier.padding(vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.ReceiptLong, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(38.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "No QR orders logged yet.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF475569)
                                )
                                Text(
                                    "Demo orders with tax & estimated payout breakdowns appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            paymentLedger.forEach { entry ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = WarmWhite,
                                    border = BorderStroke(2.dp, ComicInk),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(entry.packLabel, style = MaterialTheme.typography.labelLarge, color = ComicInk)
                                            Text("₹${fmt(entry.grossAmountInr)}", style = MaterialTheme.typography.labelLarge, color = SunsetOrange)
                                        }
                                        Text(
                                            "${entry.timestampLabel} • UTR: ${entry.utrRef}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF64748B)
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            "GST: ₹${fmt(entry.gstInr)} • Fee: ₹${fmt(entry.gatewayFeeInr)} • Est. Net: ₹${fmt(entry.netPayoutInr)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF059669)
                                        )
                                        Text(
                                            entry.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralRush
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = message != null, enter = fadeIn(), exit = fadeOut()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TealPop,
                        border = BorderStroke(2.dp, ComicInk),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(
                            text = message ?: "",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = ComicInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = ComicInk
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp) else MaterialTheme.typography.bodyMedium,
            color = ComicInk
        )
        Text(
            value,
            style = if (bold) MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp) else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun LedgerStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = ComicInk)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
    }
}

private fun fmt(v: Double): String = String.format(Locale.US, "%.2f", v)
