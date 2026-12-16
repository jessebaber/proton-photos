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
 * Hides a person from People and from every suggestion without touching its faces: they stay kept, grouped,
 * and out of "not a person". The hidden choice is recorded against the person's NAME, which survives every
 * regrouping. A person with no name is first given a reserved one ([HiddenPersonToken]): its faces are
 * confirmed under it the way naming confirms them, so the regrouping keeps the group together and hidden, and
 * nothing shows the reserved name. One transaction, counted as one edit. Returns the name the choice is
 * recorded under, or null when there is nothing to hide (no such person, another account's, or the Unsorted
 * pile). Works signed out, [account] being the local partition then.
 */
interface HidePersonUseCase {
    suspend operator fun invoke(account: String, personId: Long): String?
}
