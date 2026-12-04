/* SPDX-License-Identifier: GPL-3.0-or-later */

package com.movtery.zalithlauncher.game.control

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

/**
 * Upgrades old PojavLauncher-family control layouts in place, following
 * Zalith Launcher 1's LayoutConverter.
 */
internal object LegacyLayoutNormalizer {
    private const val UNVERSIONED_FALLBACK = 8

    /** v1 files carry no version field, but are the only ones with a single "keycode" per button. */
    fun versionOf(root: JSONObject): Int {
        if (root.has("version")) return root.optInt("version", -1)
        val first = root.optJSONArray("mControlDataList")?.optJSONObject(0)
        return if (first?.has("keycode") == true) 1 else UNVERSIONED_FALLBACK
    }

    fun normalize(root: JSONObject, version: Int, density: Float) {
        when (version) {
            1 -> upgradeV1(root, density)
            in 2..5 -> convertStrokeWidths(root, density)
            6, 7 -> squareJoysticks(root)
        }
    }

    private fun upgradeV1(root: JSONObject, density: Float) {
        root.optJSONArray("mControlDataList").each { button ->
            val codes = JSONArray()
            if (button.optBoolean("holdShift")) codes.put(340)
            if (button.optBoolean("holdCtrl")) codes.put(341)
            if (button.optBoolean("holdAlt")) codes.put(342)
            codes.put(button.optInt("keycode"))
            button.put("keycodes", codes)
            // v1 stores sizes in px
            button.put("width", button.optDouble("width", 50.0 * density) / density)
            button.put("height", button.optDouble("height", 50.0 * density) / density)
            button.put("strokeWidth", 0)
            button.put("cornerRadius", if (button.optBoolean("isRound")) 35 else 0)
        }
    }

    /** Before v6 the stroke width was a percentage of the button size. */
    private fun convertStrokeWidths(root: JSONObject, density: Float) {
        fun convert(target: JSONObject, size: JSONObject) {
            val width = size.optDouble("width", 50.0) * density
            val height = size.optDouble("height", 50.0) * density
            val px = (max(width, height) / 2 * (target.optDouble("strokeWidth", 0.0) / 100)).toInt()
            target.put("strokeWidth", px / density.toDouble())
        }
        root.optJSONArray("mControlDataList").each { convert(it, it) }
        root.optJSONArray("mDrawerDataList").each { drawer ->
            val properties = drawer.optJSONObject("properties") ?: return@each
            convert(properties, properties)
            drawer.optJSONArray("buttonProperties").each { convert(it, properties) }
        }
    }

    /** v6/v7 joysticks could be taller than wide: make them square and keep their place. */
    private fun squareJoysticks(root: JSONObject) {
        root.optJSONArray("mJoystickDataList").each { joystick ->
            val width = joystick.optDouble("width", 0.0)
            val height = joystick.optDouble("height", 0.0)
            if (width <= 0.0 || height <= width) return@each
            val ratio = height / width
            val variable = "${'$'}{height}"
            val scaled = "($ratio * $variable)"
            val x = joystick.optString("dynamicX", "")
            val y = joystick.optString("dynamicY", "")
            if (x.isNotBlank()) joystick.put("dynamicX", x.replace(variable, scaled))
            if (y.isNotBlank()) {
                joystick.put("dynamicY", y.replace(variable, scaled) + " + (${ratio - 1} * $variable)")
            }
            joystick.put("height", width)
        }
    }

    private fun JSONArray?.each(block: (JSONObject) -> Unit) {
        if (this == null) return
        for (i in 0 until length()) optJSONObject(i)?.let(block)
    }
}
