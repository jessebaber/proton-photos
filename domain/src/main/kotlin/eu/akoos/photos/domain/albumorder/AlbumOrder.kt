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

package eu.akoos.photos.domain.albumorder

import kotlinx.coroutines.flow.Flow

data class StoredAlbumOrder(val mode: String? = null, val arrangement: List<String> = emptyList()) {
    val hasArrangement: Boolean get() = arrangement.isNotEmpty()
}

interface AlbumOrder {
    fun observe(userKey: String, albumKey: String): Flow<StoredAlbumOrder>
    fun observeModes(userKey: String): Flow<Map<String, String>>
    fun observeNewestPhotoTimes(userKey: String): Flow<Map<String, Long>>
    suspend fun arrangement(userKey: String, albumKey: String): List<String>
    suspend fun setMode(userKey: String, albumKey: String, mode: String, nowMs: Long = System.currentTimeMillis())
    suspend fun saveCustom(userKey: String, albumKey: String, keys: List<String>, nowMs: Long = System.currentTimeMillis())

    companion object {
        const val LOCAL_USER = "local"
        fun folderKey(name: String): String = "folder:$name"
        const val MODE_NEWEST = "newest"
        const val MODE_OLDEST = "oldest"
        const val MODE_CUSTOM = "custom"
    }
}
