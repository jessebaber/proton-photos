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

/** What the settings row and the info sheet show about local encryption. */
data class LocalEncryptionState(
    val available: Boolean = false,
    val pendingFiles: Int = 0,
    val pausedForSpace: Boolean = false,
    val lockedKeys: Int = 0,
    val lockedDatabases: Int = 0,
    val passwordCanUnlock: Boolean = false,
    val signedIn: Boolean = false,
    val passwordSet: Boolean = false,
    val guestHideWarning: Boolean = false,
) {
    val locked: Boolean get() = lockedKeys > 0 || lockedDatabases > 0
}

/** Outcome of unlocking local keys with the vault password. */
data class RecoveryOutcome(val keys: Int, val databases: Int, val wrongPassword: Boolean = false) {
    val any: Boolean get() = keys > 0 || databases > 0
}

/** Why settings are held back from the UI. */
enum class SettingsHold {
    NONE,
    SET_ASIDE,
    UNREADABLE,
}
