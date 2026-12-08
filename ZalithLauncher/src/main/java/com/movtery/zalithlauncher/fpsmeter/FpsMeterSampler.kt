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

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import org.lwjgl.glfw.CallbackBridge
import java.io.File
import kotlin.math.abs

/** One reading of the enabled values, null means not readable */
data class FpsMeterSnapshot(
    val fps: Int = 0,
    val cpuLoad: Float? = null,
    val cpuFreqMhz: Int? = null,
    val cpuTemp: Float? = null,
    val gpuLoad: Float? = null,
    val gpuFreqMhz: Int? = null,
    val gpuTemp: Float? = null,
    val socTemp: Float? = null,
    val batteryTemp: Float? = null,
    val batteryLevel: Int? = null,
    val batteryWatts: Float? = null,
    val batteryMilliAmps: Int? = null,
    val ramTotalBytes: Long? = null,
    val ramUsedBytes: Long? = null,
    val ramAvailableBytes: Long? = null,
    val swapUsedBytes: Long? = null
)

/** Reads only what the enabled [items] need. Not thread safe, [sample] blocks. */
internal class FpsMeterSampler(
    private val context: Context,
    private val items: Set<FpsMeterItem>,
    private val client: HardwareStatsClient
) {
    private val shizukuMask = items.fold(0) { mask, item -> mask or item.shizukuMask }
    private var hardware = Bundle()
    private var tick = 0

    fun sample(): FpsMeterSnapshot {
        //Shizuku values are read every other tick, they are the expensive ones
        if (shizukuMask != 0 && (tick++ % 2 == 0 || hardware.isEmpty)) {
            hardware = client.sample(shizukuMask) ?: Bundle()
        }

        var snapshot = FpsMeterSnapshot(
            fps = CallbackBridge.getCurrentFps(),
            cpuLoad = hardware.float(KEY_CPU_LOAD),
            cpuTemp = hardware.float(KEY_CPU_TEMP),
            gpuLoad = hardware.float(KEY_GPU_LOAD),
            gpuFreqMhz = if (hardware.containsKey(KEY_GPU_FREQ)) hardware.getInt(KEY_GPU_FREQ) else null,
            gpuTemp = hardware.float(KEY_GPU_TEMP),
            socTemp = hardware.float(KEY_SOC_TEMP)
        )
        if (FpsMeterItem.CPU_FREQ in items) snapshot = snapshot.copy(cpuFreqMhz = readCpuFreqMhz())
        if (items.any { it.name.startsWith("BATTERY") }) snapshot = readBattery(snapshot)
        if (FpsMeterItem.RAM_USED in items || FpsMeterItem.RAM_AVAILABLE in items || FpsMeterItem.SWAP in items) {
            snapshot = readMemory(snapshot)
        }
        return snapshot
    }

    private fun Bundle.float(key: String): Float? = if (containsKey(key)) getFloat(key) else null

    /** Frequency of the fastest core right now */
    private fun readCpuFreqMhz(): Int? = (0 until Runtime.getRuntime().availableProcessors())
        .mapNotNull { core ->
            runCatching {
                File("/sys/devices/system/cpu/cpu$core/cpufreq/scaling_cur_freq").readText().trim().toInt()
            }.getOrNull()
        }
        .maxOrNull()
        ?.let { it / 1000 }

    private fun readBattery(snapshot: FpsMeterSnapshot): FpsMeterSnapshot {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return snapshot
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        val raw = context.getSystemService(BatteryManager::class.java)
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            ?.takeIf { it != Int.MIN_VALUE && it != 0 }
        //Most devices report microamperes, some report milliamperes
        val magnitude = raw?.let { if (abs(it) >= 10_000) abs(it) / 1000 else abs(it) }
        //Negative while discharging, whatever sign the device uses
        val milliAmps = magnitude?.let { if (charging) it else -it }
        val volts = when {
            voltage > 20_000 -> voltage / 1_000_000f
            voltage >= 100 -> voltage / 1000f
            voltage > 0 -> voltage.toFloat()
            else -> null
        }

        return snapshot.copy(
            batteryTemp = if (temp > 0) temp / 10f else null,
            batteryLevel = if (level >= 0 && scale > 0) level * 100 / scale else null,
            batteryWatts = if (milliAmps != null && volts != null) milliAmps / 1000f * volts else null,
            batteryMilliAmps = milliAmps
        )
    }

    private fun readMemory(snapshot: FpsMeterSnapshot): FpsMeterSnapshot {
        val values = runCatching {
            File("/proc/meminfo").useLines { lines ->
                lines.associate { line ->
                    val kb = line.substringAfter(':').trim().substringBefore(' ').toLongOrNull() ?: 0L
                    line.substringBefore(':') to kb * 1024L
                }
            }
        }.getOrNull() ?: return snapshot

        val total = values["MemTotal"]
        val available = values["MemAvailable"]
        val swapTotal = values["SwapTotal"]
        val swapFree = values["SwapFree"]
        return snapshot.copy(
            ramTotalBytes = total,
            ramUsedBytes = if (total != null && available != null) total - available else null,
            ramAvailableBytes = available,
            swapUsedBytes = if (swapTotal != null && swapFree != null) swapTotal - swapFree else null
        )
    }
}
