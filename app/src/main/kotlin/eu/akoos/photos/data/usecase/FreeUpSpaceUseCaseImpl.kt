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

package eu.akoos.photos.data.usecase

import eu.akoos.photos.domain.usecase.FreeUpResult
import eu.akoos.photos.domain.usecase.FreeUpSpaceUseCase
import eu.akoos.photos.domain.usecase.PendingDeleteCheck
import eu.akoos.photos.domain.usecase.requeueChangedDeviceCopy
import eu.akoos.photos.domain.usecase.EditorCopyVerdict
import eu.akoos.photos.domain.usecase.driveCopyShortOf
import eu.akoos.photos.domain.usecase.editorCopyVerdict
import eu.akoos.photos.domain.usecase.isEditorCopyName
import eu.akoos.photos.domain.usecase.maybeShortEditorCopy

import android.app.PendingIntent
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.proton.core.domain.entity.UserId
import eu.akoos.photos.data.api.dto.BatchLinkDto
import eu.akoos.photos.data.repository.drive.LinkDetailHelpers
import eu.akoos.photos.domain.entity.LinkBasis
import eu.akoos.photos.domain.entity.SyncState
import eu.akoos.photos.domain.entity.SyncStatus
import eu.akoos.photos.domain.repository.DrivePhotoRepository
import eu.akoos.photos.domain.repository.FreeUpUncheckedStore
import eu.akoos.photos.domain.repository.LocalMediaRepository
import eu.akoos.photos.domain.repository.SyncStateRepository
import eu.akoos.photos.data.preferences.ShortCloudCopyStoreImpl
import eu.akoos.photos.domain.repository.DriveCopyClaimedSize
import eu.akoos.photos.domain.repository.DriveCopyXAttr
import eu.akoos.photos.domain.repository.ShortCloudCopyStore
import javax.inject.Inject

class FreeUpSpaceUseCaseImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncStateRepo: SyncStateRepository,
    private val cloudRepo: DrivePhotoRepository,
    private val linkDetailHelpers: LinkDetailHelpers,
    private val localRepo: LocalMediaRepository,
    private val uncheckedStore: FreeUpUncheckedStore,
    private val shortCopies: ShortCloudCopyStore = ShortCloudCopyStoreImpl(context),
    private val claimedSizes: DriveCopyClaimedSize? = null,
    private val changedCopies: eu.akoos.photos.domain.repository.ChangedCopyReplaceStore? = null,
) : FreeUpSpaceUseCase<PendingIntent> {
    companion object {
        private const val PROGRESS_STEP = 20
        private const val ACTIVE_LINK_STATE = 1
    }



    /** The rows a device check let through for deletion, and how many it kept unchecked. */
    private class Checked(
        val deletable: List<SyncState>,
        val unchecked: Int,
        /** Rows kept because their Drive copy is short, each queued to be backed up again whole. */
        val short: List<SyncState> = emptyList(),
        /** Rows kept because a copy the photo editor may have cut short could not be told apart now. */
        val unsettled: List<SyncState> = emptyList(),
    )


    /**
     * Exactly the rows [invoke] would act on, for a caller that has to show the user what is about to
     * leave their device before it does. Sharing one query is the point: a list drawn from a second,
     * similar-looking filter could name a photo the sweep spares, or spare one the sweep takes, and
     * the screen would be a promise about a different set than the one that runs.
     *
     * Every row is `SYNCED`, so every photo in it has a Drive copy. That is what makes the backed-up
     * badge on each cell a check the user can make rather than a decoration.
     *
     * A copy an earlier run kept unchecked ([FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED]) stays out while its file is
     * as it was then; one written since comes back to be checked again.
     *
     * Nothing the deletion check keeps whatever it measures is listed either: a copy linked by a name rule
     * alone ([keptForNameLink]), one whose Drive copy is recorded as short or as unable to vouch for it
     * ([ShortCloudCopyStore]), and a copy the photo editor saved whose bytes nothing proves on Drive
     * ([withoutUnprovenEditorCopies]). What only the deletion can tell (a file changed since its backup, a
     * Drive copy gone since) is still measured there.
     */
    override suspend fun candidates(
        userId: UserId,  
        olderThanMs: Long,  
        protectDownloaded: Boolean, ): List<SyncState> = withContext(Dispatchers.IO) {
        val rows = syncStateRepo.getSyncedBefore(userId, olderThanMs)
            .filter { FreeUpSpaceUseCase.isEligibleForReclamation(it, olderThanMs, protectDownloaded) }
        val keptIds = if (rows.isEmpty()) emptySet() else shortCopies.all() + shortCopies.unverifiable()
        withoutUnprovenEditorCopies(
            withoutUnchecked(rows.filter { it.linkBasis == LinkBasis.PROVEN && it.cloudFileId !in keptIds }),
        )
    }

    /**
     * [rows] without the copies the photo editor saved that record no backed-up device bytes and whose file
     * does not hold the bytes their row says were uploaded: the deletion check keeps those
     * ([deviceCopyVerdict]'s editorCopy), so they are not offered. A file whose name or bytes cannot be read
     * now is left out too. Names come from one device scan when one is needed.
     */
    private suspend fun withoutUnprovenEditorCopies(rows: List<SyncState>): List<SyncState> {
        val unrecorded = rows.filter { it.originalHash.isNullOrEmpty() }
        if (unrecorded.isEmpty()) return rows
        val scanned = try {
            localRepo.freshMedia().associate { it.uri to it.displayName }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyMap()
        }
        val left = HashSet<String>()
        for (row in unrecorded) {
            val name = scanned[row.localUri] ?: localRepo.queryByUri(row.localUri)?.displayName
            val keep = name != null && (!isEditorCopyName(name) || holdsUploadedBytes(row))
            if (!keep) left += row.localUri
        }
        return if (left.isEmpty()) rows else rows.filter { it.localUri !in left }
    }

    /** Whether [row]'s device file holds the bytes its row records as uploaded. */
    private suspend fun holdsUploadedBytes(row: SyncState): Boolean =
        row.localHash.isNotEmpty() && localRepo.sha1(row.localUri)?.equals(row.localHash, ignoreCase = true) == true

    /** What of [row] its UNCHECKED verdict was read from, so a row backed up or recorded again is checked again. */
    private fun uncheckedRowKey(row: SyncState): String =
        listOf(row.sizeBytes, row.localHash, row.originalHash, row.cloudFileId, row.backedUpAtMs)
            .joinToString("/").hashCode().toUInt().toString(16)

    private suspend fun withoutUnchecked(rows: List<SyncState>): List<SyncState> {
        val kept = uncheckedStore.all()
        if (kept.isEmpty()) return rows
        val changed = mutableListOf<String>()
        val result = rows.filter { row ->
            val mark = kept[row.localUri] ?: return@filter true
            if (mark.rowKey == uncheckedRowKey(row) && localRepo.fileStamp(row.localUri) == mark.stamp) {
                false
            } else {
                changed += row.localUri
                true
            }
        }
        uncheckedStore.unmark(changed)
        return result
    }

    /**
     * The subset of [candidates] whose Drive copy is confirmed active right now, so only those get
     * deleted. Each candidate's cloudFileId is looked up in one batched link-details call (chunked at
     * 50), and a candidate is kept only when its link comes back State == 1: present on Drive and not
     * trashed. Checking the candidates alone is bounded by the on-device count, where the listing walk
     * this replaced grew with the whole Drive volume and on a large library ran long enough that the
     * sweep never started.
     *
     * A candidate is DROPPED (kept on the device, never deleted) when its link is absent from the
     * returned map, comes back at any State other than 1, or carries no cloudFileId to check with. A
     * transient failure (429 / 5xx / network) from the lookup PROPAGATES so the caller aborts and
     * deletes nothing against an unconfirmed batch, rather than reading a rate-limited short map as an
     * all-trashed answer. So does any other failed batch apart from a server answer that the link
     * does not exist, which only drops that link.
     */
    override suspend fun verifyActiveBackups(
        userId: UserId,  
        candidates: List<SyncState>, ): List<SyncState> = withContext(Dispatchers.IO) {
        if (candidates.none { !it.cloudFileId.isNullOrBlank() }) return@withContext emptyList<SyncState>()
        confirmActive(userId, cloudRepo.getVolumeId(userId), candidates).map { it.first }
    }

    /**
     * The rows of [rows] whose device copy may be deleted right now: the Drive link is active
     * ([verifyActiveBackups]) and the device file still holds what was backed up ([checkDeviceCopy]).
     * A file changed since its backup is kept and queued to be backed up again; one that cannot be
     * measured is kept. A failed Drive lookup throws, as in [verifyActiveBackups].
     */
    override suspend fun confirmForDeletion(userId: UserId,   rows: List<SyncState>): List<SyncState> =
        withContext(Dispatchers.IO) {
            checkedForDeletion(userId, rows).deletable
        }

    /**
     * [confirmForDeletion] for the pending delete queue: also names the rows kept because their Drive copy
     * is short, so the queue can delete them once their whole backup is up.
     */
    override suspend fun confirmPendingDeletes(userId: UserId,   rows: List<SyncState>): PendingDeleteCheck =
        withContext(Dispatchers.IO) {
            val checked = checkedForDeletion(userId, rows)
            PendingDeleteCheck(checked.deletable, checked.short, checked.unsettled)
        }

    private suspend fun checkedForDeletion(userId: UserId, rows: List<SyncState>): Checked {
        if (rows.none { !it.cloudFileId.isNullOrBlank() }) return Checked(emptyList(), 0)
        val volumeId = cloudRepo.getVolumeId(userId)
        return confirmUnchanged(userId, volumeId, confirmActive(userId, volumeId, rows))
    }

    private suspend fun confirmActive(
        userId: UserId,
        volumeId: String,
        rows: List<SyncState>,
    ): List<Pair<SyncState, BatchLinkDto>> {
        val checkable = rows.filter { !it.cloudFileId.isNullOrBlank() }
        if (checkable.isEmpty()) return emptyList()
        val linkIds = checkable.mapNotNull { it.cloudFileId }.distinct()
        val details = linkDetailHelpers.batchFetchLinkDetails(userId, volumeId, linkIds, strict = true)
        return checkable.mapNotNull { row ->
            val link = row.cloudFileId?.let { details[it] } ?: return@mapNotNull null
            if (link.link.state == ACTIVE_LINK_STATE) row to link else null
        }
    }

    /** The rows of [confirmed] whose device file still holds what was backed up; see [checkDeviceCopy]. */
    private suspend fun confirmUnchanged(
        userId: UserId,
        volumeId: String,
        confirmed: List<Pair<SyncState, BatchLinkDto>>,
    ): Checked {
        var unchecked = 0
        val short = ArrayList<SyncState>()
        val unsettled = ArrayList<SyncState>()
        val shortIds = if (confirmed.isEmpty()) emptySet() else shortCopies.all()
        val unverifiableIds = if (confirmed.isEmpty()) emptySet() else shortCopies.unverifiable()
        // Until reconcile has looked for the photo editor's short copies, each row is looked at here.
        val editorLookSince = if (confirmed.isEmpty() || shortCopies.editorCopiesChecked(userId.id)) {
            null
        } else {
            shortCopies.editorCopiesCheckStartedMs(userId.id, System.currentTimeMillis())
        }
        val deletable = confirmed.mapNotNull { (row, link) ->
            when (checkDeviceCopy(userId, volumeId, row, link, shortIds, unverifiableIds, editorLookSince, unsettled)) {
                FreeUpSpaceUseCase.DeviceCopyCheck.UNCHANGED -> row
                FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE, FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED -> {
                    unchecked++
                    null
                }
                FreeUpSpaceUseCase.DeviceCopyCheck.SHORT_ON_DRIVE -> {
                    short += row
                    null
                }
                FreeUpSpaceUseCase.DeviceCopyCheck.CHANGED -> null
            }
        }
        return Checked(deletable, unchecked, short, unsettled)
    }

    /**
     * Measures [row]'s device file against its backup just before it is deleted. Reconcile notices a
     * file another app edited in place only by its size, and only for so many files a pass, so a row
     * can read backed up while the device holds an edit Drive never saw. Here the file is read in full;
     * [deviceCopyVerdict] decides. A CHANGED file is queued to be backed up again as a photo of its own
     * (the Drive copy stays as it is); an UNCHECKED one is recorded with its file's stamp so the list
     * leaves it out until the file changes.
     *
     * Drive's content hash is what the uploading app said the bytes hash to, so a match alone does not
     * prove Drive holds them. An upload reads exactly the size it declares in its XAttr ([claimedSizes]),
     * so a copy whose declared size is below the device file's while its hash claims those very bytes is
     * SHORT_ON_DRIVE; with no declared size readable from the listing's cached XAttr, Drive's stored size
     * (encrypted, so never below a whole copy) stands in. So is a copy recorded as short ([shortIds]). It is
     * recorded as short and its file queued to be backed up again whole.
     *
     * While reconcile's look for the photo editor's short copies has not run ([editorLookSince] set), a
     * suspect ([maybeShortEditorCopy]) is told apart here ([editorCopyVerdict]): a copy whose size cannot be
     * read now is kept for a later run (and added to [unsettled]), and one whose length cannot be known is
     * kept for good, as is any copy recorded so ([unverifiableIds]). The declared size is read from [link]'s
     * own XAttr first, which the batch lookup just returned.
     */
    private suspend fun checkDeviceCopy(
        userId: UserId,
        volumeId: String,
        row: SyncState,
        link: BatchLinkDto,
        shortIds: Set<String>,
        unverifiableIds: Set<String>,
        editorLookSince: Long?,
        unsettled: MutableList<SyncState>,
    ): FreeUpSpaceUseCase.DeviceCopyCheck {
        keptForNameLink(row)?.let { return it }
        val stamp = localRepo.fileStamp(row.localUri) ?: return FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE
        val sha1 = localRepo.sha1(row.localUri) ?: return FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE
        val linkId = row.cloudFileId
        val driveHash = link.photo?.contentHash
        val onDrive = !driveHash.isNullOrEmpty() && cloudRepo.cloudContentHash(sha1) == driveHash
        var keptForGood = linkId != null && linkId in unverifiableIds
        var driveShort = linkId != null && linkId in shortIds
        if (!keptForGood && !driveShort && editorLookSince != null && linkId != null) {
            val file = localRepo.queryByUri(row.localUri) ?: return FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE
            if (maybeShortEditorCopy(row, file.displayName, file.mimeType, editorLookSince)) {
                val claimed = claimedSizes?.claimedSize(userId, linkId, fetchIfUncached = true, fresh = link.freshXAttr(volumeId))
                when (editorCopyVerdict(row, claimed, sha1, stamp.sizeBytes)) {
                    EditorCopyVerdict.SHORT -> driveShort = true
                    EditorCopyVerdict.WHOLE -> Unit
                    EditorCopyVerdict.UNVERIFIABLE -> {
                        runCatching { shortCopies.addUnverifiable(listOf(linkId)) }
                        keptForGood = true
                    }
                    EditorCopyVerdict.UNRESOLVED -> {
                        unsettled += row
                        return FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE
                    }
                }
            }
        }
        if (!keptForGood && !driveShort && onDrive && linkId != null) {
            val claimed = claimedSizes?.claimedSize(userId, linkId, fetchIfUncached = false, fresh = link.freshXAttr(volumeId))
            driveShort = if (claimed != null) claimed < stamp.sizeBytes else driveCopyShortOf(link.link.size, stamp.sizeBytes)
        }
        // The name is read only for a file whose bytes nothing recorded proves on Drive.
        val editorCopy = !keptForGood && !driveShort && !onDrive && row.originalHash.isNullOrEmpty() &&
            !sha1.equals(row.localHash, ignoreCase = true) &&
            isEditorCopyName(localRepo.queryByUri(row.localUri)?.displayName ?: return FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE)
        val verdict = if (keptForGood) {
            FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED
        } else {
            FreeUpSpaceUseCase.deviceCopyVerdict(row, stamp.sizeBytes, stamp.modifiedSec, sha1, onDrive, driveHash, driveShort, editorCopy)
        }
        try {
            when (verdict) {
                FreeUpSpaceUseCase.DeviceCopyCheck.CHANGED ->
                    syncStateRepo.requeueChangedDeviceCopy(userId, row, sha1, stamp.sizeBytes, changedCopies, shortIds)
                FreeUpSpaceUseCase.DeviceCopyCheck.SHORT_ON_DRIVE -> {
                    if (linkId != null) {
                        shortCopies.add(listOf(linkId))
                        shortCopies.addReplacement(row.localUri, linkId)
                    }
                    syncStateRepo.requeueChangedDeviceCopy(userId, row, sha1, stamp.sizeBytes)
                }
                FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED ->
                    uncheckedStore.mark(row.localUri, FreeUpUncheckedStore.Kept(stamp, uncheckedRowKey(row)))
                FreeUpSpaceUseCase.DeviceCopyCheck.UNCHANGED, FreeUpSpaceUseCase.DeviceCopyCheck.UNREADABLE -> Unit
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // The file stays on the device either way; the next run looks at it again.
        }
        return verdict
    }

    /**
     * Keeps [row]'s device file when its link to the Drive photo rests on a name rule alone
     * ([LinkBasis]), however it was stamped: nothing showed the Drive photo holds these bytes. It is
     * kept UNCHECKED, recorded with its file's stamp like any unchecked copy, so it is reported once and
     * stays out of the list until the file or its row changes. Null for a proven link, which is checked
     * as usual.
     */
    private suspend fun keptForNameLink(row: SyncState): FreeUpSpaceUseCase.DeviceCopyCheck? {
        if (row.linkBasis == LinkBasis.PROVEN) return null
        try {
            localRepo.fileStamp(row.localUri)?.let { stamp ->
                uncheckedStore.mark(row.localUri, FreeUpUncheckedStore.Kept(stamp, uncheckedRowKey(row)))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // The file stays on the device either way; the next run keeps it again.
        }
        return FreeUpSpaceUseCase.DeviceCopyCheck.UNCHECKED
    }

    /**
     * [protectDownloaded] keeps copies the user put on the device on purpose (a download, or a delete
     * they undid) out of the sweep. The automatic schedule passes true; the manual "free up space"
     * button leaves it false, so a deliberate tap still reclaims every backed-up copy as before.
     *
     * [onProgress] is called with (done, total) as the sweep advances, so a caller can show movement
     * over a run that takes minutes on a large library. It is called from the IO context this runs on.
     *
     * Selects the candidates and reclaims them in one call, with no cloud check. A caller that deletes
     * on a schedule uses [sweepConfirmed]; the manual button runs [verifyAndReclaim] itself.
     */
    override suspend operator fun invoke(
        userId: UserId,  
        olderThanMs: Long,  
        protectDownloaded: Boolean,  
        onProgress: (done: Int, total: Int) -> Unit, ): FreeUpResult<PendingIntent> =
        reclaimCandidates(candidates(userId, olderThanMs, protectDownloaded), onProgress)

    /**
     * The scheduled sweep: [candidates], narrowed to the rows [verifyActiveBackups] confirms against
     * Drive right now, then reclaimed.
     *
     * The sync state alone is not enough to delete on. Reconcile stamps the cloud state as checked
     * whether or not a listing walk ran before it, which a Wi-Fi-only backup on mobile data skips, so
     * a photo already gone from Drive can still read SYNCED, and its device copy would be the last
     * one. A lookup that fails throws, so a batch that could not be confirmed deletes nothing.
     */
    override suspend fun sweepConfirmed(
        userId: UserId,  
        olderThanMs: Long,  
        protectDownloaded: Boolean,  
        onProgress: (done: Int, total: Int) -> Unit, ): FreeUpResult<PendingIntent> = verifyAndReclaim(userId, candidates(userId, olderThanMs, protectDownloaded), onProgress)

    /**
     * Confirms [candidates] against Drive and deletes them a slice of [FreeUpSpaceUseCase.VERIFY_CHUNK] at a time, each
     * slice right after its own check, so no copy is deleted on an answer minutes old. A slice whose
     * check throws stops the run there: what earlier slices freed stays freed, nothing past it is
     * touched. Copies this app may not delete itself are gathered for the system dialog
     * ([consentFor]), checked again just before it.
     */
    override suspend fun verifyAndReclaim(
        userId: UserId,  
        candidates: List<SyncState>,  
        onProgress: (done: Int, total: Int) -> Unit, ): FreeUpResult<PendingIntent> = withContext(Dispatchers.IO) {
        val total = candidates.size
        onProgress(0, total)
        if (candidates.isEmpty()) return@withContext FreeUpResult.Done(0)
        val volumeId = cloudRepo.getVolumeId(userId)
        var freed = 0
        var unchecked = 0
        val needsDialog = mutableListOf<SyncState>()
        var done = 0
        for (slice in candidates.chunked(FreeUpSpaceUseCase.VERIFY_CHUNK)) {
            val checked = confirmUnchanged(userId, volumeId, confirmActive(userId, volumeId, slice))
            unchecked += checked.unchecked
            for (row in checked.deletable) {
                if (deleteDeviceCopy(row)) freed++ else needsDialog += row
            }
            done += slice.size
            onProgress(done, total)
        }
        consentFor(userId, needsDialog, freed, deviceChecked = true, unchecked = unchecked)
    }

    /**
     * The system delete dialog for [rows], which this app could not delete itself: checked against
     * Drive once more, since the dialog can come long after the sweep, and capped at
     * [FreeUpSpaceUseCase.DELETE_REQUEST_MAX_URIS] per dialog, the most one request may carry. [freed] is what the
     * caller already reclaimed, reported back when no dialog is needed. Below Android 11 there is no
     * dialog, so the rows are reported as skipped and stay on the device.
     *
     * Each device file in the dialog is measured again too ([confirmForDeletion]), unless
     * [deviceChecked] says the caller measured these rows a moment ago. The rows handed back for a
     * later dialog are measured when that dialog comes. [unchecked] is what the caller already kept
     * unchecked, reported back together with what this check keeps.
     */
    override suspend fun consentFor(
        userId: UserId,  
        rows: List<SyncState>,  
        freed: Int,  
        deviceChecked: Boolean,  
        unchecked: Int, ): FreeUpResult<PendingIntent> =
        withContext(Dispatchers.IO) {
            if (rows.isEmpty()) return@withContext FreeUpResult.Done(freed, unchecked = unchecked)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                return@withContext FreeUpResult.Done(freed, skipped = rows.size, unchecked = unchecked)
            }
            var kept = unchecked
            var batch: List<SyncState> = emptyList()
            var rest = rows
            // A dialog's worth that comes back empty after the checks moves on to the next one.
            while (batch.isEmpty() && rest.isNotEmpty()) {
                val (first, later) = FreeUpSpaceUseCase.splitForConsent(rest)
                batch = if (deviceChecked) {
                    verifyActiveBackups(userId, first)
                } else {
                    checkedForDeletion(userId, first).also { kept += it.unchecked }.deletable
                }
                rest = later
            }
            if (batch.isEmpty()) return@withContext FreeUpResult.Done(freed, unchecked = kept)
            // Building the consent request can throw on some OEMs for a foreign batch; fall through to
            // Done rather than letting it escape uncaught.
            val pi = runCatching {
                MediaStore.createDeleteRequest(context.contentResolver, batch.map { Uri.parse(it.localUri) })
            }.getOrNull() ?: return@withContext FreeUpResult.Done(freed, unchecked = kept)
            FreeUpResult.NeedsPermission(pi, batch.map { it.localUri }, rest, kept)
        }

    /** Deletes [state]'s device copy and marks its row CLOUD_ONLY; false when the system has to ask. */
    private suspend fun deleteDeviceCopy(state: SyncState): Boolean = try {
        if (context.contentResolver.delete(Uri.parse(state.localUri), null, null) > 0) {
            syncStateRepo.updateStatusAndDeleteLocal(state.localUri, SyncStatus.CLOUD_ONLY)
            true
        } else {
            // delete() returned 0, likely needs permission on API 30+
            false
        }
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        // SecurityException / RecoverableSecurityException on Android 11+
        false
    }

    /**
     * Deletes the device copy of each row in [candidates], in order, committing each on its own, and
     * reports how many were freed (or the batched consent request for files this app does not own).
     * The caller states the exact set and has checked it already, if at all: [invoke] passes what
     * [candidates] selected, with no cloud check. [verifyAndReclaim] is the checked path.
     *
     * The body runs on [Dispatchers.IO] rather than the caller's context. `ContentResolver.delete` is
     * a blocking binder call and there is one per photo, so on a library of thousands the loop owns
     * whatever thread it is given for minutes. Called from a ViewModel that is exactly the main
     * thread: the deletes still land, while the UI cannot repaint, which reads as a spinner that
     * never stops. The scheduled run never showed it because a CoroutineWorker is already off-main.
     */
    override suspend fun reclaimCandidates(
        candidates: List<SyncState>,  
        onProgress: (done: Int, total: Int) -> Unit, ): FreeUpResult<PendingIntent> = withContext(Dispatchers.IO) {
        var freed = 0
        val needsDialog = mutableListOf<SyncState>()
        val total = candidates.size
        onProgress(0, total)

        for ((index, state) in candidates.withIndex()) {
            if (deleteDeviceCopy(state)) freed++ else needsDialog += state
            // Each photo is committed on its own, so a run the user walks away from keeps everything
            // it already reclaimed; the next open lists what is left and picks up from there.
            val done = index + 1
            if (done % PROGRESS_STEP == 0 || done == total) onProgress(done, total)
        }

        if (needsDialog.isEmpty()) return@withContext FreeUpResult.Done(freed)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return@withContext FreeUpResult.Done(freed, skipped = needsDialog.size)
        }
        val (batch, rest) = FreeUpSpaceUseCase.splitForConsent(needsDialog)
        val pi = runCatching {
            MediaStore.createDeleteRequest(context.contentResolver, batch.map { Uri.parse(it.localUri) })
        }.getOrNull() ?: return@withContext FreeUpResult.Done(freed)
        FreeUpResult.NeedsPermission(pi, batch.map { it.localUri }, rest)
    }

}

/** [this] link's XAttr with the keys that open it, or null when the lookup left any of them out. */
private fun BatchLinkDto.freshXAttr(volumeId: String): DriveCopyXAttr? {
    val armored = link.fileProperties?.activeRevision?.xAttr ?: link.activeRevision?.xAttr ?: return null
    return DriveCopyXAttr(
        armoredXAttr = armored,
        nodeKey = link.nodeKey ?: return null,
        nodePassphrase = link.nodePassphrase ?: return null,
        parentLinkId = link.parentLinkId ?: return null,
        volumeId = volumeId,
    )
}
