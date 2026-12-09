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

package com.movtery.cardgrid.model

/**
 * A free canvas the size of its container. Card layouts are measured in dp: there are no cells to
 * snap to and cards may overlap. The card touched last is on top.
 * @param contentUnitSize size (dp) of the unit card contents measure their span in
 * @param contentColumns reference width of card contents, in those units
 */
data class Workspace(
    val contentUnitSize: Float,
    val contentColumns: Int
)
