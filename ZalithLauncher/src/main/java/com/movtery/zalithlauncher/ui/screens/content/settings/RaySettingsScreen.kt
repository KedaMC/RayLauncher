/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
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

package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.movtery.zalithlauncher.music.LocalMusicLibrary
import com.movtery.zalithlauncher.music.MusicManager
import com.movtery.zalithlauncher.music.ShizukuAccess
import com.movtery.zalithlauncher.music.ShizukuState
import com.movtery.zalithlauncher.music.hasRecordAudioPermission
import com.movtery.zalithlauncher.setting.enums.MusicSourceType
import com.movtery.zalithlauncher.ui.screens.content.home.music.MusicCardManager
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.EnumSettingsCard
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.movtery.zalithlauncher.ui.screens.content.home.overlay.OverlayCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.visualizer.VisualizerCardManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.GlassLazyColumn
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import kotlinx.coroutines.Dispatchers

/** Settings of the features added by RayLauncher */
@Composable
fun RaySettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
) {
    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Ray, settingsScreenKey, false)
    ) { isVisible ->
        val listState = rememberLazyListState()
        val glassOn = AllSettings.launcherLiquidGlass.state

        GlassLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .lazyScrollWithBar(listState),
            state = listState,
            isVisible = isVisible,
            contentPadding = PaddingValues(all = 12.dp)
        ) {
            animatedItem { ctx ->
                ShizukuSettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                )
            }

            animatedItem { ctx ->
                PerformanceSettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                )
            }

            //Liquid Glass switch and its tuning sliders live in one group; the sliders stay visible but
            //greyed out while the effect is off
            animatedItem { ctx ->
                GlassTuningSettings(
                    glassOn = glassOn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                )
            }

            animatedItem { ctx ->
                StartupAnimationSettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx),
                    submitError = submitError
                )
            }

            //Decoration overlay (image/video from the gallery above the UI)
            animatedItem { ctx ->
                OverlaySettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx),
                    submitError = submitError
                )
            }

            //Spectrum visualizer cards
            animatedItem { ctx ->
                VisualizerSettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                )
            }

            //Music card
            animatedItem { ctx ->
                MusicSettings(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                )
            }
        }
    }
}

/** Liquid Glass switch plus its manual tuning: one global value per slider, applied to every glass surface */
@Composable
private fun GlassTuningSettings(
    glassOn: Boolean,
    modifier: Modifier = Modifier
) {
    SettingsCardColumn(modifier = modifier) {
        SwitchSettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Top,
            unit = AllSettings.launcherLiquidGlass,
            title = stringResource(R.string.settings_launcher_liquid_glass_title),
            summary = stringResource(R.string.settings_launcher_liquid_glass_summary)
        )
        GlassSlider(
            unit = AllSettings.glassTintAlpha,
            title = R.string.settings_ray_glass_tint_title,
            summary = R.string.settings_ray_glass_tint_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassBlurScale,
            title = R.string.settings_ray_glass_blur_title,
            summary = R.string.settings_ray_glass_blur_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassRefractionHeight,
            title = R.string.settings_ray_glass_refraction_height_title,
            summary = R.string.settings_ray_glass_refraction_height_summary,
            enabled = glassOn
        )
        GlassSlider(
            unit = AllSettings.glassRefractionAmount,
            title = R.string.settings_ray_glass_refraction_amount_title,
            summary = R.string.settings_ray_glass_refraction_amount_summary,
            enabled = glassOn
        )
        GlassSlider(
            unit = AllSettings.glassChromaticAberration,
            title = R.string.settings_ray_glass_chromatic_title,
            summary = R.string.settings_ray_glass_chromatic_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassBrightness,
            title = R.string.settings_ray_glass_brightness_title,
            summary = R.string.settings_ray_glass_brightness_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassSaturation,
            title = R.string.settings_ray_glass_saturation_title,
            summary = R.string.settings_ray_glass_saturation_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassSpecularAlpha,
            title = R.string.settings_ray_glass_specular_alpha_title,
            summary = R.string.settings_ray_glass_specular_alpha_summary,
            enabled = glassOn,
            suffix = "%"
        )
        GlassSlider(
            unit = AllSettings.glassSpecularWidth,
            title = R.string.settings_ray_glass_specular_width_title,
            summary = R.string.settings_ray_glass_specular_width_summary,
            enabled = glassOn
        )
        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Bottom,
            title = stringResource(R.string.settings_ray_glass_reset),
            summary = stringResource(R.string.settings_ray_glass_reset_summary),
            enabled = glassOn,
            onClick = {
                AllSettings.glassTintAlpha.reset()
                AllSettings.glassBlurScale.reset()
                AllSettings.glassRefractionHeight.reset()
                AllSettings.glassRefractionAmount.reset()
                AllSettings.glassChromaticAberration.reset()
                AllSettings.glassBrightness.reset()
                AllSettings.glassSaturation.reset()
                AllSettings.glassSpecularAlpha.reset()
                AllSettings.glassSpecularWidth.reset()
            }
        )
    }
}

@Composable
private fun GlassSlider(
    unit: IntSettingUnit,
    @StringRes title: Int,
    @StringRes summary: Int,
    enabled: Boolean,
    suffix: String? = null
) {
    IntSliderSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle,
        unit = unit,
        title = stringResource(title),
        summary = stringResource(summary),
        valueRange = unit.floatRange,
        suffix = suffix,
        enabled = enabled,
        fineTuningControl = true
    )
}

/** Shizuku permission, used by the FPS meter and the background music */
@Composable
private fun ShizukuSettings(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var state by remember { mutableStateOf(ShizukuAccess.state(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) state = ShizukuAccess.state(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        //Shizuku can start, stop or answer the permission dialog while this screen is open
        val subscription = ShizukuAccess.subscribe { state = ShizukuAccess.state(context) }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            subscription.close()
        }
    }

    val status = stringResource(
        when (state) {
            ShizukuState.NOT_INSTALLED -> R.string.settings_ray_shizuku_not_installed
            ShizukuState.NOT_RUNNING -> R.string.settings_ray_shizuku_not_running
            ShizukuState.PERMISSION_NEEDED -> R.string.settings_ray_shizuku_permission
            ShizukuState.GRANTED -> R.string.settings_ray_shizuku_granted
        }
    )

    SettingsCardColumn(modifier = modifier) {
        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Single,
            title = stringResource(R.string.settings_ray_shizuku_title),
            summary = stringResource(R.string.settings_ray_shizuku_summary) + "\n" + status,
            onClick = {
                if (state == ShizukuState.PERMISSION_NEEDED) {
                    ShizukuAccess.requestPermission(context)
                } else {
                    ShizukuAccess.openShizuku(context)
                }
            }
        )
    }
}

/** Opt-in rendering and CPU tweaks, applied the next time the game starts */
@Composable
private fun PerformanceSettings(modifier: Modifier = Modifier) {
    SettingsCardColumn(modifier = modifier) {
        SwitchSettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Top,
            unit = AllSettings.alternateSurface,
            title = stringResource(R.string.settings_ray_alternate_surface_title),
            summary = stringResource(R.string.settings_ray_alternate_surface_summary)
        )
        SwitchSettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Bottom,
            unit = AllSettings.bigCoreAffinity,
            title = stringResource(R.string.settings_ray_big_core_title),
            summary = stringResource(R.string.settings_ray_big_core_summary)
        )
    }
}

@Composable
private fun OverlaySettings(
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cards by OverlayCardManager.cards.collectAsStateWithLifecycle()

    val importErrorText = stringResource(R.string.error_import_image)
    val gifUnsupportedText = stringResource(R.string.settings_launcher_overlay_gif_unsupported)
    val importingText = stringResource(R.string.settings_launcher_overlay_importing)
    val filePicker = rememberLauncherForActivityResult(
        contract = MediaPickerContract(
            allowImages = true,
            allowVideos = true,
            allowMultiple = false
        )
    ) { result ->
        if (result != null) {
            TaskSystem.submitTask(
                Task.runTask(
                    dispatcher = Dispatchers.IO,
                    task = { task ->
                        task.updateMessage(androidText(importingText))
                        OverlayCardManager.addFromUri(context, result[0], gifUnsupportedText)
                    },
                    onError = { th ->
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(importErrorText),
                                message = androidText(th.getMessageOrToString())
                            )
                        )
                    }
                )
            )
        }
    }

    SettingsCardColumn(modifier = modifier) {
        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Top,
            title = stringResource(R.string.settings_launcher_overlay_import),
            summary = stringResource(R.string.settings_launcher_overlay_import_summary),
            onClick = { filePicker.launch(Unit) }
        )

        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Bottom,
            title = stringResource(R.string.settings_launcher_overlay_remove_all),
            summary = if (cards.isEmpty()) stringResource(R.string.settings_launcher_overlay_none) else null,
            enabled = cards.isNotEmpty(),
            onClick = { OverlayCardManager.removeAll() }
        )
    }
}

@Composable
private fun VisualizerSettings(modifier: Modifier = Modifier) {
    val cardIds by VisualizerCardManager.cardIds.collectAsStateWithLifecycle()

    SettingsCardColumn(modifier = modifier) {
        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Top,
            title = stringResource(R.string.settings_ray_visualizer_add),
            summary = stringResource(R.string.settings_ray_visualizer_add_summary),
            onClick = { VisualizerCardManager.addCard() }
        )

        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Bottom,
            title = stringResource(R.string.settings_ray_visualizer_remove_all),
            summary = stringResource(R.string.settings_ray_visualizer_count, cardIds.size),
            enabled = cardIds.isNotEmpty(),
            onClick = { VisualizerCardManager.removeAll() }
        )
    }
}

@Composable
private fun MusicSettings(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val cardId by MusicCardManager.cardId.collectAsStateWithLifecycle()
    val tracks by LocalMusicLibrary.tracks.collectAsStateWithLifecycle()
    val hasCard = cardId != null
    val source = AllSettings.musicCardSource.state

    //Permissions are granted outside of the app, so they are read again when the user comes back
    var recordAudio by remember { mutableStateOf(hasRecordAudioPermission(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                recordAudio = hasRecordAudioPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch { LocalMusicLibrary.importUris(context, uris) }
        }
    }
    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        recordAudio = granted
        MusicManager.refresh()
    }

    SettingsCardColumn(modifier = modifier) {
        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Top,
            title = stringResource(R.string.settings_launcher_music_add),
            summary = stringResource(
                if (hasCard) R.string.settings_launcher_music_added else R.string.settings_launcher_music_add_summary
            ),
            enabled = !hasCard,
            onClick = { MusicCardManager.addCard() }
        )

        EnumSettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Middle,
            unit = AllSettings.musicCardSource,
            entries = MusicSourceType.entries,
            title = stringResource(R.string.settings_launcher_music_source),
            summary = stringResource(R.string.settings_launcher_music_source_summary),
            getRadioText = { stringResource(it.textRes) },
            getRadioEnable = { hasCard }
        )

        when (source) {
            MusicSourceType.LOCAL -> {
                SettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Middle,
                    title = stringResource(R.string.settings_launcher_music_import),
                    summary = stringResource(R.string.settings_launcher_music_import_summary),
                    enabled = hasCard,
                    onClick = { audioPicker.launch(
                        //Some file providers do not report FLAC as an audio type
                        arrayOf("audio/*", "application/flac", "application/x-flac", "application/octet-stream")
                    ) }
                )
                SettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Middle,
                    title = stringResource(R.string.settings_launcher_music_clear),
                    summary = if (tracks.isEmpty()) {
                        stringResource(R.string.settings_launcher_music_none)
                    } else {
                        stringResource(R.string.settings_launcher_music_count, tracks.size)
                    },
                    enabled = hasCard && tracks.isNotEmpty(),
                    onClick = { LocalMusicLibrary.clear(context) }
                )
            }
            MusicSourceType.BACKGROUND -> {
                SettingsCard(
                    modifier = Modifier.fillMaxWidth(),
                    position = CardPosition.Middle,
                    title = stringResource(R.string.settings_launcher_music_visualizer_permission),
                    summary = stringResource(
                        if (recordAudio) R.string.settings_launcher_music_visualizer_permission_granted
                        else R.string.settings_launcher_music_visualizer_permission_summary
                    ),
                    enabled = hasCard && !recordAudio,
                    onClick = { recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                )
            }
        }

        SettingsCard(
            modifier = Modifier.fillMaxWidth(),
            position = CardPosition.Bottom,
            title = stringResource(R.string.settings_launcher_music_remove),
            enabled = hasCard,
            onClick = { MusicCardManager.removeCard() }
        )
    }
}
