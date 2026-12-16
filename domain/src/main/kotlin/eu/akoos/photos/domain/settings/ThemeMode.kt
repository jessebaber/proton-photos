/*
 * Photos for Proton
 * Copyright (C) 2026 Akoos <https://akoos.eu>
 *
 * Source:  https://github.com/gitakoos/proton-photos
 * Website: https://www.photosforproton.eu
 *
 * This file is part of Photos for Proton.
 *
 * Photos for Proton is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 3 as
 * published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package eu.akoos.photos.domain.settings

/**
 * The theme mode key the in-app screens follow: the saved [themeMode], else the legacy [legacyDark]
 * switch, else "system", matching what Settings and the setup wizard show for a fresh install.
 */
fun themeModeKeyOf(themeMode: String?, legacyDark: Boolean?): String =
    themeMode ?: when (legacyDark) {
        true -> "dark"
        false -> "light"
        null -> "system"
    }

/** @see themeModeKeyOf */
fun resolveThemeModeKey(themeMode: String?, legacyDark: Boolean?): String =
    themeModeKeyOf(themeMode, legacyDark)
