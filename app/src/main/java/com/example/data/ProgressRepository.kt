package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomizationCatalog
import com.example.model.PaymentLedgerEntry
import com.example.model.PlayerProgress
import com.example.model.RiderLoadout
import com.example.model.RunSummary
import com.example.model.TaxBreakdown
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.campusRushDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "campus_rush_prefs"
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val REVIVAL_KEYS = intPreferencesKey("revival_keys")
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_TIME = floatPreferencesKey("best_time")
        val HIGHEST_ZONE = intPreferencesKey("highest_zone")
        val COMPLETED_JOURNEYS = intPreferencesKey("completed_journeys")
        val BEST_STARS = intPreferencesKey("best_stars")
        val UNLOCKED_IDS = stringSetPreferencesKey("unlocked_ids")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")

        val RIDER_ID = stringPreferencesKey("rider_id")
        val HELMET_ID = stringPreferencesKey("helmet_id")
        val OUTFIT_ID = stringPreferencesKey("outfit_id")
        val BAG_ID = stringPreferencesKey("bag_id")
        val BIKE_ID = stringPreferencesKey("bike_id")
        val PAINT_ID = stringPreferencesKey("paint_id")
        val HORN_ID = stringPreferencesKey("horn_id")
        val PAYMENT_LEDGER = stringPreferencesKey("payment_ledger")
    }

    val progressFlow: Flow<PlayerProgress> = context.campusRushDataStore.data.map { prefs ->
        val storedUnlocked = prefs[Keys.UNLOCKED_IDS] ?: emptySet()
        PlayerProgress(
            coins = prefs[Keys.COINS] ?: 120,
            revivalKeys = prefs[Keys.REVIVAL_KEYS] ?: 2,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            bestTimeSeconds = prefs[Keys.BEST_TIME] ?: 0f,
            highestZoneReached = prefs[Keys.HIGHEST_ZONE] ?: 0,
            completedJourneys = prefs[Keys.COMPLETED_JOURNEYS] ?: 0,
            bestStars = prefs[Keys.BEST_STARS] ?: 0,
            unlockedIds = CustomizationCatalog.freeStarterIds + storedUnlocked,
            loadout = RiderLoadout(
                riderId = prefs[Keys.RIDER_ID] ?: "rider_alex",
                helmetId = prefs[Keys.HELMET_ID] ?: "helmet_teal",
                outfitId = prefs[Keys.OUTFIT_ID] ?: "outfit_coral",
                bagId = prefs[Keys.BAG_ID] ?: "bag_canvas",
                bikeId = prefs[Keys.BIKE_ID] ?: "bike_commuter",
                paintId = prefs[Keys.PAINT_ID] ?: "paint_orange",
                hornId = prefs[Keys.HORN_ID] ?: "horn_peep"
            ),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            paymentLedger = decodeLedger(prefs[Keys.PAYMENT_LEDGER])
        )
    }

    suspend fun recordRun(summary: RunSummary) {
        context.campusRushDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 120
            val bonusCoins = if (summary.victory) 80 + summary.stars * 20 else 0
            prefs[Keys.COINS] = currentCoins + summary.coinsCollected + bonusCoins

            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (summary.score > currentBest) {
                prefs[Keys.BEST_SCORE] = summary.score
            }

            val currentHighestZone = prefs[Keys.HIGHEST_ZONE] ?: 0
            if (summary.zoneReached.index > currentHighestZone) {
                prefs[Keys.HIGHEST_ZONE] = summary.zoneReached.index
            }

            if (summary.victory) {
                val currentCompleted = prefs[Keys.COMPLETED_JOURNEYS] ?: 0
                prefs[Keys.COMPLETED_JOURNEYS] = currentCompleted + 1

                val currentBestTime = prefs[Keys.BEST_TIME] ?: 0f
                if (currentBestTime <= 0f || summary.timeSeconds < currentBestTime) {
                    prefs[Keys.BEST_TIME] = summary.timeSeconds
                }

                val currentBestStars = prefs[Keys.BEST_STARS] ?: 0
                if (summary.stars > currentBestStars) {
                    prefs[Keys.BEST_STARS] = summary.stars
                }
            }
        }
    }

    suspend fun saveLoadout(loadout: RiderLoadout) {
        context.campusRushDataStore.edit { prefs ->
            prefs[Keys.RIDER_ID] = loadout.riderId
            prefs[Keys.HELMET_ID] = loadout.helmetId
            prefs[Keys.OUTFIT_ID] = loadout.outfitId
            prefs[Keys.BAG_ID] = loadout.bagId
            prefs[Keys.BIKE_ID] = loadout.bikeId
            prefs[Keys.PAINT_ID] = loadout.paintId
            prefs[Keys.HORN_ID] = loadout.hornId
        }
    }

    suspend fun unlockAndEquip(itemId: String, cost: Int, newLoadout: RiderLoadout): Boolean {
        var success = false
        context.campusRushDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 120
            val unlocked = (prefs[Keys.UNLOCKED_IDS] ?: emptySet()) + CustomizationCatalog.freeStarterIds
            if (itemId in unlocked || currentCoins >= cost) {
                if (itemId !in unlocked) {
                    prefs[Keys.COINS] = (currentCoins - cost).coerceAtLeast(0)
                    prefs[Keys.UNLOCKED_IDS] = unlocked + itemId
                }
                prefs[Keys.RIDER_ID] = newLoadout.riderId
                prefs[Keys.HELMET_ID] = newLoadout.helmetId
                prefs[Keys.OUTFIT_ID] = newLoadout.outfitId
                prefs[Keys.BAG_ID] = newLoadout.bagId
                prefs[Keys.BIKE_ID] = newLoadout.bikeId
                prefs[Keys.PAINT_ID] = newLoadout.paintId
                prefs[Keys.HORN_ID] = newLoadout.hornId
                success = true
            }
        }
        return success
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.campusRushDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun addPurchasedKeys(amount: Int = 10, utrRef: String = "DEMO") {
        val breakdown = TaxBreakdown.forGrossAmount(80.0)
        val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        val safeUtr = utrRef.filter { it.isLetterOrDigit() }.take(16).ifBlank { "DEMO" }
        val entry = PaymentLedgerEntry(
            id = UUID.randomUUID().toString().take(8),
            timestampLabel = dateFormat.format(Date()),
            packLabel = "$amount Revival Keys",
            keysAdded = amount,
            grossAmountInr = breakdown.grossAmountInr,
            taxableBaseInr = breakdown.taxableBaseInr,
            gstInr = breakdown.totalGstInr,
            gatewayFeeInr = breakdown.gatewayFeeInr,
            netPayoutInr = breakdown.netPayoutInr,
            utrRef = safeUtr,
            status = "Pending Verification (Demo)"
        )
        context.campusRushDataStore.edit { prefs ->
            val currentKeys = prefs[Keys.REVIVAL_KEYS] ?: 2
            prefs[Keys.REVIVAL_KEYS] = currentKeys + amount
            val updatedLedger = (listOf(entry) + decodeLedger(prefs[Keys.PAYMENT_LEDGER])).take(25)
            prefs[Keys.PAYMENT_LEDGER] = encodeLedger(updatedLedger)
        }
    }

    private fun encodeLedger(entries: List<PaymentLedgerEntry>): String {
        return entries.joinToString("\n") { e ->
            listOf(
                e.id,
                e.timestampLabel.replace("|", " "),
                e.packLabel.replace("|", " "),
                e.keysAdded.toString(),
                e.grossAmountInr.toString(),
                e.taxableBaseInr.toString(),
                e.gstInr.toString(),
                e.gatewayFeeInr.toString(),
                e.netPayoutInr.toString(),
                e.utrRef.replace("|", ""),
                e.status.replace("|", " ")
            ).joinToString("|")
        }
    }

    private fun decodeLedger(raw: String?): List<PaymentLedgerEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 11) return@mapNotNull null
            runCatching {
                PaymentLedgerEntry(
                    id = parts[0],
                    timestampLabel = parts[1],
                    packLabel = parts[2],
                    keysAdded = parts[3].toInt(),
                    grossAmountInr = parts[4].toDouble(),
                    taxableBaseInr = parts[5].toDouble(),
                    gstInr = parts[6].toDouble(),
                    gatewayFeeInr = parts[7].toDouble(),
                    netPayoutInr = parts[8].toDouble(),
                    utrRef = parts[9],
                    status = parts[10]
                )
            }.getOrNull()
        }
    }

    suspend fun exchangeCoinsForKey(coinCost: Int = 1000, keysToAdd: Int = 1): Boolean {
        var exchanged = false
        context.campusRushDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 120
            if (currentCoins >= coinCost) {
                prefs[Keys.COINS] = currentCoins - coinCost
                val currentKeys = prefs[Keys.REVIVAL_KEYS] ?: 2
                prefs[Keys.REVIVAL_KEYS] = currentKeys + keysToAdd
                exchanged = true
            }
        }
        return exchanged
    }

    suspend fun spendRevivalKey(): Boolean {
        var spent = false
        context.campusRushDataStore.edit { prefs ->
            val currentKeys = prefs[Keys.REVIVAL_KEYS] ?: 2
            if (currentKeys > 0) {
                prefs[Keys.REVIVAL_KEYS] = currentKeys - 1
                spent = true
            }
        }
        return spent
    }
}
