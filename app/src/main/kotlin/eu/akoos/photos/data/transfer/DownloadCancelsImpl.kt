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

package eu.akoos.photos.data.transfer

import eu.akoos.photos.domain.transfer.DownloadCancels
import eu.akoos.photos.domain.transfer.SaveBatchRecord
import eu.akoos.photos.domain.transfer.SaveBatches
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadCancelsImpl @Inject constructor() : DownloadCancels {
    private val cancels = ItemCancels()
    override fun cancel(key: String) = cancels.cancel(key)
    override fun isCancelled(key: String): Boolean = cancels.isCancelled(key)
    override fun clear() = cancels.clear()
}

@Singleton
class SaveBatchesImpl @Inject constructor() : SaveBatches {
    override fun create(filesDirPath: String, batchId: String, batch: SaveBatchRecord) {
        SaveBatchStore(File(filesDirPath), batchId).create(
            SaveBatchStore.Batch(batch.userId, batch.linkIds, batch.onDeviceCount),
        )
    }

    override fun delete(filesDirPath: String, batchId: String) {
        SaveBatchStore(File(filesDirPath), batchId).delete()
    }
}

