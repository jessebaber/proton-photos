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

package eu.akoos.photos.di

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import eu.akoos.photos.domain.catalog.AlbumCatalog
import eu.akoos.photos.domain.catalog.PhotoCatalog
import eu.akoos.photos.domain.catalog.SyncCatalog
import eu.akoos.photos.domain.catalog.SyncSnapshot
import eu.akoos.photos.domain.localcrypto.LocalEncryption
import eu.akoos.photos.domain.localcrypto.SettingsLockState
import eu.akoos.photos.domain.ocr.TextRecognizerFactory
import eu.akoos.photos.domain.share.ShareBackup
import eu.akoos.photos.domain.thumbnails.ThumbnailDecrypt
import eu.akoos.photos.domain.upload.LocalOverwrite
import eu.akoos.photos.domain.work.BackgroundWork

/**
 * Single entry point for presentation code that cannot take constructor injection
 * (Compose remember helpers, Application context accessors).
 * SettingsStore / BootPreferences live on SettingsStoreEntryPoint (settings-store stream).
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface PresentationEntryPoint {
    fun backgroundWork(): BackgroundWork
    fun localOverwrite(): LocalOverwrite
    fun thumbnailDecrypt(): ThumbnailDecrypt
    fun albumCatalog(): AlbumCatalog
    fun photoCatalog(): PhotoCatalog
    fun syncCatalog(): SyncCatalog
    fun syncSnapshot(): SyncSnapshot
    fun shareBackup(): ShareBackup
    fun textRecognizerFactory(): TextRecognizerFactory
    fun localEncryption(): LocalEncryption
    fun settingsLockState(): SettingsLockState
    fun updateConfirmationAccess(): UpdateConfirmationAccess
}

fun presentationEntryPoint(context: Context): PresentationEntryPoint =
    EntryPointAccessors.fromApplication(
        context.applicationContext,
        PresentationEntryPoint::class.java,
    )
