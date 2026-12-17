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

package eu.akoos.photos.data.albumorder

import eu.akoos.photos.domain.albumorder.AlbumOrder
import eu.akoos.photos.domain.albumorder.StoredAlbumOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlbumOrderImpl @Inject constructor(
    private val repository: AlbumOrderRepository,
) : AlbumOrder {
    override fun observe(userKey: String, albumKey: String): Flow<StoredAlbumOrder> =
        repository.observe(userKey, albumKey).map { StoredAlbumOrder(it.mode, it.arrangement) }

    override fun observeModes(userKey: String): Flow<Map<String, String>> = repository.observeModes(userKey)

    override fun observeNewestPhotoTimes(userKey: String): Flow<Map<String, Long>> =
        repository.observeNewestPhotoTimes(userKey)

    override suspend fun arrangement(userKey: String, albumKey: String): List<String> =
        repository.arrangement(userKey, albumKey)

    override suspend fun setMode(userKey: String, albumKey: String, mode: String, nowMs: Long) =
        repository.setMode(userKey, albumKey, mode, nowMs)

    override suspend fun saveCustom(userKey: String, albumKey: String, keys: List<String>, nowMs: Long) =
        repository.saveCustom(userKey, albumKey, keys, nowMs)
}

