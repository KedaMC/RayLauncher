/*
 * Parsing logic ported from FPS Meter Android (https://github.com/rdevz-ph/FPS-Meter-Android)
 *
 * MIT License
 *
 * Copyright (c) 2026 Romel Brosas
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.movtery.zalithlauncher.fpsmeter

internal data class CpuStatSample(val idle: Long, val total: Long)

internal data class Temperatures(val soc: Float?, val cpu: Float?, val gpu: Float?)

internal object HardwareStatsParser {
    private val whitespace = Regex("\\s+")
    private val validTemp = 20f..115f

    //Temperature{mValue=42.5, mType=0, mName=cpu0-gold-usr, mStatus=0}
    private val halTemperature = Regex(
        """Temperature\{mValue=([0-9.]+),\s*mType=(\d+),\s*mName=([^,}]+)(?:,\s*mStatus=(\d+))?"""
    )

    fun parseCpuStat(line: String): CpuStatSample? {
        val parts = line.trim().split(whitespace)
        if (parts.size < 5 || parts[0] != "cpu") return null
        //user nice system idle iowait irq softirq steal
        val values = parts.drop(1).take(8).map { it.toLongOrNull() ?: 0L }
        val idle = values[3] + (values.getOrNull(4) ?: 0L)
        return CpuStatSample(idle, values.sum())
    }

    fun cpuLoad(previous: CpuStatSample, current: CpuStatSample): Float? {
        val total = current.total - previous.total
        if (total <= 0) return null
        val idle = current.idle - previous.idle
        return ((1f - idle.toFloat() / total) * 100f).coerceIn(0f, 100f)
    }

    /** Active nanoseconds per app uid, from the "GPU work information" part of `dumpsys gpu` */
    fun parseGpuWork(dump: String): Map<Int, Long> {
        val result = mutableMapOf<Int, Long>()
        var inSection = false
        dump.lineSequence().map { it.trim() }.forEach { line ->
            if (line.contains("GPU work information", ignoreCase = true) || line.startsWith("gpu_id uid")) {
                inSection = true
            } else if (inSection) {
                val parts = line.split(whitespace)
                val uid = parts.getOrNull(1)?.toIntOrNull()
                val active = parts.getOrNull(2)?.toLongOrNull()
                if (uid != null && active != null) result[uid] = active
            }
        }
        return result
    }

    fun gpuLoad(previous: Map<Int, Long>, current: Map<Int, Long>, elapsedNs: Long): Float? {
        if (elapsedNs <= 0 || current.isEmpty()) return null
        val active = current.entries.sumOf { (uid, value) ->
            previous[uid]?.let { (value - it).coerceAtLeast(0L) } ?: 0L
        }
        return (active.toFloat() / elapsedNs * 100f).coerceIn(0f, 100f)
    }

    fun parseThermalService(dump: String): Temperatures? {
        //Only the live HAL section, the cached values above it can be stale
        val live = if (dump.contains("Current temperatures from HAL:")) {
            dump.substringAfter("Current temperatures from HAL:")
                .substringBefore("Current cooling devices from HAL:")
                .substringBefore("Temperature static thresholds")
        } else dump

        val soc = mutableListOf<Float>()
        val cpu = mutableListOf<Float>()
        val gpu = mutableListOf<Float>()
        halTemperature.findAll(live).forEach { match ->
            val value = match.groupValues[1].toFloatOrNull() ?: return@forEach
            val type = match.groupValues[2].toIntOrNull() ?: -1
            val name = match.groupValues[3].trim().lowercase()
            //Status 4 is a latched shutdown reading
            if (match.groupValues[4] == "4" || value !in validTemp) return@forEach
            //Battery, skin and battery current limit sensors
            if (type == 2 || type == 3 || type == 8 || isExcludedZone(name)) return@forEach
            when {
                type == 0 || isCpuSensor(name) -> cpu.add(value)
                type == 1 || isGpuSensor(name) -> gpu.add(value)
                isSocSensor(name, type) -> soc.add(value)
            }
        }
        return temperatures(soc, cpu, gpu)
    }

    /** @param zones pairs of the thermal zone type and its raw reading */
    fun parseThermalZones(zones: List<Pair<String, Float>>): Temperatures? {
        val soc = mutableListOf<Float>()
        val cpu = mutableListOf<Float>()
        val gpu = mutableListOf<Float>()
        val other = mutableListOf<Float>()
        zones.forEach { (rawType, raw) ->
            val type = rawType.trim().lowercase()
            if (isExcludedZone(type) || !isSocZone(type)) return@forEach
            val value = normalizeZoneTemp(raw, type) ?: return@forEach
            if (value !in validTemp) return@forEach
            when {
                isCpuSensor(type) -> cpu.add(value)
                isGpuSensor(type) -> gpu.add(value)
                isSocSensor(type, -1) -> soc.add(value)
                else -> other.add(value)
            }
        }
        return temperatures(soc, cpu, gpu, other)
    }

    private fun temperatures(
        soc: List<Float>,
        cpu: List<Float>,
        gpu: List<Float>,
        other: List<Float> = emptyList()
    ): Temperatures? {
        val cpuMax = cpu.maxOrNull()
        val gpuMax = gpu.maxOrNull()
        val socMax = (soc + cpu + gpu).maxOrNull() ?: other.maxOrNull()
        if (socMax == null) return null
        return Temperatures(socMax, cpuMax ?: socMax.takeIf { gpuMax == null }, gpuMax)
    }

    private fun isExcludedZone(type: String): Boolean {
        //A bare "soc" zone on Qualcomm is the battery state of charge
        if (type.startsWith("soc") && listOf("thermal", "max", "temp", "cpu").none { type.contains(it) }) return true
        if (type.endsWith("-step") || type.contains("-step-")) return true
        return listOf(
            "pmic", "pm8", "pm7", "pm6", "pm-", "bcl", "vbat", "ibat", "vph", "bms", "chg", "charge",
            "battery", "skin", "quiet", "camera", "speaker", "display", "panel", "modem", "wifi",
            "wlan", "xo-therm", "conn-therm", "pa1", "pa2"
        ).any { type.contains(it) }
    }

    private fun isSocZone(type: String) = listOf(
        "cpu", "soc_thermal", "soc-thermal", "soc_max", "ap-thermal", "ap_thermal", "tsens",
        "mtktsap", "cluster", "gpu", "exynos", "kryo", "cortex", "g3d", "mali", "kgsl"
    ).any { type.contains(it) }

    private fun isSocSensor(name: String, type: Int): Boolean =
        type == 10 || type == 13 || name == "ap" || listOf(
            "soc_thermal", "soc-thermal", "soc_max", "ap-thermal", "ap_thermal", "mtktsap",
            "cpuss-", "tsens_tz_sensor"
        ).any { name.contains(it) }

    private fun isCpuSensor(name: String) =
        listOf("cpu", "gold", "silver", "kryo", "cortex").any { name.contains(it) } && !name.contains("step")

    private fun isGpuSensor(name: String) =
        listOf("gpu", "g3d", "mali", "kgsl").any { name.contains(it) } && !name.contains("step")

    private fun normalizeZoneTemp(raw: Float, type: String): Float? = when {
        raw > 10000f -> raw / 1000f
        raw > 1000f -> raw / 10f
        //Plain numbers are only trusted for sensors that clearly report temperature
        raw in validTemp && listOf("cpu", "thermal", "temp", "tsens", "gpu", "g3d", "mali", "kgsl")
            .any { type.contains(it) } -> raw
        else -> null
    }
}
