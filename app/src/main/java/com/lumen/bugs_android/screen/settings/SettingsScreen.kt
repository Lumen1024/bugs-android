package com.lumen.bugs_android.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumen.bugs_android.R
import com.lumen.bugs_android.model.GameSettings
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreenRoot(
    modifier: Modifier = Modifier,
    viewModel: SettingsScreenViewModel = koinViewModel(),
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        onUpdate = viewModel::update,
        modifier = modifier,
    )
}

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onUpdate: ((GameSettings) -> GameSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SettingSlider(
            label = stringResource(R.string.setting_game_speed),
            value = settings.gameSpeed,
            valueRange = 0.5f..2f,
            steps = 14,
            valueText = { "%.1f×".format(it) },
            onValueChange = { value -> onUpdate { it.copy(gameSpeed = value) } },
        )
        SettingSlider(
            label = stringResource(R.string.setting_max_bugs),
            value = settings.maxBugsCount.toFloat(),
            valueRange = 1f..50f,
            steps = 48,
            valueText = { "${it.roundToInt()} шт" },
            onValueChange = { value -> onUpdate { it.copy(maxBugsCount = value.roundToInt()) } },
        )
        SettingSlider(
            label = stringResource(R.string.setting_bonus_interval),
            value = settings.bonusIntervalSeconds.toFloat(),
            valueRange = 1f..30f,
            steps = 28,
            valueText = { "${it.roundToInt()} с" },
            onValueChange = { value -> onUpdate { it.copy(bonusIntervalSeconds = value.roundToInt()) } },
        )
        SettingSlider(
            label = stringResource(R.string.setting_round_duration),
            value = settings.roundDurationSeconds.toFloat(),
            valueRange = 15f..300f,
            steps = 56,
            valueText = { "${it.roundToInt()} с" },
            onValueChange = { value -> onUpdate { it.copy(roundDurationSeconds = value.roundToInt()) } },
        )
    }
}
