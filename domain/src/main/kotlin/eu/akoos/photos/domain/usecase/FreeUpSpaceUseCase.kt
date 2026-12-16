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

import eu.akoos.photos.domain.usecase.PendingDeleteCheck
import eu.akoos.photos.domain.usecase.FreeUpResult
import eu.akoos.photos.domain.entity.SyncState
import eu.akoos.photos.domain.entity.SyncStatus
import me.proton.core.domain.entity.UserId

sealed interface FreeUpResult<out Consent> {
    /** [skipped] counts device copies this app could not delete itself on Android 10 and older,
     *  where there is no system dialog to ask for them. [unchecked] counts the copies kept because
     *  they could not be checked against their backup ([FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE],
     *  [FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED]). */
    data class Done(val freed: Int, val skipped: Int = 0, val unchecked: Int = 0) : FreeUpResult<Nothing>

    /** Android 11+: the system delete dialog must be shown for [localUris], at most
     *  [FreeUpSpaceUseCase.DELETE_REQUEST_MAX_URIS] of them. [remaining] are the confirmed copies still
     *  waiting for a dialog of their own, asked for through [FreeUpSpaceUseCase.consentFor] once this
     *  one is answered. [unchecked] is as in [Done], for the copies checked so far. */
    data class NeedsPermission<Consent>(
        val pendingIntent: Consent,
        val localUris: List<String>,
        val remaining: List<SyncState> = emptyList(),
        val unchecked: Int = 0,
    ) : FreeUpResult<Consent>
}

/** [FreeUpSpaceUseCase.confirmPendingDeletes]'s answer: the rows that may be deleted now, the ones kept because their
 *  Drive copy is short, which are deleted once their whole backup is up, and the ones a later check
 *  must look at again . */
data class PendingDeleteCheck(
    val deletable: List<SyncState>,
    val afterWholeBackup: List<SyncState>,
    val checkAgain: List<SyncState> = emptyList(),
)

/**
 * Reclaims device copies of photos already backed up to Drive. [C] is the platform consent payload
 * ([android.app.PendingIntent] in the Android binding).
 */
interface FreeUpSpaceUseCase<C> {
    enum class DeviceCopyCheck {
        /** The bytes are the ones backed up, or are on Drive as they are: safe to delete. */
        UNCHANGED,

        /** The file changed since its backup: kept, and queued to be backed up again. */
        CHANGED,

        /**
         * Drive's copy holds fewer bytes than the device file it claims to be: kept, the Drive copy recorded
         * as short ([ShortCloudCopyStore]) so nothing pairs with it again, and the file queued to be backed up
         * again whole.
         */
        SHORT_ON_DRIVE,

        /** The file could not be read just now: kept as it is, and checked again next run. */
        UNREADABLE,

        /**
         * The file was read, but nothing tells whether it still holds what was backed up: kept, left
         * out of the free-up list until the file changes ([FreeUpUncheckedStore]), and not backed up
         * again, since that could put a second copy of the same photo on Drive.
         */
        UNCHECKED,
    }

    suspend fun candidates(
        userId: UserId,
        olderThanMs: Long,
        protectDownloaded: Boolean = false,
    ): List<SyncState>

    suspend fun verifyActiveBackups(
        userId: UserId,
        candidates: List<SyncState>,
    ): List<SyncState>

    suspend fun confirmForDeletion(userId: UserId, rows: List<SyncState>): List<SyncState>

    suspend fun confirmPendingDeletes(userId: UserId, rows: List<SyncState>): PendingDeleteCheck

    suspend operator fun invoke(
        userId: UserId,
        olderThanMs: Long,
        protectDownloaded: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): FreeUpResult<C>

    suspend fun sweepConfirmed(
        userId: UserId,
        olderThanMs: Long,
        protectDownloaded: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): FreeUpResult<C>

    suspend fun verifyAndReclaim(
        userId: UserId,
        candidates: List<SyncState>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): FreeUpResult<C>

    suspend fun consentFor(
        userId: UserId,
        rows: List<SyncState>,
        freed: Int = 0,
        deviceChecked: Boolean = false,
        unchecked: Int = 0,
    ): FreeUpResult<C>

    suspend fun reclaimCandidates(
        candidates: List<SyncState>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): FreeUpResult<C>

    companion object {
        const val VERIFY_CHUNK = 50

        /** The most URIs one system delete request may carry (Android caps it); a larger set is asked
         *  for in several dialogs. */
        const val DELETE_REQUEST_MAX_URIS = 2_000

        /** [rows] split into the first system dialog's worth, in order, and the rest. Pure. */
        fun <T> splitForConsent(rows: List<T>, max: Int = DELETE_REQUEST_MAX_URIS): Pair<List<T>, List<T>> =
            rows.take(max) to rows.drop(max)

        /** DATE_MODIFIED is in whole seconds while the backup stamp is in milliseconds. */
        private const val MODIFIED_SLACK_MS = 2_000L

        /** How long before its row was linked a download's copy may have been written: the save and the
         *  link run back to back, a large video's copy included. */
        private const val LINKED_WRITE_WINDOW_MS = 10 * 60_000L

        /**
         * Whether a device copy still holds what was backed up, from what was measured of it: its size
         * [deviceSizeBytes] and DATE_MODIFIED [deviceModifiedSec] (0 when the device keeps none), its
         * SHA-1 [deviceSha1] (null when it could not be read), whether those bytes are on Drive as they
         * are [deviceOnDrive], and the Drive copy's content hash [driveHash]. Pure.
         *
         * A wrong CHANGED puts a second copy of the photo on Drive and a wrong UNCHANGED deletes the only
         * copy of an edit, so CHANGED needs evidence of a write, and a copy that cannot be told apart is
         * UNCHECKED: kept, and neither deleted nor backed up again.
         *
         * In order:
         * - bytes that could not be read are UNREADABLE;
         * - a Drive copy that holds fewer bytes than the device file it claims to be ([driveShort]) is
         *   SHORT_ON_DRIVE, whatever the hashes say: the device copy may be the only whole one;
         * - bytes Drive holds as they are are UNCHANGED, and so are bytes with the hash the row recorded,
         *   on a row from before device bytes were recorded only when written as the row was stamped;
         * - a Drive copy whose content hash is no longer the one paired is UNCHECKED: the device copy may
         *   be the only one of what was backed up;
         * - a row that recorded what the device file held ([SyncState.originalHash]: as the backup read
         *   it, or as this app last wrote it itself) is decided by that alone;
         * - a copy the photo editor saved ([editorCopy]) is UNCHECKED: its backup is the editor's own upload
         *   of a second encoding of the edit, which may hold other bytes (another format, other metadata),
         *   so neither size nor time tells that Drive holds these;
         * - otherwise the row's hash may be that of rewritten upload bytes, so size and modified time
         *   decide: a file written after the backup is CHANGED. At a size other than the recorded one it is
         *   CHANGED for an uploaded row, which records the device size, and UNCHECKED for a download, whose
         *   row recorded the Drive size before the app stamped a date or place into the saved copy. At the
         *   recorded size, written before the backup, it is UNCHANGED, except that a download row with no
         *   recorded bytes is UNCHANGED only when its file was written just before the row was linked: an
         *   older version linked a gallery file it found by name and size alone, which can be a different
         *   photo. No size to compare, or no modified time to tell the same size apart by, is UNCHECKED.
         */
        fun deviceCopyVerdict(
            row: SyncState,
            deviceSizeBytes: Long,
            deviceModifiedSec: Long,
            deviceSha1: String?,
            deviceOnDrive: Boolean,
            driveHash: String?,
            driveShort: Boolean = false,
            editorCopy: Boolean = false,
        ): DeviceCopyCheck {
            if (deviceSha1 == null) return DeviceCopyCheck.UNREADABLE
            if (driveShort) return DeviceCopyCheck.SHORT_ON_DRIVE
            if (deviceOnDrive) return DeviceCopyCheck.UNCHANGED
            val pairedHash = row.cloudHash
            if (!pairedHash.isNullOrEmpty() && !driveHash.isNullOrEmpty() && pairedHash != driveHash) {
                return DeviceCopyCheck.UNCHECKED
            }
            if (row.localHash.isNotEmpty() && deviceSha1.equals(row.localHash, ignoreCase = true)) {
                if (!row.originalHash.isNullOrEmpty()) return DeviceCopyCheck.UNCHANGED
                // Rows from before device bytes were recorded: an older version adopted the file's own
                // hash for a download row, also for a file it had linked by name and size alone, so the
                // match counts only for a file written as its row was stamped.
                val stampedAt = row.backedUpAtMs ?: return DeviceCopyCheck.UNCHECKED
                return if (deviceModifiedSec > 0L && deviceModifiedSec * 1000L >= stampedAt - LINKED_WRITE_WINDOW_MS) {
                    DeviceCopyCheck.UNCHANGED
                } else {
                    DeviceCopyCheck.UNCHECKED
                }
            }
            val originalHash = row.originalHash
            if (!originalHash.isNullOrEmpty()) {
                return if (deviceSha1.equals(originalHash, ignoreCase = true)) {
                    DeviceCopyCheck.UNCHANGED
                } else {
                    DeviceCopyCheck.CHANGED
                }
            }
            if (editorCopy) return DeviceCopyCheck.UNCHECKED
            val backedUpAtMs = row.backedUpAtMs ?: return DeviceCopyCheck.UNCHECKED
            if (deviceModifiedSec > 0L && deviceModifiedSec * 1000L > backedUpAtMs + MODIFIED_SLACK_MS) {
                return DeviceCopyCheck.CHANGED
            }
            if (row.sizeBytes <= 0L || deviceSizeBytes <= 0L) return DeviceCopyCheck.UNCHECKED
            if (deviceSizeBytes != row.sizeBytes) {
                return if (row.localHash.isNotEmpty()) DeviceCopyCheck.CHANGED else DeviceCopyCheck.UNCHECKED
            }
            if (deviceModifiedSec <= 0L) return DeviceCopyCheck.UNCHECKED
            if (row.localHash.isEmpty() && deviceModifiedSec * 1000L < backedUpAtMs - LINKED_WRITE_WINDOW_MS) {
                return DeviceCopyCheck.UNCHECKED
            }
            return DeviceCopyCheck.UNCHANGED
        }

        /**
         * Whether free-up-space may reclaim the device copy behind [state]: true only for a photo
         * whose cloud copy is confirmed, i.e. a SYNCED row carrying a real backedUpAtMs stamp that
         * predates [olderThanMs]. Pure and side-effect-free so the reclamation gate can be pinned by
         * a plain JVM test.
         *
         * A LOCAL_ONLY / CLOUD_ONLY / UPLOADING / HIDDEN row, or a SYNCED row with a null backedUpAtMs
         * (only name/size-paired to a cloud photo, never actually uploaded), is never eligible:
         * deleting its device file could destroy the only copy of an un-backed-up original.
         *
         * [protectDownloaded] adds one more exclusion for the AUTOMATIC schedule only: a copy the user
         * put on the device on purpose. An upload computes a real content hash for the row; a photo
         * that instead came FROM the cloud onto the device carries an empty hash (a download, or a
         * delete the user just undid, which re-links it SYNCED). The background sweep leaves those be,
         * since silently removing a copy the user placed would fight the intent that placed it. The
         * manual button passes false, so a deliberate "free up space" tap still reclaims them as before.
         */
        fun isEligibleForReclamation(
            state: SyncState,
            olderThanMs: Long,
            protectDownloaded: Boolean = false,
        ): Boolean {
            val backedUpAtMs = state.backedUpAtMs
            return state.status == SyncStatus.SYNCED &&
                backedUpAtMs != null &&
                backedUpAtMs < olderThanMs &&
                (!protectDownloaded || state.localHash.isNotEmpty())
        }
    }
}
