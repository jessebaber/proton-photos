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

package eu.akoos.photos.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.proton.core.domain.entity.UserId

/** The classified library: per category id, the photo keys that carry it, best score first. */
class ThemeSnapshot(val keysByCategory: Map<Int, List<String>>) {
    companion object {
        val EMPTY = ThemeSnapshot(emptyMap())
    }
}

/**
 * The on-device content themes of the library, computed from the CLIP image embeddings the semantic
 * index already stores and the text embeddings of the fixed prompt table.
 */
interface ThemeIndex {
    /**
     * The themes of [userId]'s library, emitted once from the cache at once and again after each settled
     * change of the embedding count. Runs off the main thread.
     */
    fun observe(userId: UserId?): Flow<ThemeSnapshot>

    /** The photo keys of the category a typed [query] names, best first, or empty when it names none or
     *  nothing is classified. */
    suspend fun keysForQuery(query: String, userId: UserId?): List<String>
}
