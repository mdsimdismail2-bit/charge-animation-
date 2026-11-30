package com.example.model

enum class ChargingEffect(
    val title: String,
    val bengaliTitle: String
) {
    LIQUID_WAVE("Liquid Wave", "তরঙ্গ"),
    NEON_RING("Neon Ring", "নিয়ন রিং"),
    PARTICLE_GLOW("Particle Glow", "কণা দ্যুতি")
}

enum class AccentTheme(val label: String) {
    CYBER_EMERALD("Emerald"),
    ELECTRIC_CYAN("Cyan"),
    PLASMA_AMBER("Amber"),
    ULTRAVIOLET("Violet"),
    SOLAR_ROSE("Rose")
}

enum class AlertLanguageMode(
    val chipLabel: String,
    val localeTag: String
) {
    BENGALI("বাংলা (bn-BD)", "bn-BD"),
    ENGLISH("English (en-US)", "en-US"),
    CUSTOM("Custom • কাস্টম", "bn-BD")
}

enum class ChargeStatus(
    val englishLabel: String,
    val bengaliLabel: String
) {
    CHARGING("CHARGING", "চার্জ হচ্ছে"),
    DISCHARGING("DISCHARGING", "চার্জ কমছে"),
    TARGET_REACHED("TARGET REACHED", "টার্গেট পূর্ণ")
}

data class HardwareBatterySnapshot(
    val levelPercent: Int = 64,
    val isCharging: Boolean = true,
    val currentMa: Int = 1800,
    val temperatureC: Float = 34.5f,
    val watts: Int = 25
)

data class ChargeUiState(
    val batteryPercent: Int = 64,
    val isCharging: Boolean = true,
    val isAutoSimulating: Boolean = true,
    val useRealBattery: Boolean = false,
    val selectedEffect: ChargingEffect = ChargingEffect.LIQUID_WAVE,
    val accentTheme: AccentTheme = AccentTheme.CYBER_EMERALD,
    val targetPercent: Int = 80,
    val languageMode: AlertLanguageMode = AlertLanguageMode.BENGALI,
    val alertMessage: String = defaultBengaliMessage(80),
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val alertTriggered: Boolean = false,
    val showAlertModal: Boolean = false,
    val chargingSpeedWatts: Int = 25,
    val currentMa: Int = 1800,
    val temperatureC: Float = 34.5f,
    val etaLabel: String = "14m to 80%",
    val ttsEngineReady: Boolean = false,
    val activeTtsLocaleLabel: String = "bn-BD Ready",
    val isSpeaking: Boolean = false
) {
    val status: ChargeStatus
        get() = when {
            isCharging && batteryPercent >= targetPercent -> ChargeStatus.TARGET_REACHED
            isCharging -> ChargeStatus.CHARGING
            else -> ChargeStatus.DISCHARGING
        }
}

fun Int.toBengaliDigits(): String {
    val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return toString().map { ch ->
        if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
    }.joinToString("")
}

fun defaultBengaliMessage(target: Int): String =
    "${target.toBengaliDigits()}% চার্জ হয়েছে, মোবাইল খুলতে পারেন"

fun defaultEnglishMessage(target: Int): String =
    "$target% charged, you can unplug your phone"
