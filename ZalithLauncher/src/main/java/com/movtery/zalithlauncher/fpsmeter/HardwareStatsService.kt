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

import android.os.Bundle
import android.os.SystemClock
import androidx.annotation.Keep
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

internal const val STATS_CPU_LOAD = 1
internal const val STATS_GPU_LOAD = 1 shl 1
internal const val STATS_GPU_FREQ = 1 shl 2
internal const val STATS_TEMPERATURE = 1 shl 3

internal const val KEY_CPU_LOAD = "cpuLoad"
internal const val KEY_GPU_LOAD = "gpuLoad"
internal const val KEY_GPU_FREQ = "gpuFreq"
internal const val KEY_SOC_TEMP = "socTemp"
internal const val KEY_CPU_TEMP = "cpuTemp"
internal const val KEY_GPU_TEMP = "gpuTemp"

/**
 * Shizuku user service: reads the hardware counters apps are not allowed to open.
 * It lives in its own process without an application, so nothing of the launcher can be used here.
 */
@Keep
class HardwareStatsService : IHardwareStatsService.Stub() {
    private var lastCpu: CpuStatSample? = null
    private var lastGpuWork: Map<Int, Long>? = null
    private var lastGpuWorkTime = 0L

    override fun destroy() {
        exitProcess(0)
    }

    @Synchronized
    override fun sample(mask: Int): Bundle {
        val result = Bundle()
        if (mask and STATS_CPU_LOAD != 0) readCpuLoad()?.let { result.putFloat(KEY_CPU_LOAD, it) }
        if (mask and STATS_GPU_LOAD != 0) readGpuLoad()?.let { result.putFloat(KEY_GPU_LOAD, it) }
        if (mask and STATS_GPU_FREQ != 0) readGpuFreqMhz()?.let { result.putInt(KEY_GPU_FREQ, it) }
        if (mask and STATS_TEMPERATURE != 0) {
            val temps = readTemperatures()
            temps?.soc?.let { result.putFloat(KEY_SOC_TEMP, it) }
            temps?.cpu?.let { result.putFloat(KEY_CPU_TEMP, it) }
            temps?.gpu?.let { result.putFloat(KEY_GPU_TEMP, it) }
        }
        return result
    }

    private fun readText(path: String): String? =
        runCatching { File(path).readText().trim() }.getOrNull()?.takeIf { it.isNotEmpty() }

    private fun execute(vararg command: String): String = runCatching {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        if (!process.waitFor(2, TimeUnit.SECONDS)) process.destroy()
        output
    }.getOrDefault("")

    private fun readCpuLoad(): Float? {
        val line = runCatching { File("/proc/stat").useLines { it.firstOrNull() } }.getOrNull() ?: return null
        val current = HardwareStatsParser.parseCpuStat(line) ?: return null
        val previous = lastCpu
        lastCpu = current
        return previous?.let { HardwareStatsParser.cpuLoad(it, current) }
    }

    private fun readGpuLoad(): Float? {
        //MediaTek GED, then Qualcomm KGSL
        listOf(
            "/sys/module/ged/parameters/gpu_loading",
            "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
            "/sys/class/kgsl/kgsl-3d0/devfreq/gpu_load"
        ).forEach { path ->
            val value = readText(path)?.removeSuffix("%")?.trim()?.toFloatOrNull()
            if (value != null && value in 0f..100f) return value
        }

        //Otherwise the GPU work time Android keeps per app
        val work = HardwareStatsParser.parseGpuWork(execute("dumpsys", "gpu"))
        if (work.isEmpty()) return null
        val now = SystemClock.elapsedRealtimeNanos()
        val load = lastGpuWork?.let { HardwareStatsParser.gpuLoad(it, work, now - lastGpuWorkTime) }
        lastGpuWork = work
        lastGpuWorkTime = now
        return load
    }

    private fun readGpuFreqMhz(): Int? {
        //MediaTek GED: "<opp index> <frequency in kHz>"
        readText("/sys/kernel/ged/hal/current_freqency")
            ?.split(Regex("\\s+"))?.lastOrNull()?.toLongOrNull()
            ?.let { toMhz(it) }?.let { return it }

        readText("/proc/gpufreq/gpufreq_var_dump")
            ?.let { Regex("g_cur_(?:opp_)?freq\\s*[=:]\\s*(\\d+)").find(it) }
            ?.groupValues?.get(1)?.toLongOrNull()
            ?.let { toMhz(it) }?.let { return it }

        val devfreq = File("/sys/class/devfreq").listFiles()
            ?.filter { dir -> listOf("mali", "gpu", "kgsl").any { dir.name.contains(it, ignoreCase = true) } }
            ?.map { "${it.path}/cur_freq" }
            .orEmpty()
        return (listOf("/sys/class/kgsl/kgsl-3d0/gpuclk") + devfreq)
            .firstNotNullOfOrNull { path -> readText(path)?.toLongOrNull()?.let { toMhz(it) } }
    }

    /** The sources report Hz, kHz or MHz */
    private fun toMhz(value: Long): Int? = when {
        value <= 0 -> null
        value >= 10_000_000 -> (value / 1_000_000).toInt()
        value >= 10_000 -> (value / 1_000).toInt()
        else -> value.toInt()
    }

    private fun readTemperatures(): Temperatures? {
        val hal = HardwareStatsParser.parseThermalService(execute("dumpsys", "thermalservice"))
        if (hal?.cpu != null && hal.gpu != null) return hal

        val zones = File("/sys/class/thermal").listFiles()
            ?.filter { it.name.startsWith("thermal_zone") }
            ?.mapNotNull { zone ->
                val type = readText("${zone.path}/type") ?: return@mapNotNull null
                val temp = readText("${zone.path}/temp")?.toFloatOrNull() ?: return@mapNotNull null
                type to temp
            }
            .orEmpty()
        val sysfs = HardwareStatsParser.parseThermalZones(zones) ?: return hal
        if (hal == null) return sysfs
        return Temperatures(
            soc = listOfNotNull(hal.soc, sysfs.soc).maxOrNull(),
            cpu = hal.cpu ?: sysfs.cpu,
            gpu = hal.gpu ?: sysfs.gpu
        )
    }
}
