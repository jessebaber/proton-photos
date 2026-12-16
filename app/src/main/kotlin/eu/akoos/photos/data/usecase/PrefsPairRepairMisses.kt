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

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Device files a run found not to hold their same-named Drive photo, so no later run reads them again. */
internal interface PairRepairMisses {
    /** What [uri] was last weighed as, see [PairRepairCandidate.fingerprint], or null. */
    fun fingerprintOf(uri: String): String?
    fun record(uri: String, fingerprint: String)
    /** Forgets every uri not in [uris]: files gone from the device. */
    fun keepOnly(uris: Set<String>)
}

/** [PairRepairMisses] in the app's private preferences. */
class PrefsPairRepairMisses @Inject constructor(@ApplicationContext context: Context) : PairRepairMisses {
    private val prefs = context.getSharedPreferences("display_pair_repair_misses", Context.MODE_PRIVATE)

    override fun fingerprintOf(uri: String): String? = prefs.getString(uri, null)

    override fun record(uri: String, fingerprint: String) {
        prefs.edit().putString(uri, fingerprint).apply()
    }

    override fun keepOnly(uris: Set<String>) {
        val gone = prefs.all.keys.filter { it !in uris }
        if (gone.isNotEmpty()) prefs.edit().apply { gone.forEach { remove(it) } }.apply()
    }
}
