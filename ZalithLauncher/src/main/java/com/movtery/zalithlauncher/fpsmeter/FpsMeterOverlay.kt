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

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.setting.AllSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private const val SAMPLE_INTERVAL_MS = 1000L

//Fixed RTSS palette
private val gpuColor = Color(0xFF00E676)
private val cpuColor = Color(0xFF00B0FF)
private val socColor = Color(0xFF00E5FF)
private val batteryColor = Color(0xFFFFA000)
private val ramColor = Color(0xFFBA68C8)
private val swapColor = Color(0xFFE040FB)
private val fpsColor = Color(0xFFFF8A80)
private val valueColor = Color(0xFFFF7A00)
private val unavailableColor = Color(0xFF808080)

/**
 * RTSS style performance overlay, draggable inside the game screen
 * @param screenSize size of the area the overlay can be moved in
 */
@Composable
fun FpsMeterOverlay(screenSize: IntSize) {
    if (!AllSettings.fpsMeterEnabled.state) return
    val items = FpsMeterItem.entries.filter { it.unit.state }.toSet()
    if (items.isEmpty()) return

    val context = LocalContext.current.applicationContext
    //One connection for as long as the overlay is shown, closing it stops the Shizuku service
    val client = remember { HardwareStatsClient(context) }
    DisposableEffect(client) {
        onDispose { client.close() }
    }

    //A new sampler whenever the selection changes
    val snapshot = key(items) {
        produceState(initialValue = FpsMeterSnapshot()) {
            val sampler = FpsMeterSampler(context, items, client)
            while (true) {
                value = withContext(Dispatchers.IO) { sampler.sample() }
                delay(SAMPLE_INTERVAL_MS)
            }
        }.value
    }

    var size by remember { mutableStateOf(IntSize.Zero) }
    val currentScreenSize by rememberUpdatedState(screenSize)

    fun clamp(offset: Offset) = Offset(
        offset.x.coerceIn(0f, (currentScreenSize.width - size.width).coerceAtLeast(0).toFloat()),
        offset.y.coerceIn(0f, (currentScreenSize.height - size.height).coerceAtLeast(0).toFloat())
    )

    Box(
        modifier = Modifier
            .offset {
                val saved = AllSettings.fpsMeterPos.state
                //Never moved: top center, clear of both menu panels
                val position = if (saved.x < 0f) {
                    Offset((currentScreenSize.width - size.width) / 2f, 0f)
                } else clamp(saved)
                IntOffset(position.x.roundToInt(), position.y.roundToInt())
            }
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        val saved = AllSettings.fpsMeterPos.state
                        AllSettings.fpsMeterPos.updateState(
                            if (saved.x < 0f) Offset((currentScreenSize.width - size.width) / 2f, 0f)
                            else clamp(saved)
                        )
                    },
                    onDragEnd = { AllSettings.fpsMeterPos.save() },
                    onDragCancel = { AllSettings.fpsMeterPos.save() }
                ) { change, amount ->
                    change.consume()
                    AllSettings.fpsMeterPos.updateState(clamp(AllSettings.fpsMeterPos.state + amount))
                }
            }
            .background(
                color = Color.Black.copy(alpha = AllSettings.fpsMeterBackgroundOpacity.state / 100f),
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val textSize = AllSettings.fpsMeterTextSize.state
        BasicText(
            text = overlayText(
                items = items,
                data = snapshot,
                alpha = AllSettings.fpsMeterTextOpacity.state / 100f,
                ramUnit = AllSettings.fpsMeterRamUnit.state
            ),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = textSize.sp,
                lineHeight = (textSize * 1.3f).sp
            )
        )
    }
}

/** One line per hardware part. A null cell value is shown as N/A. */
private fun overlayText(
    items: Set<FpsMeterItem>,
    data: FpsMeterSnapshot,
    alpha: Float,
    ramUnit: FpsMeterRamUnit
): AnnotatedString {
    class Row(val label: String, val color: Color, val cells: List<String?>)

    fun cells(vararg entries: Pair<FpsMeterItem, String?>) =
        entries.filter { it.first in items }.map { it.second }

    fun percent(value: Float?) = value?.let { "${it.roundToInt()}%" }
    fun celsius(value: Float?) = value?.let { "${it.roundToInt()}°C" }
    fun mhz(value: Int?) = value?.let { "${it}MHz" }

    //Available above used, percentage first like the other rows, with the values lined up
    val ramValues = listOf(
        FpsMeterItem.RAM_AVAILABLE to data.ramAvailableBytes,
        FpsMeterItem.RAM_USED to data.ramUsedBytes
    ).filter { it.first in items }.map { it.second }
    val ramWidth = ramValues.maxOfOrNull { bytes -> bytes?.let { ramUnit.format(it).length } ?: 0 } ?: 0
    val ramRows = ramValues.mapIndexed { index, bytes ->
        val total = data.ramTotalBytes
        val text = if (bytes != null && total != null && total > 0) {
            "${((bytes * 100.0 / total).roundToInt().toString() + "%").padEnd(4)} ${ramUnit.format(bytes).padStart(ramWidth)}"
        } else null
        Row(if (index == 0) "RAM" else "   ", ramColor, listOf(text))
    }

    val gpuCells = cells(
        FpsMeterItem.GPU_LOAD to percent(data.gpuLoad),
        FpsMeterItem.GPU_TEMP to celsius(data.gpuTemp)
    ) + listOfNotNull(
        //Left out entirely when the device denies reading it
        mhz(data.gpuFreqMhz).takeIf { FpsMeterItem.GPU_FREQ in items }
    )

    val rows = (listOf(
        Row("GPU", gpuColor, gpuCells),
        Row(
            "CPU", cpuColor, cells(
                FpsMeterItem.CPU_LOAD to percent(data.cpuLoad),
                FpsMeterItem.CPU_TEMP to celsius(data.cpuTemp),
                FpsMeterItem.CPU_FREQ to mhz(data.cpuFreqMhz)
            )
        ),
        Row("SOC", socColor, cells(FpsMeterItem.SOC_TEMP to celsius(data.socTemp))),
        Row(
            "BAT", batteryColor, cells(
                FpsMeterItem.BATTERY_LEVEL to data.batteryLevel?.let { "$it%" },
                FpsMeterItem.BATTERY_TEMP to celsius(data.batteryTemp),
                FpsMeterItem.BATTERY_POWER to data.batteryWatts?.let { String.format(Locale.US, "%.1fW", it) },
                FpsMeterItem.BATTERY_CURRENT to data.batteryMilliAmps?.let { "${it}mA" }
            )
        ),
    ) + ramRows + listOf(
        Row("SWP", swapColor, cells(FpsMeterItem.SWAP to data.swapUsedBytes?.let { ramUnit.format(it) })),
        Row(
            "FPS", fpsColor, cells(
                FpsMeterItem.FPS to data.fps.toString(),
                FpsMeterItem.FRAME_TIME to
                        if (data.fps > 0) String.format(Locale.US, "%.1fms", 1000f / data.fps) else null
            )
        )
    )).filter { it.cells.isNotEmpty() }

    return buildAnnotatedString {
        rows.forEachIndexed { index, row ->
            if (index > 0) append('\n')
            withStyle(SpanStyle(color = row.color.copy(alpha = alpha))) { append(row.label) }
            row.cells.forEach { cell ->
                append("  ")
                val color = if (cell != null) valueColor else unavailableColor
                withStyle(SpanStyle(color = color.copy(alpha = alpha))) { append(cell ?: "N/A") }
            }
        }
    }
}
