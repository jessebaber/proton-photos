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
 * Synchronous boot-time preference reads (theme, language, seamless grid, album grid)
 * that must not wait on DataStore. Implementations mirror SharedPreferences.
 */
interface BootPreferences {
    fun themeMode(): String
    fun writeThemeMode(value: String)
    fun languageTag(): String
    fun writeLanguageTag(value: String)
    fun seamlessGrid(): Boolean
    fun writeSeamlessGrid(value: Boolean)
    fun albumGridColumns(): Int
    fun writeAlbumGridColumns(value: Int)
    fun albumShowCollection(): Boolean
    fun writeAlbumShowCollection(value: Boolean)
    fun albumsViewMode(): Int?
    fun writeAlbumsViewMode(value: Int)

    /**
     * Theme mode key in-app screens follow: saved [themeMode], else legacy [legacyDark], else "system".
     * Presentation reads this instead of the data-layer helper.
     */
    fun resolveThemeModeKey(themeMode: String?, legacyDark: Boolean?): String =
        themeModeKeyOf(themeMode, legacyDark)
}
