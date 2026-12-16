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
 * Generation of the theme prompt table. Raise it whenever a prompt, a category or its id changes:
 * the cached prompt embeddings and every cached classification are then dropped and rebuilt, so a stale
 * assignment never outlives the table that produced it.
 */
const val THEME_TABLE_VERSION = 1

/** A photo's best category needs at least this cosine against one of the category's prompts. The value is
 *  a starting point for this CLIP model and wants tuning against a real library. */
const val THEME_TOP_MIN_SCORE = 0.20f

/** A second category needs at least this cosine (higher than the top rule, since two themes on one photo
 *  is a stronger claim). */
const val THEME_SECOND_MIN_SCORE = 0.235f

/** A second category must also sit within this margin of the best one. */
const val THEME_SECOND_MARGIN = 0.015f

/**
 * The 0 to 2 categories one photo carries: [first] with [firstScore], then an optional [second] (-1 for
 * none). A photo that clears no threshold is [NONE]; it is still recorded so it is not re-scored.
 */
data class ThemeAssignment(
    val first: Int,
    val firstScore: Float,
    val second: Int = -1,
    val secondScore: Float = 0f,
) {
    companion object {
        val NONE = ThemeAssignment(-1, 0f)
    }
}

/** The embedded prompts, one list of vectors per category, in table order. */
class ThemePromptVectors(val perCategory: List<List<FloatArray>>)

/**
 * Assigns a photo its categories from its per-category [scores] (index = position in [ids], the category
 * ids; a category with no usable prompt scores -1). The best category
 * counts when its score reaches [THEME_TOP_MIN_SCORE]; one second category counts when it reaches
 * [THEME_SECOND_MIN_SCORE] and sits within [THEME_SECOND_MARGIN] of the best. Ties go to the lowest
 * index, so the result is deterministic. Pure.
 */
fun classifyThemeScores(scores: FloatArray, ids: IntArray = IntArray(scores.size) { it }): ThemeAssignment {
    var bestIdx = -1
    for (i in scores.indices) if (bestIdx < 0 || scores[i] > scores[bestIdx]) bestIdx = i
    if (bestIdx < 0 || scores[bestIdx] < THEME_TOP_MIN_SCORE) return ThemeAssignment.NONE
    val best = scores[bestIdx]
    var secondIdx = -1
    for (i in scores.indices) {
        if (i == bestIdx) continue
        val s = scores[i]
        if (s < THEME_SECOND_MIN_SCORE || s < best - THEME_SECOND_MARGIN) continue
        if (secondIdx < 0 || s > scores[secondIdx]) secondIdx = i
    }
    return if (secondIdx < 0) ThemeAssignment(ids[bestIdx], best)
    else ThemeAssignment(ids[bestIdx], best, ids[secondIdx], scores[secondIdx])
}

/** [classifyThemeScores] for one photo [vector] against the embedded [prompts]: each category scores as
 *  its best prompt cosine. A vector of the wrong width, or a zero tombstone, lands in [ThemeAssignment.NONE]. */
fun classifyTheme(vector: FloatArray, prompts: ThemePromptVectors, ids: IntArray): ThemeAssignment {
    val scores = FloatArray(prompts.perCategory.size) { c ->
        var best = -1f
        for (p in prompts.perCategory[c]) {
            if (p.size != vector.size) continue
            val s = cosineSimilarity(p, vector)
            if (s > best) best = s
        }
        best
    }
    return classifyThemeScores(scores, ids)
}

/** Lowercased, diacritic-folded form a typed query and a category name are compared in. */
fun foldThemeText(s: String): String =
    java.text.Normalizer.normalize(s.trim().lowercase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

/**
 * The category a typed [query] names, or null. [namesById] holds each category's display names in every
 * locale, already folded by [foldThemeText]. A query matches a name exactly or as a simple plural of it
 * ("beach", "beaches"; "flower", "flowers"); anything under three characters never matches, so a stray
 * letter does not jump to a theme. Pure.
 */
fun matchThemeCategory(query: String, namesById: Map<Int, Set<String>>): Int? {
    val q = foldThemeText(query)
    if (q.length < 3) return null
    for ((id, names) in namesById) {
        for (n in names) {
            if (q == n || q + "s" == n || q == n + "s" || q == n + "es") return id
            if (n.length > 1 && n.endsWith("s") && q == n.dropLast(1)) return id
        }
    }
    return null
}
