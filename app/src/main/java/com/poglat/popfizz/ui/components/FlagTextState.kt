package com.poglat.popfizz.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class FlagTextState(
    val countryId: String,
    val formalName: String,
    val validNames: List<String>
) {
    var correct by mutableStateOf(false)
        private set
    var inputText by mutableStateOf("")
        private set

    fun checkName(checkText: String) {
        for (name in validNames) {
            if (name == checkText) { // TODO: Add Normalize Function
                correct = true
                return
            }
        }
    }

    fun updateInput(newText: String) {
        inputText = newText
        checkName(inputText)
    }
}