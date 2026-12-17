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

package eu.akoos.photos.data.backup

import eu.akoos.photos.data.sharedbackup.DriveCopiesMemory
import eu.akoos.photos.domain.backup.DriveCopies
import eu.akoos.photos.domain.backup.DriveDeviceCopies
import javax.inject.Inject
import javax.inject.Singleton
import eu.akoos.photos.data.sharedbackup.DriveDeviceCopies as DataCopies

@Singleton
class DriveCopiesImpl @Inject constructor(
    private val memory: DriveCopiesMemory,
) : DriveCopies {
    override fun get(userId: String): List<DriveDeviceCopies>? =
        memory.get(userId)?.map { it.toDomain() }

    override fun put(userId: String, devices: List<DriveDeviceCopies>) {
        memory.put(userId, devices.map { DataCopies(it.deviceId, it.name, it.lastSavedMs, it.nodeUids) })
    }

    override fun drop(userId: String, deviceId: String) = memory.drop(userId, deviceId)
}

private fun DataCopies.toDomain() = DriveDeviceCopies(deviceId, name, lastSavedMs, nodeUids)

