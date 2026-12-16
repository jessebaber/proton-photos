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

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import eu.akoos.photos.data.albumorder.AlbumOrderImpl
import eu.akoos.photos.data.backup.DriveCopiesImpl
import eu.akoos.photos.data.backup.SharedBackupImpl
import eu.akoos.photos.data.catalog.AlbumCatalogImpl
import eu.akoos.photos.data.catalog.ImportCatalogImpl
import eu.akoos.photos.data.catalog.LocalExifChecksImpl
import eu.akoos.photos.data.catalog.LocationCatalogImpl
import eu.akoos.photos.data.catalog.PeopleCatalogImpl
import eu.akoos.photos.data.catalog.PhotoCatalogImpl
import eu.akoos.photos.data.catalog.PhotoTextReadsImpl
import eu.akoos.photos.data.catalog.SyncCatalogImpl
import eu.akoos.photos.data.catalog.SyncSnapshotImpl
import eu.akoos.photos.data.catalog.TimelineScreenStoreImpl
import eu.akoos.photos.data.compression.VideoEncodersImpl
import eu.akoos.photos.data.debug.LargeLibrarySimImpl
import eu.akoos.photos.data.downloads.PhotoDownloadsImpl
import eu.akoos.photos.data.duplicates.LocalContentHashesImpl
import eu.akoos.photos.data.duplicates.PerceptualHashingImpl
import eu.akoos.photos.data.hidden.VaultPasswordStore
import eu.akoos.photos.data.image.StillDecodeImpl
import eu.akoos.photos.data.label.LabelBackupImpl
import eu.akoos.photos.data.label.PhotoLabelsImpl
import eu.akoos.photos.data.localcrypto.CacheFileAccessImpl
import eu.akoos.photos.data.localcrypto.LocalCryptoNoticeImpl
import eu.akoos.photos.data.localcrypto.LocalEncryptionCoordinator
import eu.akoos.photos.data.localcrypto.LocalFileAccessImpl
import eu.akoos.photos.data.localcrypto.SettingsLock
import eu.akoos.photos.data.localcrypto.VaultFileAccessImpl
import eu.akoos.photos.data.location.LocalExifBackfillImpl
import eu.akoos.photos.data.ml.FaceDetectorFactoryImpl
import eu.akoos.photos.data.ml.FaceEditsImpl
import eu.akoos.photos.data.ml.FaceIndexingImpl
import eu.akoos.photos.data.ml.FaceModelsImpl
import eu.akoos.photos.data.ml.FaceReattachImpl
import eu.akoos.photos.data.ml.MlSyncImpl
import eu.akoos.photos.data.ml.OcrModelsImpl
import eu.akoos.photos.data.ml.SemanticIndexingImpl
import eu.akoos.photos.data.ml.SemanticModelsImpl
import eu.akoos.photos.data.notification.EditUploadNotifierImpl
import eu.akoos.photos.data.ocr.InteractiveTextImpl
import eu.akoos.photos.data.ocr.TextRecognizerFactoryImpl
import eu.akoos.photos.data.offline.OfflineStorageManager
import eu.akoos.photos.data.repository.drive.ThumbnailUrlStore
import eu.akoos.photos.data.settings.AccountCleanupImpl
import eu.akoos.photos.data.settings.BackupScopeSignalsImpl
import eu.akoos.photos.data.sdk.NodeDetailsOpsImpl
import eu.akoos.photos.data.sdk.SdkCapabilityImpl
import eu.akoos.photos.data.sdk.SdkRoutesImpl
import eu.akoos.photos.data.share.ShareBackupImpl
import eu.akoos.photos.data.sharing.AlbumSharingImpl
import eu.akoos.photos.data.thumbnails.ThumbnailDecryptImpl
import eu.akoos.photos.data.transfer.DownloadCancelsImpl
import eu.akoos.photos.data.transfer.SaveBatchesImpl
import eu.akoos.photos.data.transfer.TransfersImpl
import eu.akoos.photos.data.trash.CloudTrashImpl
import eu.akoos.photos.data.upload.LocalOverwriteImpl
import eu.akoos.photos.data.updater.StagedUpdatesImpl
import eu.akoos.photos.data.updater.UpdateDownloadImpl
import eu.akoos.photos.data.updater.UpdateInstallImpl
import eu.akoos.photos.data.vault.HiddenCloudImpl
import eu.akoos.photos.data.vault.HiddenFoldersImpl
import eu.akoos.photos.data.vault.HiddenStorageImpl
import eu.akoos.photos.data.vault.HiddenVaultEditImpl
import eu.akoos.photos.data.vault.HiddenVaultIndexImpl
import eu.akoos.photos.data.vault.HiddenVaultJournalOpsImpl
import eu.akoos.photos.data.vault.HiddenVaultLeftoverImpl
import eu.akoos.photos.data.vault.HiddenVaultMaintenanceImpl
import eu.akoos.photos.data.vault.HiddenVaultRestoreImpl
import eu.akoos.photos.data.vault.VaultDiagnosticsImpl
import eu.akoos.photos.data.vault.VaultSignOutImpl
import eu.akoos.photos.data.work.BackgroundWorkImpl
import eu.akoos.photos.domain.albumorder.AlbumOrder
import eu.akoos.photos.domain.backup.DriveCopies
import eu.akoos.photos.domain.backup.SharedBackup
import eu.akoos.photos.domain.catalog.AlbumCatalog
import eu.akoos.photos.domain.catalog.ImportCatalog
import eu.akoos.photos.domain.catalog.LocalExifChecks
import eu.akoos.photos.domain.catalog.LocationCatalog
import eu.akoos.photos.domain.catalog.PeopleCatalog
import eu.akoos.photos.domain.catalog.PhotoCatalog
import eu.akoos.photos.domain.catalog.PhotoTextReads
import eu.akoos.photos.domain.catalog.SyncCatalog
import eu.akoos.photos.domain.catalog.SyncSnapshot
import eu.akoos.photos.domain.catalog.TimelineScreenStore
import eu.akoos.photos.domain.compression.VideoEncoders
import eu.akoos.photos.domain.debug.LargeLibrarySim
import eu.akoos.photos.domain.downloads.PhotoDownloads
import eu.akoos.photos.domain.duplicates.LocalContentHashes
import eu.akoos.photos.domain.duplicates.PerceptualHashing
import eu.akoos.photos.domain.image.StillDecode
import eu.akoos.photos.domain.label.LabelBackup
import eu.akoos.photos.domain.label.PhotoLabels
import eu.akoos.photos.domain.localcrypto.CacheFileAccess
import eu.akoos.photos.domain.localcrypto.LocalCryptoNotice
import eu.akoos.photos.domain.localcrypto.LocalEncryption
import eu.akoos.photos.domain.localcrypto.LocalFileAccess
import eu.akoos.photos.domain.localcrypto.SettingsLockState
import eu.akoos.photos.domain.localcrypto.VaultFileAccess
import eu.akoos.photos.domain.location.LocalExifBackfill
import eu.akoos.photos.domain.ml.FaceDetectorFactory
import eu.akoos.photos.domain.ml.FaceEdits
import eu.akoos.photos.domain.ml.FaceIndexing
import eu.akoos.photos.domain.ml.FaceModels
import eu.akoos.photos.domain.ml.FaceReattach
import eu.akoos.photos.domain.ml.MlSync
import eu.akoos.photos.domain.ml.OcrModels
import eu.akoos.photos.domain.ml.SemanticIndexing
import eu.akoos.photos.domain.ml.SemanticModels
import eu.akoos.photos.domain.notification.EditUploadNotifier
import eu.akoos.photos.domain.ocr.InteractiveText
import eu.akoos.photos.domain.ocr.TextRecognizerFactory
import eu.akoos.photos.domain.offline.OfflineStorage
import eu.akoos.photos.domain.settings.AccountCleanup
import eu.akoos.photos.domain.settings.BackupScopeSignals
import eu.akoos.photos.domain.sdk.NodeDetailsOps
import eu.akoos.photos.domain.sdk.SdkCapability
import eu.akoos.photos.domain.sdk.SdkRoutes
import eu.akoos.photos.domain.share.ShareBackup
import eu.akoos.photos.domain.sharing.AlbumSharing
import eu.akoos.photos.domain.thumbnails.ThumbnailDecrypt
import eu.akoos.photos.domain.thumbnails.ThumbnailUrls
import eu.akoos.photos.domain.transfer.DownloadCancels
import eu.akoos.photos.domain.transfer.SaveBatches
import eu.akoos.photos.domain.transfer.Transfers
import eu.akoos.photos.domain.trash.CloudTrash
import eu.akoos.photos.domain.upload.LocalOverwrite
import eu.akoos.photos.domain.updater.StagedUpdates
import eu.akoos.photos.domain.updater.UpdateDownload
import eu.akoos.photos.domain.updater.UpdateInstall
import eu.akoos.photos.domain.vault.HiddenCloud
import eu.akoos.photos.domain.vault.HiddenFolders
import eu.akoos.photos.domain.vault.HiddenStorage
import eu.akoos.photos.domain.vault.HiddenVaultEdit
import eu.akoos.photos.domain.vault.HiddenVaultIndex
import eu.akoos.photos.domain.vault.HiddenVaultJournalOps
import eu.akoos.photos.domain.vault.HiddenVaultLeftover
import eu.akoos.photos.domain.vault.HiddenVaultMaintenance
import eu.akoos.photos.domain.vault.HiddenVaultRestore
import eu.akoos.photos.domain.vault.VaultDiagnostics
import eu.akoos.photos.domain.vault.VaultPassword
import eu.akoos.photos.domain.vault.VaultSignOut
import eu.akoos.photos.domain.widget.WidgetSignOut
import eu.akoos.photos.domain.work.BackgroundWork
import eu.akoos.photos.widget.PhotoWidgetSignOut
import javax.inject.Singleton

/**
 * Binds presentation-facing domain facades to their data implementations.
 * Wave 2 switches presentation injectables onto these interfaces.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class PresentationFacadesModule {

    @Binds @Singleton abstract fun bindHiddenStorage(impl: HiddenStorageImpl): HiddenStorage
    @Binds @Singleton abstract fun bindVaultPassword(impl: VaultPasswordStore): VaultPassword
    @Binds @Singleton abstract fun bindHiddenCloud(impl: HiddenCloudImpl): HiddenCloud
    @Binds @Singleton abstract fun bindHiddenFolders(impl: HiddenFoldersImpl): HiddenFolders
    @Binds @Singleton abstract fun bindHiddenVaultIndex(impl: HiddenVaultIndexImpl): HiddenVaultIndex
    @Binds @Singleton abstract fun bindHiddenVaultEdit(impl: HiddenVaultEditImpl): HiddenVaultEdit
    @Binds @Singleton abstract fun bindHiddenVaultRestore(impl: HiddenVaultRestoreImpl): HiddenVaultRestore
    @Binds @Singleton abstract fun bindHiddenVaultLeftover(impl: HiddenVaultLeftoverImpl): HiddenVaultLeftover
    @Binds @Singleton abstract fun bindHiddenVaultJournalOps(impl: HiddenVaultJournalOpsImpl): HiddenVaultJournalOps
    @Binds @Singleton abstract fun bindVaultDiagnostics(impl: VaultDiagnosticsImpl): VaultDiagnostics
    @Binds @Singleton abstract fun bindHiddenVaultMaintenance(impl: HiddenVaultMaintenanceImpl): HiddenVaultMaintenance
    @Binds @Singleton abstract fun bindVaultSignOut(impl: VaultSignOutImpl): VaultSignOut

    @Binds @Singleton abstract fun bindOfflineStorage(impl: OfflineStorageManager): OfflineStorage
    @Binds @Singleton abstract fun bindCloudTrash(impl: CloudTrashImpl): CloudTrash
    @Binds @Singleton abstract fun bindTransfers(impl: TransfersImpl): Transfers
    @Binds @Singleton abstract fun bindAlbumSharing(impl: AlbumSharingImpl): AlbumSharing

    @Binds @Singleton abstract fun bindStagedUpdates(impl: StagedUpdatesImpl): StagedUpdates
    @Binds @Singleton abstract fun bindUpdateDownload(impl: UpdateDownloadImpl): UpdateDownload
    @Binds @Singleton abstract fun bindUpdateInstall(impl: UpdateInstallImpl): UpdateInstall

    @Binds @Singleton abstract fun bindThumbnailUrls(impl: ThumbnailUrlStore): ThumbnailUrls
    @Binds @Singleton abstract fun bindThumbnailDecrypt(impl: ThumbnailDecryptImpl): ThumbnailDecrypt

    @Binds @Singleton abstract fun bindFaceIndexing(impl: FaceIndexingImpl): FaceIndexing
    @Binds @Singleton abstract fun bindSemanticIndexing(impl: SemanticIndexingImpl): SemanticIndexing
    @Binds @Singleton abstract fun bindFaceModels(impl: FaceModelsImpl): FaceModels
    @Binds @Singleton abstract fun bindOcrModels(impl: OcrModelsImpl): OcrModels
    @Binds @Singleton abstract fun bindSemanticModels(impl: SemanticModelsImpl): SemanticModels
    @Binds @Singleton abstract fun bindMlSync(impl: MlSyncImpl): MlSync
    @Binds @Singleton abstract fun bindFaceEdits(impl: FaceEditsImpl): FaceEdits
    @Binds @Singleton abstract fun bindFaceDetectorFactory(impl: FaceDetectorFactoryImpl): FaceDetectorFactory
    @Binds @Singleton abstract fun bindFaceReattach(impl: FaceReattachImpl): FaceReattach

    @Binds @Singleton abstract fun bindPhotoLabels(impl: PhotoLabelsImpl): PhotoLabels
    @Binds @Singleton abstract fun bindLabelBackup(impl: LabelBackupImpl): LabelBackup

    @Binds @Singleton abstract fun bindPeopleCatalog(impl: PeopleCatalogImpl): PeopleCatalog
    @Binds @Singleton abstract fun bindPhotoCatalog(impl: PhotoCatalogImpl): PhotoCatalog
    @Binds @Singleton abstract fun bindAlbumCatalog(impl: AlbumCatalogImpl): AlbumCatalog
    @Binds @Singleton abstract fun bindLocationCatalog(impl: LocationCatalogImpl): LocationCatalog
    @Binds @Singleton abstract fun bindImportCatalog(impl: ImportCatalogImpl): ImportCatalog
    @Binds @Singleton abstract fun bindSyncCatalog(impl: SyncCatalogImpl): SyncCatalog
    @Binds @Singleton abstract fun bindSyncSnapshot(impl: SyncSnapshotImpl): SyncSnapshot

    @Binds @Singleton abstract fun bindBackgroundWork(impl: BackgroundWorkImpl): BackgroundWork
    @Binds @Singleton abstract fun bindPhotoDownloads(impl: PhotoDownloadsImpl): PhotoDownloads
    @Binds @Singleton abstract fun bindShareBackup(impl: ShareBackupImpl): ShareBackup
    @Binds @Singleton abstract fun bindLocalOverwrite(impl: LocalOverwriteImpl): LocalOverwrite
    @Binds @Singleton abstract fun bindEditUploadNotifier(impl: EditUploadNotifierImpl): EditUploadNotifier
    @Binds @Singleton abstract fun bindTextRecognizerFactory(impl: TextRecognizerFactoryImpl): TextRecognizerFactory

    @Binds @Singleton abstract fun bindPerceptualHashing(impl: PerceptualHashingImpl): PerceptualHashing
    @Binds @Singleton abstract fun bindLocalContentHashes(impl: LocalContentHashesImpl): LocalContentHashes
    @Binds @Singleton abstract fun bindLocalExifBackfill(impl: LocalExifBackfillImpl): LocalExifBackfill

    @Binds @Singleton abstract fun bindSharedBackup(impl: SharedBackupImpl): SharedBackup
    @Binds @Singleton abstract fun bindVideoEncoders(impl: VideoEncodersImpl): VideoEncoders
    @Binds @Singleton abstract fun bindLargeLibrarySim(impl: LargeLibrarySimImpl): LargeLibrarySim
    @Binds @Singleton abstract fun bindAccountCleanup(impl: AccountCleanupImpl): AccountCleanup

    @Binds @Singleton abstract fun bindWidgetSignOut(impl: PhotoWidgetSignOut): WidgetSignOut

    @Binds @Singleton abstract fun bindLocalEncryption(impl: LocalEncryptionCoordinator): LocalEncryption
    @Binds @Singleton abstract fun bindLocalFileAccess(impl: LocalFileAccessImpl): LocalFileAccess
    @Binds @Singleton abstract fun bindVaultFileAccess(impl: VaultFileAccessImpl): VaultFileAccess
    @Binds @Singleton abstract fun bindCacheFileAccess(impl: CacheFileAccessImpl): CacheFileAccess
    @Binds @Singleton abstract fun bindLocalCryptoNotice(impl: LocalCryptoNoticeImpl): LocalCryptoNotice

    @Binds @Singleton abstract fun bindAlbumOrder(impl: AlbumOrderImpl): AlbumOrder
    @Binds @Singleton abstract fun bindSdkCapability(impl: SdkCapabilityImpl): SdkCapability
    @Binds @Singleton abstract fun bindSdkRoutes(impl: SdkRoutesImpl): SdkRoutes
    @Binds @Singleton abstract fun bindNodeDetailsOps(impl: NodeDetailsOpsImpl): NodeDetailsOps
    @Binds @Singleton abstract fun bindStillDecode(impl: StillDecodeImpl): StillDecode

    @Binds @Singleton abstract fun bindLocalExifChecks(impl: LocalExifChecksImpl): LocalExifChecks
    @Binds @Singleton abstract fun bindPhotoTextReads(impl: PhotoTextReadsImpl): PhotoTextReads
    @Binds @Singleton abstract fun bindTimelineScreenStore(impl: TimelineScreenStoreImpl): TimelineScreenStore
    @Binds @Singleton abstract fun bindDownloadCancels(impl: DownloadCancelsImpl): DownloadCancels
    @Binds @Singleton abstract fun bindSaveBatches(impl: SaveBatchesImpl): SaveBatches
    @Binds @Singleton abstract fun bindDriveCopies(impl: DriveCopiesImpl): DriveCopies
    @Binds @Singleton abstract fun bindInteractiveText(impl: InteractiveTextImpl): InteractiveText
    @Binds @Singleton abstract fun bindBackupScopeSignals(impl: BackupScopeSignalsImpl): BackupScopeSignals

    companion object {
        @Provides @Singleton
        fun provideSettingsLockState(): SettingsLockState = SettingsLock
    }
}
