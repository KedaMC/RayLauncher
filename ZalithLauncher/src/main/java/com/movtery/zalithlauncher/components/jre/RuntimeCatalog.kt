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
    const val BASE_URL = "https://raw.githubusercontent.com/KedaMC/RayLauncher/a69842f817c096882f35b0a7bd06a88d099dbd18/runtimes"

    val releases: Map<Jre, RuntimeRelease> = mapOf(
        Jre.JRE_8 to RuntimeRelease(
            "4",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("575db654cd67119d292ce6f456f8ccab1389eea9", 3968804L),
                "bin-arm64.tar.xz" to RuntimePackage("7cb1be139ab6714e95573a3d849730709c4208c0", 5514944L),
                "universal.tar.xz" to RuntimePackage("a750ccf670bdf06c6b6a3a0820bd4862a2d2ecde", 9553940L)
            )
        ),
        Jre.JRE_17 to RuntimeRelease(
            "4",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("4e8997a677acd6059829c6878446824eaae57178", 3390056L),
                "bin-arm64.tar.xz" to RuntimePackage("90f500d3ac5456a439596ba97ab09388ba3db924", 5169764L),
                "universal.tar.xz" to RuntimePackage("da0f8145b60fbd154fd0b958700d2ed349452bbd", 22018336L)
            )
        ),
        Jre.JRE_21 to RuntimeRelease(
            "4",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("fafb8044e7e2e7dd1067b73704d783aa3a11a33d", 3455188L),
                "bin-arm64.tar.xz" to RuntimePackage("9c829d72f4d244c25b9f7d254902bfd8eb40cac9", 5468780L),
                "universal.tar.xz" to RuntimePackage("abf75b9591b80ed22800b385ce14722993e91d9b", 23645268L)
            )
        ),
        Jre.JRE_25 to RuntimeRelease(
            "4",
            mapOf(
                "bin-arm.tar.xz" to RuntimePackage("39ed7b05d473de95f9a7900c0a67cf78966b4c3d", 3566060L),
                "bin-arm64.tar.xz" to RuntimePackage("c41dd5cb8ca8278383b3bd2dbfd2612b6fb3bf29", 5687504L),
                "universal.tar.xz" to RuntimePackage("081174b4941a6c5088af301d148cad4b009601aa", 23544992L)
            )
        )
    )
}
