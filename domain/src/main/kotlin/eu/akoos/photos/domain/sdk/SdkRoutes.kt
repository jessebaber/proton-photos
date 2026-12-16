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

package eu.akoos.photos.domain.sdk

import kotlinx.coroutines.flow.Flow

/** Which Drive features are routed through the SDK vs the legacy client. */
enum class SdkRoute {
    TAGS, TRASH, DOWNLOAD, UPLOAD, ALBUMS, EVENTS, SHARED, SHARED_BY_ME,
    SAVE_TO_LIBRARY, TIMELINE, ALBUM_LIST, ALBUM_PHOTOS, THUMBNAILS,
}

interface SdkRoutes {
    val isCapable: Boolean
    val switchedOn: Flow<Set<SdkRoute>>
    suspend fun setSwitchedOn(route: SdkRoute, on: Boolean)
    suspend fun isOn(route: SdkRoute): Boolean
}
