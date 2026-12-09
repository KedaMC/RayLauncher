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

package com.movtery.zalithlauncher.fpsmeter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.components.MenuListLayout
import com.movtery.zalithlauncher.ui.components.MenuSliderLayout
import com.movtery.zalithlauncher.ui.components.MenuSwitchButton
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar

/** FPS meter tab of the in-game menu */
@Composable
fun FpsMeterMenu(
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val enabled = AllSettings.fpsMeterEnabled.state

    @Composable
    fun Slider(title: Int, unit: IntSettingUnit, suffix: String) {
        MenuSliderLayout(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(title),
            value = unit.state,
            valueRange = unit.floatRange,
            onValueChange = { unit.updateState(it) },
            onValueChangeFinished = { unit.save(it) },
            suffix = suffix,
            color = color,
            contentColor = contentColor
        )
    }

    LazyColumn(
        modifier = modifier.lazyScrollWithBar(listState),
        state = listState,
        contentPadding = PaddingValues(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            MenuSwitchButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.fps_meter_title),
                switch = enabled,
                onSwitch = { AllSettings.fpsMeterEnabled.save(it) },
                color = color,
                contentColor = contentColor
            )
        }
        if (!enabled) return@LazyColumn

        item { Slider(R.string.fps_meter_text_size, AllSettings.fpsMeterTextSize, "sp") }
        item { Slider(R.string.fps_meter_text_opacity, AllSettings.fpsMeterTextOpacity, "%") }
        item { Slider(R.string.fps_meter_background_opacity, AllSettings.fpsMeterBackgroundOpacity, "%") }
        item {
            MenuListLayout(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.fps_meter_ram_unit),
                items = FpsMeterRamUnit.entries,
                currentItem = AllSettings.fpsMeterRamUnit.state,
                onItemChange = { AllSettings.fpsMeterRamUnit.save(it) },
                getItemText = { it.name },
                color = color,
                contentColor = contentColor
            )
        }
        item {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                text = stringResource(R.string.fps_meter_shizuku_hint),
                style = MaterialTheme.typography.bodySmall
            )
        }
        items(FpsMeterItem.entries) { item ->
            MenuSwitchButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(item.nameRes),
                switch = item.unit.state,
                onSwitch = { item.unit.save(it) },
                color = color,
                contentColor = contentColor
            )
        }
    }
}
