/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.versions

import android.os.Build
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import com.movtery.zalithlauncher.ui.components.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.movtery.zalithlauncher.ui.components.liquidGlassActive
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.control.ControlManager
import com.movtery.zalithlauncher.game.multirt.RuntimesManager
import com.movtery.zalithlauncher.game.plugin.driver.DriverPluginManager
import com.movtery.zalithlauncher.game.renderer.ConfigurableRenderer
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.support.touch_controller.VibrationHandler
import com.movtery.zalithlauncher.game.version.installed.GraphicsApi
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionConfig
import com.movtery.zalithlauncher.ui.screens.content.settings.RendererConfigDialog
import com.movtery.zalithlauncher.ui.screens.content.versions.elements.StatefulVersionConfig
import com.movtery.zalithlauncher.utils.string.isNotEmptyOrBlank
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import androidx.compose.runtime.DisposableEffect
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.setting.unit.getOrMin
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.GlassLazyColumn
import com.movtery.zalithlauncher.ui.components.GlassLazyScope
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.IDItem
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.MemoryPreview
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrophoneCheckOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.MicrophoneCheckState
import com.movtery.zalithlauncher.ui.screens.content.settings.DriverSummaryLayout
import com.movtery.zalithlauncher.ui.screens.content.settings.RendererSummaryLayout
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.EnumSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SimpleIDListCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.TextInputSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.StatefulDropdownMenuFollowGlobal
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.ToggleableIntSliderSettingsCard
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.platform.getMaxMemoryForSettings
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel

private const val TAG = "VersionConfigScreen"

/** Scope that outlives the page, so the config is still saved after leaving it */
private val configSaveScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/** Gap between two card groups, on top of the 2dp the list already puts between any two cards. */
private val GroupGap = 8.dp

/**
 * Registers the cards of one group as separate lazy items, so only the cards near the viewport are
 * composed (and blurred) while scrolling. Every card of a group shares the group's entrance delay.
 */
private class ConfigItems(
    private val scope: GlassLazyScope
) {
    fun card(itemKey: String, group: Int, content: @Composable () -> Unit) {
        scope.animatedItem(key = itemKey, delay = group * 50) { ctx ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animated(ctx)
            ) {
                content()
            }
        }
    }

    fun groupTitle(itemKey: String, group: Int, @StringRes titleRes: Int) {
        card(itemKey, group) {
            Text(
                modifier = Modifier.padding(all = 8.dp),
                text = stringResource(titleRes),
                color = if (liquidGlassActive()) Color.White else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    fun gap(itemKey: String) {
        scope.item(key = itemKey, contentType = "gap") { Spacer(modifier = Modifier.height(GroupGap)) }
    }
}

@Composable
fun VersionConfigScreen(
    mainScreenKey: TitledNavKey?,
    versionsScreenKey: TitledNavKey?,
    version: Version,
    backToMainScreen: () -> Unit,
    onCheckVulkan: (Version) -> Unit,
    showToast: (AndroidStringText) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    if (!version.isValid()) {
        backToMainScreen()
        return
    }

    BaseScreen(
        levels1 = listOf(
            Pair(NestedNavKey.VersionSettings::class.java, mainScreenKey)
        ),
        Triple(NormalNavKey.Versions.Config, versionsScreenKey, false)
    ) { isVisible ->
        val config = version.getVersionConfig()
        val listState = rememberLazyListState()
        val stateful = remember(version) { StatefulVersionConfig(config) }

        DisposableEffect(version) {
            onDispose {
                if (stateful.isModified()) {
                    //Save everything once when the page is left
                    stateful.packInto(config)
                    saveConfigAsync(config, submitError)
                }
            }
        }

        //State, dialogs and launchers of every group live out here; the lazy items below only draw cards
        val gameItems = rememberGameConfigItems(stateful)
        val supportItems = rememberSupportConfigItems(
            stateful = stateful,
            onCheckVulkan = { onCheckVulkan(version) },
            showToast = showToast
        )

        GlassLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .lazyScrollWithBar(listState),
            state = listState,
            isVisible = isVisible,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(all = 12.dp)
        ) {
            val items = ConfigItems(this)
            items.gameItems()
            items.gap("gap_1")
            items.supportItems()
        }
    }
}

@Composable
private fun rememberGameConfigItems(
    stateful: StatefulVersionConfig
): ConfigItems.() -> Unit {
    return {
        groupTitle("game_title", 2, R.string.versions_config_game_settings)
        card("game_args", 2) {
            TextInputSettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Single,
                value = stateful.gameArgs,
                title = stringResource(R.string.versions_config_game_args_title),
                summary = stringResource(R.string.versions_config_game_args_summary),
                onValueChange = { stateful.gameArgs = it },
                label = {
                    Text(text = stringResource(R.string.versions_config_disable_if_blank))
                }
            )
        }
    }
}

@Composable
private fun rememberSupportConfigItems(
    stateful: StatefulVersionConfig,
    onCheckVulkan: () -> Unit,
    showToast: (AndroidStringText) -> Unit
): ConfigItems.() -> Unit {
    val context = LocalContext.current

        val vibrator = remember(context) { context.getSystemService<Vibrator>() }
        val effectiveVibrateKind = stateful.touchVibrateKind ?: VibrationHandler.VibrateKind.default
        var microphoneState by remember { mutableStateOf<MicrophoneCheckState>(MicrophoneCheckState.None) }
        MicrophoneCheckOperation(
            state = microphoneState,
            changeState = { microphoneState = it },
            onShowToast = showToast,
        )

    return {
        groupTitle("support_title", 3, R.string.versions_config_support_settings)
        card("vibrate_kind", 3) {
            EnumSettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Top,
                value = effectiveVibrateKind,
                title = stringResource(R.string.versions_config_vibrate_kind_title),
                summary = stringResource(R.string.versions_config_vibrate_kind_summary),
                entries = VibrationHandler.VibrateKind.entries,
                getRadioEnable = { enum ->
                    enum == VibrationHandler.VibrateKind.ONE_SHOT || Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                },
                getRadioText = { enum ->
                    when (enum) {
                        VibrationHandler.VibrateKind.ONE_SHOT -> stringResource(R.string.vibrate_kind_one_shot)
                        VibrationHandler.VibrateKind.CLICK -> stringResource(R.string.vibrate_kind_click)
                        VibrationHandler.VibrateKind.DOUBLE_CLICK -> stringResource(R.string.vibrate_kind_double_click)
                        VibrationHandler.VibrateKind.HEAVY_CLICK -> stringResource(R.string.vibrate_kind_heavy_click)
                        VibrationHandler.VibrateKind.TICK -> stringResource(R.string.vibrate_kind_tick)
                    }
                },
                maxItemsInEachRow = 4,
                onRadioClick = { enum ->
                    stateful.touchVibrateKind = enum
                    vibrator?.let { vibrator ->
                        VibrationHandler.vibrate(
                            vibrator = vibrator,
                            vibrateDuration = stateful.touchVibrateDuration,
                            vibrateKind = stateful.touchVibrateKind,
                        )
                    }
                }
            )
        }

        card("vibrate_duration", 3) {
            AnimatedVisibility(effectiveVibrateKind == VibrationHandler.VibrateKind.ONE_SHOT) {
                IntSliderSettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Middle,
                    value = stateful.touchVibrateDuration,
                    title = stringResource(R.string.versions_config_vibrate_duration_title),
                    summary = stringResource(R.string.versions_config_vibrate_duration_summary),
                    valueRange = 80f..500f,
                    onValueChange = { stateful.touchVibrateDuration = it },
                    onValueChangeFinished = {
                        vibrator?.let { vibrator ->
                            VibrationHandler.vibrate(
                                vibrator = vibrator,
                                vibrateDuration = stateful.touchVibrateDuration,
                                vibrateKind = stateful.touchVibrateKind,
                            )
                        }
                    },
                    suffix = "ms",
                    fineTuningControl = true
                )
            }
        }

        card("vulkan_check", 3) {
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Middle,
                title = stringResource(R.string.game_vulkan_check_title),
                summary = stringResource(R.string.game_vulkan_check_text),
                onClick = onCheckVulkan
            )
        }

        card("microphone_check", 3) {
            SettingsCard(
                modifier = Modifier.fillMaxWidth(),
                position = CardPosition.Bottom,
                title = stringResource(R.string.versions_config_microphone_check_title),
                summary = stringResource(R.string.versions_config_microphone_check_summary),
                onClick = {
                    microphoneState = MicrophoneCheckState.Start
                }
            )
        }
    }
}

@Composable
private fun <E> getIDList(list: List<E>, toIDItem: (E) -> IDItem): List<IDItem> {
    return list.map {
        toIDItem(it)
    }.toMutableList().apply {
        add(0, IDItem("", stringResource(R.string.generic_follow_global)))
    }
}

private fun saveConfigAsync(
    config: VersionConfig,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    configSaveScope.launch {
        runCatching {
            config.saveWithThrowable()
        }.onFailure { e ->
            Logger.error(TAG, "Failed to save version config!", e)
            submitError(
                ErrorViewModel.ThrowableMessage(
                    title = androidText(R.string.versions_config_failed_to_save),
                    message = androidText(e.getMessageOrToString())
                )
            )
        }
    }
}
