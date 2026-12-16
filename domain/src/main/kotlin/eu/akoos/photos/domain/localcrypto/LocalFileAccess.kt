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

package eu.akoos.photos.domain.localcrypto

import java.io.File

/**
 * Presentation-safe access to encrypted local / vault / cache files.
 * URI and Context stay in the data Impl; callers pass string URIs and absolute paths.
 */
interface LocalFileAccess {
    fun plainLength(file: File): Long
    fun isEncrypted(file: File): Boolean
    fun decodeBounds(file: File): Pair<Int, Int>?
}

interface VaultFileAccess {
    fun workDirPath(filesDir: File): String
    fun plainStagingDirPath(filesDir: File): String
}

interface CacheFileAccess {
    fun encryptingCopy(source: File, dest: File)
}

interface LocalCryptoNotice {
    fun isNoticeDue(): Boolean
    fun clearNotice()
}
