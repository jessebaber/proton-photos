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

import java.text.Normalizer

/** Combining (nonspacing) marks left behind by NFD decomposition. */
private val MARK_REGEX = Regex("\\p{Mn}+")
private val SPACES = Regex("\\s+")

/**
 * Lower-cases and strips diacritics so an ASCII query ("jose") matches accented names ("josé").
 * NFD decomposes each accented letter into base + combining mark, then the `\p{Mn}` class removes
 * the marks. The Turkish dotless "ı" has no decomposition, so it is mapped to "i" by hand.
 */
fun foldSearchText(text: String): String {
    if (text.all { it < '\u0080' }) return text.lowercase()
    return Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(MARK_REGEX, "")
        .replace('\u0131', 'i')
}

/** [text] with every run of whitespace made one space and none at either end. */
fun searchTextPhrase(text: String): String = text.trim().replace(SPACES, " ")

/** [lines] of text read off a photo, in reading order, as stored for quoted terms: folded and joined
 *  by single spaces, so a phrase that wraps onto the next line still matches. */
fun foldedPhotoText(lines: List<String>): String = searchTextPhrase(foldSearchText(lines.joinToString(" ")))
