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

package eu.akoos.photos.domain.details

sealed interface AuthorCheck {
    data class Verified(val address: String?) : AuthorCheck
    data class Failed(val claimed: String?, val reason: String?) : AuthorCheck
}

data class DriveRevisionFacts(
    val uid: String? = null,
    val creationTimeMs: Long? = null,
    val contentAuthor: AuthorCheck? = null,
    val storageSize: Long? = null,
    val claimedSize: Long? = null,
    val claimedModificationTimeMs: Long? = null,
    val sha1: String? = null,
    val sha1Verified: Boolean = false,
    val isImported: Boolean? = null,
)

data class DriveNodeFacts(
    val uid: String,
    val parentUid: String? = null,
    val name: String? = null,
    val keyAuthor: AuthorCheck? = null,
    val nameAuthor: AuthorCheck? = null,
    val directRole: String? = null,
    val type: String? = null,
    val mediaType: String? = null,
    val isShared: Boolean? = null,
    val isSharedByUrl: Boolean? = null,
    val creationTimeMs: Long? = null,
    val modificationTimeMs: Long? = null,
    val totalStorageSize: Long? = null,
    val activeRevision: DriveRevisionFacts? = null,
)
