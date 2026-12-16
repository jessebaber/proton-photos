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

package eu.akoos.photos.domain.catalog

import eu.akoos.photos.domain.entity.GalleryItem

data class TimelineScreenRecord(
    val items: List<GalleryItem>,
    val onThisDay: List<GalleryItem>,
    val hiddenCloudLinkIds: Set<String>,
    val albumHideCloudIds: Set<String>,
)

interface TimelineScreenStore {
    fun read(key: String): TimelineScreenRecord?
    fun write(key: String, screen: TimelineScreenRecord)
    fun drop()
}
