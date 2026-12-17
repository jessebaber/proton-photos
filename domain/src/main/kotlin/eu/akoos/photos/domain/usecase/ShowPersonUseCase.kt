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
 * Shows a hidden person again: its hidden row becomes a hidden=false row with the time of the change, so a
 * later choice made on another device can still win. A person that was never named is a group labelled with a
 * reserved name ([HiddenPersonToken]) while hidden; showing it takes that label off every face, so the group is
 * an ordinary unnamed one again and reaches the review list. Returns true when labels were taken off, which is
 * when the caller asks the grouping to run again; a named person needs none. One transaction, counted as one edit.
 */
interface ShowPersonUseCase {
    suspend operator fun invoke(account: String, personId: Long): Boolean
}
