// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.poglat.popfizz.data.FlagData
import com.poglat.popfizz.utils.normalize

class FlagTextState(
    val countryId: String,
    val formalName: String,
    val validNames: List<String>
) {
    constructor(flagData: FlagData) : this(flagData.isoCode, flagData.displayName, flagData.checkNames)
    var correct by mutableStateOf(false)
        private set
    var inputText by mutableStateOf("")
        private set

    fun checkName(inText: String) {
        val checkText = inText.normalize()
        for (name in validNames) {
            if (name == checkText) {
                correct = true
                return
            }
        }
    }

    fun updateInput(newText: String) {
        inputText = newText
        checkName(inputText)
    }

    fun reset() {
        correct = false
        updateInput("")
    }
}