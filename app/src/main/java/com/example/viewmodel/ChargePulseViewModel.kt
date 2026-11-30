package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AlertAudioManager
import com.example.data.ChargePreferencesRepository
import com.example.data.DeviceBatteryMonitor
import com.example.model.AccentTheme
import com.example.model.AlertLanguageMode
import com.example.model.ChargeUiState
import com.example.model.ChargingEffect
import com.example.model.HardwareBatterySnapshot
import com.example.model.defaultBengaliMessage
import com.example.model.defaultEnglishMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ChargePulseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ChargePreferencesRepository(application)
    private val batteryMonitor = DeviceBatteryMonitor(application)
    private val audioManager = AlertAudioManager(application)

    private val _uiState = MutableStateFlow(ChargeUiState())
    val uiState: StateFlow<ChargeUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null
    private var hardwareSnapshot = HardwareBatterySnapshot()

    init {
        observePreferences()
        observeTtsStatus()
        observeHardwareBattery()
        startSimulationLoop()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { saved ->
                _uiState.update { current ->
                    val updated = current.copy(
                        targetPercent = saved.targetPercent,
                        selectedEffect = saved.selectedEffect,
                        accentTheme = saved.accentTheme,
                        languageMode = saved.languageMode,
                        alertMessage = saved.alertMessage,
                        soundEnabled = saved.soundEnabled,
                        voiceEnabled = saved.voiceEnabled
                    )
                    applySimulatedTelemetry(updated)
                }
            }
        }
    }

    private fun observeTtsStatus() {
        viewModelScope.launch {
            audioManager.ttsStatus.collect { tts ->
                _uiState.update {
                    it.copy(
                        ttsEngineReady = tts.ready,
                        activeTtsLocaleLabel = tts.activeLocaleLabel,
                        isSpeaking = tts.isSpeaking
                    )
                }
            }
        }
    }

    private fun observeHardwareBattery() {
        viewModelScope.launch {
            batteryMonitor.observeHardwareBattery().collect { snapshot ->
                hardwareSnapshot = snapshot
                if (_uiState.value.useRealBattery) {
                    applyHardwareSnapshot(snapshot)
                }
            }
        }
    }

    private fun startSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                val stepDelay = if (state.isCharging) 950L else 1350L
                delay(stepDelay)
                val latest = _uiState.value
                if (!latest.useRealBattery && latest.isAutoSimulating) {
                    if (latest.isCharging && latest.batteryPercent < 100) {
                        setSimulatedBatteryPercent(latest.batteryPercent + 1, fromAutoTick = true)
                    } else if (!latest.isCharging && latest.batteryPercent > 5) {
                        setSimulatedBatteryPercent(latest.batteryPercent - 1, fromAutoTick = true)
                    }
                }
            }
        }
    }

    fun setSimulatedBatteryPercent(percent: Int, fromAutoTick: Boolean = false) {
        val clamped = percent.coerceIn(0, 100)
        var shouldTriggerAlert = false

        _uiState.update { current ->
            if (current.useRealBattery) return@update current
            val droppedBelowTarget = clamped < current.targetPercent
            val nextAlertTriggered = if (droppedBelowTarget) false else current.alertTriggered

            if (current.isCharging && clamped >= current.targetPercent && !nextAlertTriggered) {
                shouldTriggerAlert = true
            }

            val updated = current.copy(
                batteryPercent = clamped,
                alertTriggered = if (shouldTriggerAlert) true else nextAlertTriggered,
                showAlertModal = if (shouldTriggerAlert) true else current.showAlertModal
            )
            applySimulatedTelemetry(updated)
        }

        if (shouldTriggerAlert) {
            fireAudioAndVoiceAlert()
        } else if (!fromAutoTick && clamped < _uiState.value.targetPercent) {
            // Silently re-armed below target
        }
    }

    fun toggleCharging(isCharging: Boolean) {
        var shouldTriggerAlert = false
        _uiState.update { current ->
            if (current.useRealBattery) return@update current
            val nextTriggered = if (!isCharging && current.batteryPercent < current.targetPercent) {
                false
            } else {
                current.alertTriggered
            }
            if (isCharging && current.batteryPercent >= current.targetPercent && !nextTriggered) {
                shouldTriggerAlert = true
            }
            val updated = current.copy(
                isCharging = isCharging,
                alertTriggered = if (shouldTriggerAlert) true else nextTriggered,
                showAlertModal = if (shouldTriggerAlert) true else current.showAlertModal
            )
            applySimulatedTelemetry(updated)
        }
        if (shouldTriggerAlert) {
            fireAudioAndVoiceAlert()
        }
    }

    fun toggleAutoSimulation(enabled: Boolean) {
        _uiState.update { it.copy(isAutoSimulating = enabled) }
    }

    fun toggleRealBatteryMode(useReal: Boolean) {
        if (useReal) {
            applyHardwareSnapshot(hardwareSnapshot, forceEnable = true)
        } else {
            _uiState.update { current ->
                applySimulatedTelemetry(current.copy(useRealBattery = false))
            }
        }
    }

    private fun applyHardwareSnapshot(snapshot: HardwareBatterySnapshot, forceEnable: Boolean = false) {
        var shouldTriggerAlert = false
        _uiState.update { current ->
            val enabled = forceEnable || current.useRealBattery
            if (!enabled) return@update current
            val droppedBelow = snapshot.levelPercent < current.targetPercent
            val nextTriggered = if (droppedBelow) false else current.alertTriggered
            if (snapshot.isCharging && snapshot.levelPercent >= current.targetPercent && !nextTriggered) {
                shouldTriggerAlert = true
            }
            val eta = computeEtaLabel(
                percent = snapshot.levelPercent,
                target = current.targetPercent,
                isCharging = snapshot.isCharging,
                watts = snapshot.watts.coerceAtLeast(10)
            )
            current.copy(
                useRealBattery = true,
                batteryPercent = snapshot.levelPercent,
                isCharging = snapshot.isCharging,
                chargingSpeedWatts = snapshot.watts,
                currentMa = snapshot.currentMa,
                temperatureC = snapshot.temperatureC,
                etaLabel = eta,
                alertTriggered = if (shouldTriggerAlert) true else nextTriggered,
                showAlertModal = if (shouldTriggerAlert) true else current.showAlertModal
            )
        }
        if (shouldTriggerAlert) {
            fireAudioAndVoiceAlert()
        }
    }

    fun selectEffect(effect: ChargingEffect) {
        _uiState.update { it.copy(selectedEffect = effect) }
        viewModelScope.launch { prefsRepo.updateEffect(effect) }
    }

    fun selectAccentTheme(theme: AccentTheme) {
        _uiState.update { it.copy(accentTheme = theme) }
        viewModelScope.launch { prefsRepo.updateAccentTheme(theme) }
    }

    fun updateTargetPercent(target: Int) {
        val clamped = target.coerceIn(1, 100)
        var shouldTriggerAlert = false
        var nextMessage = _uiState.value.alertMessage

        _uiState.update { current ->
            val oldTarget = current.targetPercent
            nextMessage = when (current.languageMode) {
                AlertLanguageMode.BENGALI -> {
                    if (current.alertMessage == defaultBengaliMessage(oldTarget) || current.alertMessage.isBlank()) {
                        defaultBengaliMessage(clamped)
                    } else {
                        current.alertMessage
                    }
                }
                AlertLanguageMode.ENGLISH -> {
                    if (current.alertMessage == defaultEnglishMessage(oldTarget) || current.alertMessage.isBlank()) {
                        defaultEnglishMessage(clamped)
                    } else {
                        current.alertMessage
                    }
                }
                AlertLanguageMode.CUSTOM -> current.alertMessage
            }

            val rearmed = current.batteryPercent < clamped
            val triggered = if (rearmed) false else current.alertTriggered
            if (current.isCharging && current.batteryPercent >= clamped && !triggered) {
                shouldTriggerAlert = true
            }

            val updated = current.copy(
                targetPercent = clamped,
                alertMessage = nextMessage,
                alertTriggered = if (triggered || shouldTriggerAlert) true else false,
                showAlertModal = if (shouldTriggerAlert) true else current.showAlertModal
            )
            if (updated.useRealBattery) updated else applySimulatedTelemetry(updated)
        }

        viewModelScope.launch {
            prefsRepo.updateTargetPercent(clamped)
            prefsRepo.updateAlertMessage(nextMessage)
        }
        if (shouldTriggerAlert) {
            fireAudioAndVoiceAlert()
        }
    }

    fun selectLanguageMode(mode: AlertLanguageMode) {
        val target = _uiState.value.targetPercent
        val updatedMessage = when (mode) {
            AlertLanguageMode.BENGALI -> defaultBengaliMessage(target)
            AlertLanguageMode.ENGLISH -> defaultEnglishMessage(target)
            AlertLanguageMode.CUSTOM -> _uiState.value.alertMessage
        }
        _uiState.update {
            it.copy(
                languageMode = mode,
                alertMessage = updatedMessage
            )
        }
        viewModelScope.launch {
            prefsRepo.updateLanguageAndMessage(mode, updatedMessage)
        }
    }

    fun updateAlertMessage(message: String) {
        val target = _uiState.value.targetPercent
        val inferredMode = when {
            message == defaultBengaliMessage(target) -> AlertLanguageMode.BENGALI
            message == defaultEnglishMessage(target) -> AlertLanguageMode.ENGLISH
            else -> AlertLanguageMode.CUSTOM
        }
        _uiState.update {
            it.copy(
                alertMessage = message,
                languageMode = inferredMode
            )
        }
        viewModelScope.launch {
            prefsRepo.updateLanguageAndMessage(inferredMode, message)
        }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        _uiState.update { it.copy(soundEnabled = enabled) }
        viewModelScope.launch { prefsRepo.updateSoundEnabled(enabled) }
    }

    fun toggleVoiceEnabled(enabled: Boolean) {
        _uiState.update { it.copy(voiceEnabled = enabled) }
        viewModelScope.launch { prefsRepo.updateVoiceEnabled(enabled) }
    }

    fun testVoiceAlert() {
        _uiState.update {
            it.copy(
                alertTriggered = true,
                showAlertModal = true
            )
        }
        fireAudioAndVoiceAlert(forceVoiceOrSound = true)
    }

    fun resetAlert() {
        audioManager.stopSpeaking()
        _uiState.update {
            it.copy(
                alertTriggered = false,
                showAlertModal = false
            )
        }
    }

    fun dismissAlertModal() {
        _uiState.update { it.copy(showAlertModal = false) }
    }

    private fun fireAudioAndVoiceAlert(forceVoiceOrSound: Boolean = false) {
        val state = _uiState.value
        val playSound = state.soundEnabled || (forceVoiceOrSound && !state.voiceEnabled)
        val speakVoice = state.voiceEnabled || forceVoiceOrSound
        audioManager.triggerAlert(
            message = state.alertMessage,
            languageMode = state.languageMode,
            playSound = playSound,
            speakVoice = speakVoice,
            fallbackEnglishMessage = defaultEnglishMessage(state.targetPercent)
        )
    }

    private fun applySimulatedTelemetry(state: ChargeUiState): ChargeUiState {
        if (state.useRealBattery) return state
        val pct = state.batteryPercent
        val (watts, ma, temp) = if (state.isCharging) {
            when {
                pct < 50 -> Triple(33, 2450 + ((50 - pct) * 8), 35.8f + (pct * 0.02f))
                pct < 80 -> Triple(25, 1800 + ((80 - pct) * 12), 34.5f + ((pct - 50) * 0.03f))
                pct < 95 -> Triple(14, 980 + ((95 - pct) * 20), 33.4f - ((pct - 80) * 0.04f))
                else -> Triple(5, 320, 31.8f)
            }
        } else {
            Triple(0, -340 - ((100 - pct) * 2), 30.6f + (pct * 0.01f))
        }
        val roundedTemp = (temp * 10f).roundToInt() / 10f
        val eta = computeEtaLabel(pct, state.targetPercent, state.isCharging, watts.coerceAtLeast(5))
        return state.copy(
            chargingSpeedWatts = watts,
            currentMa = ma,
            temperatureC = roundedTemp,
            etaLabel = eta
        )
    }

    private fun computeEtaLabel(
        percent: Int,
        target: Int,
        isCharging: Boolean,
        watts: Int
    ): String {
        if (!isCharging) {
            val hours = ((percent / 100f) * 11.5f).coerceAtLeast(0.4f)
            return if (hours >= 1f) {
                String.format("%.1fh left", hours)
            } else {
                "${(hours * 60).roundToInt()}m left"
            }
        }
        if (percent >= 100) return "Fully Charged"
        val remainingToTarget = (target - percent).coerceAtLeast(0)
        val remainingToFull = (100 - percent).coerceAtLeast(0)
        val speedFactor = (25f / watts.coerceAtLeast(5)).coerceIn(0.6f, 2.5f)
        return if (remainingToTarget > 0) {
            val mins = (remainingToTarget * 0.88f * speedFactor).roundToInt().coerceAtLeast(1)
            "${mins}m to $target%"
        } else {
            val mins = (remainingToFull * 1.15f * speedFactor).roundToInt().coerceAtLeast(1)
            "${mins}m to 100%"
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
        audioManager.shutdown()
    }
}
