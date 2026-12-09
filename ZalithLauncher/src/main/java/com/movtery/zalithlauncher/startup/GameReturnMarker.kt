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

package com.movtery.zalithlauncher.startup

import com.movtery.zalithlauncher.path.PathManager
import java.io.File

/**
 * Set while a game runs and after it exits (also by a crash or a killed game process), until the launcher
 * is shown again. The launcher is then entered again, not freshly, so the startup video stays away.
 * A file is used since the game runs in its own process.
 */
object GameReturnMarker {
    private val marker: File
        get() = File(PathManager.DIR_FILES_PRIVATE, "game_return")

    fun mark() {
        runCatching { marker.writeText(System.currentTimeMillis().toString()) }
    }

    /** @return whether a game ran since the launcher was last shown, the mark is removed */
    fun consume(): Boolean = runCatching { marker.delete() }.getOrDefault(false)
}
