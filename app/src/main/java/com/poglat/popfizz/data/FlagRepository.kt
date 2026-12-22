// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import android.content.Context

/**
 * Held by PopFizzApplication in order to share a list of FlagData
 *
 * @param context Context used by loadJSON in order to access assets
 * @property flags The list of all flags within the JSON
 */
class FlagRepository (context: Context) {
    val flags = loadJSON(context)

    /**
     * Returns a shuffled subset of all loaded FlagData
     *
     * @param gameOptions Holds the information used in filtering; namely validContents and forceUn
     * @return Shuffled list of FlagData that matches the filter
     */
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