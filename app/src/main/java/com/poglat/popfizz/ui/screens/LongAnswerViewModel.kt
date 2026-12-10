// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import com.poglat.popfizz.ui.components.FlagTextState
import com.poglat.popfizz.ui.components.GameTimerState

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
    val totalTime = 67

    val totalFlags = flagStates.size
    val correctCount by derivedStateOf{ flagStates.count { it.correct } }
    val timeState = GameTimerState(totalTime)
}