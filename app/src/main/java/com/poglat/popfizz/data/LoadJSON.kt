// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import android.content.Context
import kotlinx.serialization.json.Json

/**
 * Loads the JSON that holds all flag data
 *
 * @param context The Context required to access the JSON within assets
 * @return A list of all FlagData held within the JSON
 */
fun loadJSON (context: Context): List<FlagData> {
    val dataString = context.assets.open("FlagData.json")
        .bufferedReader()
        .use { it.readText() }

    return Json.decodeFromString<List<FlagData>>(dataString)
}