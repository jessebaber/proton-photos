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

package eu.akoos.photos.data.sdk

import eu.akoos.photos.domain.sdk.SdkCapability
import eu.akoos.photos.domain.sdk.SdkRoute
import eu.akoos.photos.domain.sdk.SdkRoutes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SdkCapabilityImpl @Inject constructor(
    private val gate: SdkGate,
) : SdkCapability {
    override val isCapable: Boolean get() = gate.isCapable
}

@Singleton
class SdkRoutesImpl @Inject constructor(
    private val routing: SdkRouting,
) : SdkRoutes {
    override val isCapable: Boolean get() = routing.isCapable
    override val switchedOn: Flow<Set<SdkRoute>> =
        routing.switchedOn.map { set -> set.mapNotNull { it.toDomain() }.toSet() }

    override suspend fun setSwitchedOn(route: SdkRoute, on: Boolean) =
        routing.setSwitchedOn(route.toData(), on)

    override suspend fun isOn(route: SdkRoute): Boolean = routing.isOn(route.toData())
}

private fun eu.akoos.photos.data.sdk.SdkRoute.toDomain(): SdkRoute? =
    runCatching { SdkRoute.valueOf(name) }.getOrNull()

private fun SdkRoute.toData(): eu.akoos.photos.data.sdk.SdkRoute =
    eu.akoos.photos.data.sdk.SdkRoute.valueOf(name)

