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
 * A person's photo tally: the photos their faces appear in unioned with any manually attached photos,
 * counted once each. The two key lists overlap when a manual add lands on a photo a face already
 * covers, so the union is de-duplicated. Shared by the detail screen's curation paths and the
 * find-more sweep, so every path that refreshes the cached count reports the same figure.
 */
fun personPhotoCount(faceKeys: List<String>, manualKeys: List<String>): Int =
    (faceKeys + manualKeys).toHashSet().size

/** The photos of [keys] (a person's face and hand-added photo keys) that are items of the library now,
 *  each once: the count a person's page shows. */
fun livePhotoCount(keys: Collection<String>, feedIds: Set<String>): Int =
    keys.filterTo(HashSet()) { it in feedIds }.size

/** [livePhotoCount] for every person of [people] (id to name, null when unnamed) from two account-wide reads: the photos their
 *  faces sit on ([faceKeys], person id to photo key) and the photos added to a name by hand ([manualKeys],
 *  name to photo key, matched on the exact name as the per-person read does). */
fun livePhotoCounts(
    people: List<Pair<Long, String?>>,
    faceKeys: List<Pair<Long, String>>,
    manualKeys: List<Pair<String, String>>,
    feedIds: Set<String>,
): Map<Long, Int> {
    val byPerson = HashMap<Long, MutableList<String>>()
    for ((id, key) in faceKeys) byPerson.getOrPut(id) { ArrayList() }.add(key)
    val byName = HashMap<String, MutableList<String>>()
    for ((name, key) in manualKeys) byName.getOrPut(name) { ArrayList() }.add(key)
    return people.associate { (id, name) ->
        id to livePhotoCount(byPerson[id].orEmpty() + name?.let { byName[it] }.orEmpty(), feedIds)
    }
}
