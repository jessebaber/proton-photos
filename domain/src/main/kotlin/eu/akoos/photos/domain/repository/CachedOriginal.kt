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

package eu.akoos.photos.domain.repository

import java.io.File

/**
 * A full-size photo held in the download cache. The bytes on disk may be encrypted; only
 * [storedFile], [exists] and [plainLength] are visible here. Opening or copying plaintext is a
 * data-layer concern.
 */
interface CachedOriginal {
    /** The on-disk cache file (possibly encrypted). */
    val storedFile: File

    /** Whether [storedFile] is a non-empty file. */
    fun exists(): Boolean

    /** The size of the photo itself, not of the file holding it. */
    val plainLength: Long
}
