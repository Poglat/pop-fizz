// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.poglat.popfizz.data.FlagData
import com.poglat.popfizz.utils.normalize

/**
 * State for FlagText
 *
 * @property countryId Unique code used to access the appropriate flag image
 * @property formalName Name to be displayed as the correct answer
 * @property validNames The list of normalized names which inputs are checked against
 * @property correct Whether a correct answer has been given to the input
 * @property inputText The text inputted via the Composable
 */
class FlagTextState(
    val countryId: String,
    val formalName: String,
    val validNames: List<String>,
) {
    constructor(flagData: FlagData) : this(
        flagData.isoCode,
        flagData.displayName,
        flagData.checkNames
    )

    var correct by mutableStateOf(false)
        private set
    var inputText by mutableStateOf("")
        private set

    /**
     * Validates if an answer matches the flag
     *
     * @param inText The text checked against validNames
     * @return The correctness of the input text
     */
    fun checkName(inText: String): Boolean {
        val checkText = inText.normalize()
        for (name in validNames) {
            if (name == checkText) {
                correct = true
                return true
            }
        }
        correct = false
        return false
    }

    /**
     * Updates the input to a new String
     * Calls checkName to validate the new String
     *
     * @param newText The text the input is changed to
     * @return The correctness of the input text
     */
    fun updateInput(newText: String): Boolean {
        inputText = newText
        return checkName(inputText)
    }

    /**
     * Sets the state to a blank unanswered state
     */
    fun reset() {
        updateInput("") // falseness of the new text sets correct to false
    }
}