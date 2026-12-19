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

package com.movtery.zalithlauncher.game.control

import com.movtery.layer_controller.data.lang.TranslatableString
import com.movtery.layer_controller.layout.ControlLayout
import com.movtery.layer_controller.layout.EmptyControlLayout
import com.movtery.zalithlauncher.game.control.zl1.Zl1InfoData
import com.movtery.zalithlauncher.game.control.zl1.Zl1LayoutLoader
import org.json.JSONObject
import java.io.File

/**
 * Helpers for Zalith Launcher 1 layouts. They are stored untouched (native ZL1 JSON)
 * as `<name>.zl1.json`, so the ported engine always runs exactly what the user imported.
 */
object Zl1Layouts {
    const val SUFFIX = ".zl1.json"
    private const val INFO_KEY = "mControlInfoDataList"

    fun isZl1File(file: File) = file.name.endsWith(SUFFIX, ignoreCase = true)

    /** Validates a ZL1 layout, throws if it can't be run by the engine. */
    fun validate(json: String) {
        Zl1LayoutLoader.parse(json)
    }

    fun readInfo(file: File): Zl1InfoData {
        return Zl1LayoutLoader.parse(file.readText()).mControlInfoDataList ?: Zl1InfoData()
    }

    private fun clean(value: String?, fallback: String): String =
        value?.takeIf { it.isNotBlank() && it != "null" } ?: fallback

    /** A native layout that only carries the info, used by the layout manager UI. */
    fun placeholderLayout(file: File): ControlLayout {
        val info = readInfo(file)
        fun text(value: String) = TranslatableString(default = value, matchQueue = emptyList())
        return EmptyControlLayout.copy(
            info = ControlLayout.Info(
                name = text(clean(info.name, file.name.removeSuffix(SUFFIX))),
                author = text(clean(info.author, "")),
                description = text(clean(info.desc, "")),
                versionCode = 0,
                versionName = clean(info.version, "")
            )
        )
    }

    /** Updates only the info block of the raw file, everything else stays byte-for-byte meaningful. */
    fun writeInfo(file: File, name: String, author: String, description: String, version: String) {
        val root = JSONObject(file.readText())
        val info = root.optJSONObject(INFO_KEY) ?: JSONObject().also { root.put(INFO_KEY, it) }
        info.put("name", name)
        info.put("author", author)
        info.put("desc", description)
        info.put("version", version)
        file.writeText(root.toString())
    }
}
