package com.poglat.popfizz.ui.screens

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.poglat.popfizz.ui.components.FlagTextState

class LongAnswerViewModel: ViewModel() {
    val flagStates = listOf(
        FlagTextState(
            "AD",
            "Andorra",
            listOf("andorra")
        ),
        FlagTextState(
            "BA",
            "Bosnia and Herzegovina",
            listOf(
                "bosnia and herzegovina",
                "bosnia"
            )
        ),
        FlagTextState(
            "CF",
            "Central African Republic",
            listOf(
                "central african republic",
                "car"
            )
        )
    )
    val totalFlags = flagStates.size
    val correctCount by derivedStateOf{ flagStates.count { it.correct } }
}