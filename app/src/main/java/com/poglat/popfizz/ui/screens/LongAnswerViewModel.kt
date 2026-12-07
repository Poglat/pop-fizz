package com.poglat.popfizz.ui.screens

import androidx.lifecycle.ViewModel
import com.poglat.popfizz.ui.components.FlagTextState

class LongAnswerViewModel: ViewModel() {
    val flagState = FlagTextState(
        "BA",
        "Bosnia and Herzegovina",
        listOf(
            "bosnia and herzegovina",
            "bosnia"
        )
    )
}