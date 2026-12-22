// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import kotlinx.serialization.Serializable

/**
 * Represents the full data loaded from the JSON.
 * Screens which do not need all this data use FlagData as a constructor
 *
 * @property isoCode The code used to uniquely represent each country
 * @property displayName The full formal name of a country
 * @property checkNames The list of normalized names which inputs are checked against
 * @property unMembership Whether the country is a member of the UN
 * @property continent The alphabetical index of the continent the country most belongs to
 */
@Serializable
class FlagData (
    val isoCode: String,
    val displayName: String,
    val checkNames: List<String>,
    val unMembership: Boolean,
    val continent: Int
)