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

package eu.akoos.photos.data.sdk

import eu.akoos.photos.data.details.AuthorCheck as DataAuthorCheck
import eu.akoos.photos.data.details.DriveNodeFacts as DataFacts
import eu.akoos.photos.data.details.DriveRevisionFacts as DataRevision
import eu.akoos.photos.domain.details.AuthorCheck
import eu.akoos.photos.domain.details.DriveNodeFacts
import eu.akoos.photos.domain.details.DriveRevisionFacts
import eu.akoos.photos.domain.sdk.NodeDetailsOps
import me.proton.core.domain.entity.UserId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NodeDetailsOpsImpl @Inject constructor(
    private val ops: SdkNodeDetailsOps,
) : NodeDetailsOps {
    override suspend fun nodeFacts(userId: UserId, volumeId: String, linkId: String): DriveNodeFacts? {
        val node = ops.node(userId, volumeId, linkId) ?: return null
        return driveNodeFactsOf(volumeId, linkId, node, link = null)?.toDomain()
    }
}

private fun DataAuthorCheck.toDomain(): AuthorCheck = when (this) {
    is DataAuthorCheck.Verified -> AuthorCheck.Verified(address)
    is DataAuthorCheck.Failed -> AuthorCheck.Failed(claimed, reason)
}

private fun DataRevision.toDomain() = DriveRevisionFacts(
    uid = uid,
    creationTimeMs = creationTimeMs,
    contentAuthor = contentAuthor?.toDomain(),
    storageSize = storageSize,
    claimedSize = claimedSize,
    claimedModificationTimeMs = claimedModificationTimeMs,
    sha1 = sha1,
    sha1Verified = sha1Verified,
    isImported = isImported,
)

private fun DataFacts.toDomain() = DriveNodeFacts(
    uid = uid,
    parentUid = parentUid,
    name = name,
    keyAuthor = keyAuthor?.toDomain(),
    nameAuthor = nameAuthor?.toDomain(),
    directRole = directRole,
    type = type,
    mediaType = mediaType,
    isShared = isShared,
    isSharedByUrl = isSharedByUrl,
    creationTimeMs = creationTimeMs,
    modificationTimeMs = modificationTimeMs,
    totalStorageSize = totalStorageSize,
    activeRevision = activeRevision?.toDomain(),
)
