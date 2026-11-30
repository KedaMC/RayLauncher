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

package com.movtery.zalithlauncher.components.jre

/** A single downloadable runtime archive */
data class RuntimePackage(val sha1: String, val size: Long)

/**
 * @param version Written into the installed runtime, bump it to make launchers reinstall
 * @param packages Archives by file name
 */
data class RuntimeRelease(val version: String, val packages: Map<String, RuntimePackage>)

/**
 * Runtimes are not bundled, they are downloaded from the `runtimes` directory of the repository.
 * [BASE_URL] is pinned to a commit so released APKs keep working when branches change.
 * When updating a runtime, update the commit, version, hashes and sizes together.
 */
object RuntimeCatalog {
    const val BASE_URL = "https://raw.githubusercontent.com/KedaMC/RayLauncher/81e2323393ddb80aebc8316b41719d301cbf8e5f/runtimes"

    val releases: Map<Jre, RuntimeRelease> = mapOf(
        Jre.JRE_8 to RuntimeRelease(
            "3",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("20881ff394dbeedd374e09a614f3cd8ad66d6f11", 3386520L),
                "bin-arm64.tar.xz" to RuntimePackage("cfb6e6b1b7293c3b332acf208f1c640d0fef5005", 4385620L),
                "universal.tar.xz" to RuntimePackage("97cc7e2b0dad299e73b01768bb252f7555ff4d4a", 9561448L)
            )
        ),
        Jre.JRE_17 to RuntimeRelease(
            "3",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("ea6542ab59a1002a204fa739d0513e9322f5f386", 4058676L),
                "bin-arm64.tar.xz" to RuntimePackage("23b80eead8663398f41b315ade5c51dbc7049d08", 4580344L),
                "universal.tar.xz" to RuntimePackage("48805b69f864948d5f93647d668e80ff7e5ec9c0", 17155612L)
            )
        ),
        Jre.JRE_21 to RuntimeRelease(
            "3",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("d7b15a9313975552dc0b034ff6245a9c10edd0f8", 5668244L),
                "bin-arm64.tar.xz" to RuntimePackage("efe98bb6652ec0fb741eccb1fd29f6cc14d5c433", 4804640L),
                "universal.tar.xz" to RuntimePackage("149b748a0aad15f3904779a829dcaede9110529f", 19122240L)
            )
        ),
        Jre.JRE_25 to RuntimeRelease(
            "3",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("22bf20147499340adb4e6db9afcf2c009813c977", 4216848L),
                "bin-arm64.tar.xz" to RuntimePackage("d69fde3b9dc4047adb07affb599dc1d3002d4631", 5449904L),
                "universal.tar.xz" to RuntimePackage("df246af318cd420cd666441da37ce7890ea04fce", 32913776L)
            )
        )
    )
}
