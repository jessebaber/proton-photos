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

package eu.akoos.photos.domain.debug

import kotlinx.coroutines.flow.Flow

/** DEBUG SDK-route switches exposed to settings presentation. Names match data [SdkRoute]. */
enum class SdkDebugRoute(val label: String) {
    TAGS("tags"),
    TRASH("trash"),
    DOWNLOAD("download"),
    UPLOAD("upload"),
    ALBUMS("albums"),
    EVENTS("events"),
    SHARED("shared"),
    SHARED_BY_ME("shared-by-me"),
    SAVE_TO_LIBRARY("save-to-library"),
    TIMELINE("timeline"),
    ALBUM_LIST("album-list"),
    ALBUM_PHOTOS("album-photos"),
    THUMBNAILS("thumbnails"),
}

/** DEBUG SDK-route switches and capability gate. */
interface SdkDebugRoutes {
    val isCapable: Boolean
    val switchedOn: Flow<Set<SdkDebugRoute>>
    suspend fun setSwitchedOn(route: SdkDebugRoute, on: Boolean)
}
