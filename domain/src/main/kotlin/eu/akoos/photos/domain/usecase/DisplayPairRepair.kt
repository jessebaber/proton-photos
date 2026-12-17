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

/**
 * Links a device file to its Drive photo after a reinstall, when the file holds the photo's bytes.
 * Android/DataStore/Room work stays in the data-layer implementation.
 */
interface DisplayPairRepair {
    /**
     * One run for the signed-in account. Returns the files it linked, or null when it could not start:
     * no account, no complete listing, or no device list yet (the first device scan of an install has
     * not been written).
     */
    suspend fun runForPrimaryUser(): Int?
}

/** How long one run, periodic or one-off, spends linking device files to their Drive photos at most. */
const val PAIR_REPAIR_TIME_LIMIT_MS: Long = 2L * 60 * 1000
