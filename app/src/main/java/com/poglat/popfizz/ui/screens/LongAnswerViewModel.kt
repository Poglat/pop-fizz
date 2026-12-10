// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens


import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poglat.popfizz.PopFizzApplication
import com.poglat.popfizz.data.FlagRepository
import com.poglat.popfizz.ui.components.FlagTextState
import com.poglat.popfizz.ui.components.GameTimerState


class LongAnswerViewModel (
    flagRepository: FlagRepository
): ViewModel() {
    val flagStates = flagRepository.flags.map { FlagTextState(it) }
    val totalTime = 67

    val totalFlags = flagStates.size
    val correctCount by derivedStateOf{ flagStates.count { it.correct } }
    val timeState = GameTimerState(totalTime)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val flags = (this[APPLICATION_KEY] as PopFizzApplication).flagsRepository
                LongAnswerViewModel(
                    flags
                )
            }
        }
    }
}