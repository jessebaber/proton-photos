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

/** Most same-size checks kept between passes; past it they are all dropped and later passes hash again. */
const val UNCHANGED_CHECKS_MAX = 20_000

/** Drops the same-size checks of files not in [presentUris] (null when the scan did not see the whole device), and all of them past [max]. */
fun pruneUnchangedChecks(checks: MutableMap<String, String>, presentUris: Set<String>?, max: Int = UNCHANGED_CHECKS_MAX) {
    if (presentUris != null) checks.keys.retainAll(presentUris)
    if (checks.size > max) checks.clear()
}
