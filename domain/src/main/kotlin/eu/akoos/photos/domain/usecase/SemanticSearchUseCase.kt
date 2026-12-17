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

import me.proton.core.domain.entity.UserId

data class SemanticHit(val photoKey: String, val score: Float)

interface SemanticSearchUseCase {
    suspend fun search(query: String, userId: UserId?, limit: Int = DEFAULT_LIMIT): List<SemanticHit>
    suspend fun searchKeys(query: String, userId: UserId?, limit: Int = DEFAULT_LIMIT): List<String>

    /** Embeds [texts] with the on-device text encoder, or null while the model is not present. */
    suspend fun embedTexts(texts: List<String>): List<FloatArray>?

    /** Opens the text encoder for [userId] ahead of a search, when the model is on the device. */
    fun warmUp(userId: UserId?)

    /** Drops the in-memory vector cache held while Search is open. */
    fun releaseVectors()

    companion object {
        const val DEFAULT_LIMIT = 200
    }
}
