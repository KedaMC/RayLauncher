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

import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit

/**
 * Every value the FPS meter can show, each with its own switch
 * @param shizukuMask what has to be read through Shizuku, 0 when the launcher can read it itself
 */
enum class FpsMeterItem(
    val nameRes: Int,
    private val setting: () -> BooleanSettingUnit,
    val shizukuMask: Int = 0
) {
    FPS(R.string.fps_meter_item_fps, { AllSettings.fpsMeterFps }),
    FRAME_TIME(R.string.fps_meter_item_frame_time, { AllSettings.fpsMeterFrameTime }),
    CPU_LOAD(R.string.fps_meter_item_cpu_load, { AllSettings.fpsMeterCpuLoad }, STATS_CPU_LOAD),
    CPU_FREQ(R.string.fps_meter_item_cpu_freq, { AllSettings.fpsMeterCpuFreq }),
    CPU_TEMP(R.string.fps_meter_item_cpu_temp, { AllSettings.fpsMeterCpuTemp }, STATS_TEMPERATURE),
    GPU_LOAD(R.string.fps_meter_item_gpu_load, { AllSettings.fpsMeterGpuLoad }, STATS_GPU_LOAD),
    GPU_FREQ(R.string.fps_meter_item_gpu_freq, { AllSettings.fpsMeterGpuFreq }, STATS_GPU_FREQ),
    GPU_TEMP(R.string.fps_meter_item_gpu_temp, { AllSettings.fpsMeterGpuTemp }, STATS_TEMPERATURE),
    SOC_TEMP(R.string.fps_meter_item_soc_temp, { AllSettings.fpsMeterSocTemp }, STATS_TEMPERATURE),
    BATTERY_TEMP(R.string.fps_meter_item_battery_temp, { AllSettings.fpsMeterBatteryTemp }),
    BATTERY_LEVEL(R.string.fps_meter_item_battery_level, { AllSettings.fpsMeterBatteryLevel }),
    BATTERY_POWER(R.string.fps_meter_item_battery_power, { AllSettings.fpsMeterBatteryPower }),
    BATTERY_CURRENT(R.string.fps_meter_item_battery_current, { AllSettings.fpsMeterBatteryCurrent }),
    RAM_USED(R.string.fps_meter_item_ram_used, { AllSettings.fpsMeterRamUsed }),
    RAM_AVAILABLE(R.string.fps_meter_item_ram_available, { AllSettings.fpsMeterRamAvailable }),
    SWAP(R.string.fps_meter_item_swap, { AllSettings.fpsMeterSwap });

    val unit: BooleanSettingUnit get() = setting()
}
