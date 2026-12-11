// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens


import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poglat.popfizz.PopFizzApplication
import com.poglat.popfizz.data.FlagRepository
import com.poglat.popfizz.data.GameOptions
import com.poglat.popfizz.ui.components.FlagTextState
import com.poglat.popfizz.ui.components.GameTimerState


class LongAnswerViewModel (
    flagRepository: FlagRepository
): ViewModel() {
    val gameOptions = GameOptions() // todo: read from SavedStateHandle
    val flagStates = flagRepository.filter(gameOptions)
        .map{ FlagTextState(it, {checkVictory()}) }.
        toMutableStateList()
    val totalTime = gameOptions.timeSeconds

    val totalFlags = flagStates.size
    val correctCount by derivedStateOf{ flagStates.count { it.correct } }
    val victory by derivedStateOf { totalFlags == correctCount && correctCount != 0 }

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

    fun reset() {
        for (flagState in flagStates) {
            flagState.reset()
        }

        timeState.reset()

        flagStates.shuffle()
    }

    fun giveUp() {
        timeState.stop()
    }

    fun checkVictory() {
        if (victory) timeState.stop()
    }
}