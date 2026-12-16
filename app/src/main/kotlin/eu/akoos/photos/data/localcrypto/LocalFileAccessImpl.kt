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

package eu.akoos.photos.data.localcrypto

import android.content.Context
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.akoos.photos.domain.localcrypto.CacheFileAccess
import eu.akoos.photos.domain.localcrypto.LocalCryptoNotice
import eu.akoos.photos.domain.localcrypto.LocalFileAccess
import eu.akoos.photos.domain.localcrypto.VaultFileAccess
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalFileAccessImpl @Inject constructor() : LocalFileAccess {
    override fun plainLength(file: File): Long = LocalFiles.plainLength(file)
    override fun isEncrypted(file: File): Boolean = LocalFiles.isEncrypted(file)
    override fun decodeBounds(file: File): Pair<Int, Int>? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        LocalFiles.decodeBitmap(null, file, bounds)
        return if (bounds.outWidth > 0 && bounds.outHeight > 0) bounds.outWidth to bounds.outHeight else null
    }
}

@Singleton
class VaultFileAccessImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : VaultFileAccess {
    override fun workDirPath(filesDir: File): String = VaultFiles.workDir(context).absolutePath
    override fun plainStagingDirPath(filesDir: File): String = VaultFiles.plainStagingDir(context).absolutePath
}

@Singleton
class CacheFileAccessImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : CacheFileAccess {
    override fun encryptingCopy(source: File, dest: File) {
        CacheFiles.encryptingStream(dest.outputStream(), context).use { output ->
            source.inputStream().use { it.copyTo(output) }
        }
    }
}

@Singleton
class LocalCryptoNoticeImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocalCryptoNotice {
    override fun isNoticeDue(): Boolean = LocalCrypto.isNoticeDue(context)
    override fun clearNotice() = LocalCrypto.clearNotice(context)
}
