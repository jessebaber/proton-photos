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

import androidx.annotation.StringRes
import eu.akoos.photos.R
import eu.akoos.photos.domain.usecase.THEME_TABLE_VERSION

/**
 * One content theme: a stable [id] (the persisted key, never reused), the string resource of its display
 * name, and the text [prompts] whose embeddings stand for it. A photo scores against a category as the
 * best cosine over that category's prompts.
 */
class ThemeCategory(val id: Int, @StringRes val nameRes: Int, val prompts: List<String>)

/** The theme table: twenty everyday categories, a few prompts each. [THEME_TABLE_VERSION] tracks it. */
object ThemeCategories {

    val ALL: List<ThemeCategory> = listOf(
        ThemeCategory(0, R.string.content_theme_food, listOf("a photo of food", "a photo of a meal on a plate", "a photo of a dish at a restaurant")),
        ThemeCategory(1, R.string.content_theme_pets, listOf("a photo of a dog", "a photo of a cat", "a photo of a pet")),
        ThemeCategory(2, R.string.content_theme_animals, listOf("a photo of a wild animal", "a photo of a bird", "a photo of farm animals")),
        ThemeCategory(3, R.string.content_theme_beach, listOf("a photo of a beach", "a photo of the sea", "a photo of people swimming")),
        ThemeCategory(4, R.string.content_theme_mountains, listOf("a photo of mountains", "a photo of hiking in the mountains")),
        ThemeCategory(5, R.string.content_theme_nature, listOf("a photo of a forest", "a photo of a landscape", "a photo of a lake")),
        ThemeCategory(6, R.string.content_theme_flowers, listOf("a photo of flowers", "a photo of a garden")),
        ThemeCategory(7, R.string.content_theme_city, listOf("a photo of a city street", "a photo of buildings", "a photo of a town square")),
        ThemeCategory(8, R.string.content_theme_night, listOf("a photo taken at night", "a photo of city lights at night")),
        ThemeCategory(9, R.string.content_theme_sunsets, listOf("a photo of a sunset", "a photo of a sunrise")),
        ThemeCategory(10, R.string.content_theme_sky, listOf("a photo of clouds in the sky", "a photo of a blue sky with clouds", "a photo of a cloudy sky")),
        ThemeCategory(11, R.string.content_theme_snow, listOf("a photo of snow", "a photo of winter")),
        ThemeCategory(12, R.string.content_theme_portraits, listOf("a portrait photo of a person", "a close-up photo of a face")),
        ThemeCategory(13, R.string.content_theme_group_photos, listOf("a group photo of people", "a photo of a crowd")),
        ThemeCategory(14, R.string.content_theme_celebrations, listOf("a photo of a birthday party", "a photo of a wedding", "a photo of a celebration")),
        ThemeCategory(15, R.string.content_theme_sports, listOf("a photo of people playing sports", "a photo of a football match")),
        ThemeCategory(16, R.string.content_theme_cars, listOf("a photo of a car", "a photo of vehicles")),
        ThemeCategory(17, R.string.content_theme_documents, listOf("a photo of a document", "a photo of a receipt", "a photo of text on paper")),
        ThemeCategory(18, R.string.content_theme_screenshots, listOf("a screenshot of a phone screen", "a screenshot of a website")),
        ThemeCategory(19, R.string.content_theme_drawings, listOf("a cartoon drawing", "an illustration", "a drawing")),
    )

    /** Every prompt of every category, flattened in table order: the order the cached prompt embeddings
     *  are stored in. */
    val FLAT_PROMPTS: List<String> = ALL.flatMap { it.prompts }

    fun byId(id: Int): ThemeCategory? = ALL.firstOrNull { it.id == id }
}
