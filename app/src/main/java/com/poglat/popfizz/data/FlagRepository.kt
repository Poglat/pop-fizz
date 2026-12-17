// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import android.content.Context

class FlagRepository (context: Context) {
    val flags = loadJSON(context)

    fun filter(gameOptions: GameOptions): List<FlagData> {
        val filteredList = mutableListOf<FlagData>()

        for (data in flags) {
            if(
                (((gameOptions.validContinents.toInt() shr (data.continent + 2)) and 1) != 0) &&
                (data.unMembership || ! gameOptions.forceUn)
                )
            { filteredList += data }
        }
        return filteredList.shuffled()
    }
}