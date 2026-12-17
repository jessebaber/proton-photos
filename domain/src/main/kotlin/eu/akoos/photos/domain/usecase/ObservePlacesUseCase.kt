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

import kotlinx.coroutines.flow.Flow

/**
 * Streams the account's photos grouped into countries and cities for the Places surfaces, reusing the
 * same location rows and merged library the map plots from. Every located photo resolves to its
 * [eu.akoos.photos.domain.entity.GalleryItem] (so a place card has a cover and a "newest" order) and is
 * reverse-geocoded off the main thread to a city + country; the grouping runs in [groupPlaces].
 *
 * A per-location label cache makes a re-emit cheap: the coordinate is stable for a `photo_location` id,
 * so once a row is geocoded a later emit (a library or thumbnail change) reuses the label instead of
 * rescanning the dataset. A signed-out session has no location rows, so Places is simply empty.
 */
interface ObservePlacesUseCase {
    operator fun invoke(): Flow<PlacesData>

    /**
     * Every located photo of the library, one row per photo, before any grouping: the map plots each of
     * them, including the ones the geocoder cannot place in a city. A fix at 0, 0 and a row with no library
     * item are left out, as for the places.
     */
    fun located(): Flow<List<LocatedItem>>
}
