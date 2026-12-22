// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens


import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.poglat.popfizz.PopFizzApplication
import com.poglat.popfizz.data.FlagRepository
import com.poglat.popfizz.data.GameOptions
import com.poglat.popfizz.ui.components.FlagTextState
import com.poglat.popfizz.ui.components.GameTimerState

/**
 * ViewModel for the Long Answer mode
 *
 * @param gameOptions Settings that determine behavior of the Long Answer mode
 * @param flagRepository Source of FlagData which is transformed into FlagTextState
 * @property flagStates List of all the flags to be included
 * @property totalTime Time given to start the timer
 * @property totalFlags The amount of flags which are being tested
 * @property correctCount The amount of flags that have been correctly answered
 * @property victory Whether all flags have been correctly answered
 * @property timeState The state of the GameTimer
 */
class LongAnswerViewModel (
    gameOptions: GameOptions,
    flagRepository: FlagRepository
): ViewModel() {
    val flagStates = flagRepository.filter(gameOptions)
        .map{ FlagTextState(it) }.
        toMutableStateList() // allow shuffling on reset
    val totalTime = gameOptions.timeSeconds

    val totalFlags = flagStates.size
    val correctCount by derivedStateOf{ flagStates.count { it.correct } }
    val victory by derivedStateOf { totalFlags == correctCount && correctCount != 0 }
    val timeState = GameTimerState(totalTime)

    /**
     * Holds the ViewModelFactory
     */
    companion object {
        /**
         * Creates the ViewModel using the repository within PopFizzApplication and game options
         *
         * @param options Settings that determine behavior of the Long Answer mode
         */
        fun Factory(options: GameOptions) = viewModelFactory {
            initializer {
                val flags = (this[APPLICATION_KEY] as PopFizzApplication).flagsRepository
                LongAnswerViewModel(
                    options,
                    flags
                )
            }
        }
    }

    /**
     * Sets the ViewModel to a blank state for multiple uses.
     * Shuffles flags into new positions
     */
    fun reset() {
        for (flagState in flagStates) {
            flagState.reset()
        }
        timeState.reset()
        flagStates.shuffle()
    }

    /**
     * Prematurely stops the timer to end the attempt
     */
    fun giveUp() {
        timeState.stop()
    }

    /**
     * Stops timer if victory is true, otherwise returns index of the next flag to be focused
     *
     * @param flagIndex The index of the flag which was marked correct
     * @return The index of the next non-correct flag. If all correct returns null
     */
    fun onCorrectAnswer(flagIndex: Int): Int? { // index to scroll to
        if (victory) {
            timeState.stop()
            return null
        }

        var checkIndex = flagIndex
        do {
            checkIndex++
            checkIndex %= totalFlags
            if (!flagStates[checkIndex].correct) {
                return checkIndex
            }
        } while (checkIndex != flagIndex) // if somehow the checks fail or all are correct don't loop forever
        return null
    }
}