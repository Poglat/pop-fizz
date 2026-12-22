// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Timer
import java.util.TimerTask
import kotlin.concurrent.timer

/**
 * A running timer to keep track of time left
 *
 * @property targetTime The total time being ticked down from; <= 0 ticks up instead
 * @property runningTime The time left, to be displayed to by the Composable
 * @property timeUp Whether the timer has reached its end
 * @property ticker The object holding the timing logic
 */
class GameTimerState(val targetTime: Int) {
    var runningTime by mutableIntStateOf(targetTime)
        private set
    var timeUp by mutableStateOf(false)
        private set

    private var ticker: Timer? = null // TODO: More consistent method to get time

    init {
        start()
    }

    /**
     * Starts the timer anew
     */
    fun start() {
        if (ticker != null) { stop() }
        ticker = run {
            val action: TimerTask.() -> Unit =
                if (targetTime > 0) {
                    { if (--runningTime == 0) stop() }
                }
                else {
                    { runningTime++ }
                }

            timer(initialDelay = 1000, period = 1000, action = action)
        }
    }

    /**
     * Pauses the time
     * Starting resumes with the same runningTime
     */
    fun stop() {
        ticker?.cancel()
        ticker = null
        timeUp = true
    }

    /**
     * Resets running time to 0 and starts timer again
     */
    fun reset() {
        stop()
        runningTime = 0
        timeUp = false
        start()
    }
}