package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioEngine
import com.example.data.ProgressRepository
import com.example.model.AppScreen
import com.example.model.CustomOption
import com.example.model.CustomizationCategory
import com.example.model.GameMode
import com.example.model.PlayerProgress
import com.example.model.RunSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)
    val audioEngine = GameAudioEngine()

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProgress()
    )

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedMode = MutableStateFlow(GameMode.STORY_TO_COLLEGE)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _garageMessage = MutableStateFlow<String?>(null)
    val garageMessage: StateFlow<String?> = _garageMessage.asStateFlow()

    private val _showKeyShop = MutableStateFlow(false)
    val showKeyShop: StateFlow<Boolean> = _showKeyShop.asStateFlow()

    private val _keyShopMessage = MutableStateFlow<String?>(null)
    val keyShopMessage: StateFlow<String?> = _keyShopMessage.asStateFlow()

    private val _preferLandscape = MutableStateFlow(false)
    val preferLandscape: StateFlow<Boolean> = _preferLandscape.asStateFlow()

    private val _showInstallQr = MutableStateFlow(false)
    val showInstallQr: StateFlow<Boolean> = _showInstallQr.asStateFlow()

    init {
        viewModelScope.launch {
            progress.collect { p ->
                audioEngine.soundEnabled = p.soundEnabled
            }
        }
    }

    fun startGame(mode: GameMode) {
        _selectedMode.value = mode
        _currentScreen.value = AppScreen.GAME
    }

    fun navigateTo(screen: AppScreen) {
        _garageMessage.value = null
        _currentScreen.value = screen
    }

    fun navigateBack() {
        _garageMessage.value = null
        _currentScreen.value = AppScreen.HOME
    }

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        audioEngine.soundEnabled = next
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun toggleRotation() {
        _preferLandscape.value = !_preferLandscape.value
    }

    fun openKeyShop() {
        _keyShopMessage.value = null
        _showKeyShop.value = true
    }

    fun closeKeyShop() {
        _showKeyShop.value = false
        _keyShopMessage.value = null
    }

    fun openInstallQr() {
        _showInstallQr.value = true
    }

    fun closeInstallQr() {
        _showInstallQr.value = false
    }

    fun clearKeyShopMessage() {
        _keyShopMessage.value = null
    }

    fun buyTenKeysPack(utrInput: String = "") {
        val trimmed = utrInput.trim()
        if (trimmed.isNotEmpty() && !trimmed.matches(Regex("^\\d{12}$"))) {
            _keyShopMessage.value = "Enter a valid 12-digit UPI UTR number (or leave blank for demo)."
            return
        }
        val ref = trimmed.ifEmpty { "DEMO" }
        viewModelScope.launch {
            repository.addPurchasedKeys(amount = 10, utrRef = ref)
            audioEngine.playKeyPurchased()
            _keyShopMessage.value = if (ref == "DEMO") {
                "Added 10 Keys! (Demo ledger recorded — Est. net payout ₹66.20)"
            } else {
                "Added 10 Keys! UTR $ref logged as pending verification."
            }
        }
    }

    fun exchangeCoinsForKey() {
        viewModelScope.launch {
            val ok = repository.exchangeCoinsForKey(coinCost = 1000, keysToAdd = 1)
            if (ok) {
                audioEngine.playKeyPurchased()
                _keyShopMessage.value = "Exchanged 1,000 coins for 1 Key!"
            } else {
                val needed = (1000 - progress.value.coins).coerceAtLeast(1)
                _keyShopMessage.value = "Need $needed more coins to exchange!"
            }
        }
    }

    fun spendKeyToRevive(onRevived: () -> Unit) {
        viewModelScope.launch {
            val spent = repository.spendRevivalKey()
            if (spent) {
                audioEngine.playRevive()
                onRevived()
            } else {
                openKeyShop()
            }
        }
    }

    fun recordRunResult(summary: RunSummary) {
        viewModelScope.launch {
            repository.recordRun(summary)
        }
    }

    fun selectOrPurchase(category: CustomizationCategory, option: CustomOption) {
        val current = progress.value
        val isUnlocked = option.id in current.unlockedIds
        val updatedLoadout = current.loadout.withOption(category, option.id)

        if (isUnlocked) {
            viewModelScope.launch {
                repository.saveLoadout(updatedLoadout)
                if (category == CustomizationCategory.HORN) {
                    audioEngine.playHorn(option.id)
                } else {
                    audioEngine.playCoin()
                }
            }
            _garageMessage.value = "${option.label} equipped!"
        } else if (current.coins >= option.cost) {
            viewModelScope.launch {
                val ok = repository.unlockAndEquip(option.id, option.cost, updatedLoadout)
                if (ok) {
                    if (category == CustomizationCategory.HORN) {
                        audioEngine.playHorn(option.id)
                    } else {
                        audioEngine.playPowerUp()
                    }
                    _garageMessage.value = "Unlocked ${option.label}!"
                }
            }
        } else {
            val need = option.cost - current.coins
            _garageMessage.value = "Need $need more coins to unlock ${option.label}"
        }
    }

    fun clearGarageMessage() {
        _garageMessage.value = null
    }
}
