// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import kotlinx.serialization.Serializable

@Serializable
class FlagData (
    val isoCode: String,
    val displayName: String,
    val checkNames: List<String>,
    val unMembership: Boolean,
    val continent: Int
)