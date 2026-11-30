package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ChargePulseScreen
import com.example.ui.theme.ChargePulseTheme
import com.example.viewmodel.ChargePulseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: ChargePulseViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ChargePulseTheme(accentTheme = uiState.accentTheme) {
                ChargePulseScreen(
                    uiState = uiState,
                    onSelectEffect = viewModel::selectEffect,
                    onSelectAccentTheme = viewModel::selectAccentTheme,
                    onBatteryPercentChange = viewModel::setSimulatedBatteryPercent,
                    onToggleCharging = viewModel::toggleCharging,
                    onToggleAutoSimulation = viewModel::toggleAutoSimulation,
                    onToggleRealBattery = viewModel::toggleRealBatteryMode,
                    onTargetPercentChange = viewModel::updateTargetPercent,
                    onLanguageModeSelected = viewModel::selectLanguageMode,
                    onAlertMessageChange = viewModel::updateAlertMessage,
                    onToggleSound = viewModel::toggleSoundEnabled,
                    onToggleVoice = viewModel::toggleVoiceEnabled,
                    onTestVoiceAlert = viewModel::testVoiceAlert,
                    onResetAlert = viewModel::resetAlert,
                    onDismissAlertModal = viewModel::dismissAlertModal
                )
            }
        }
    }
}
