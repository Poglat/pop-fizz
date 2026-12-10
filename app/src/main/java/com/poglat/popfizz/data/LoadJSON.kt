// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import android.content.Context
import kotlinx.serialization.json.Json

fun loadJSON (context: Context): List<FlagData> {
    val dataString = context.assets.open("FlagData.json")
        .bufferedReader()
        .use { it.readText() }

    return Json.decodeFromString<List<FlagData>>(dataString)
}