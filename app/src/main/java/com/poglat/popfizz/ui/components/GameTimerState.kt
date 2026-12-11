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

class GameTimerState(val targetTime: Int) {
    var runningTime by mutableIntStateOf(0)
        private set
    var timeUp by mutableStateOf(false)
        private set

    private var ticker: Timer? = null

    init {
        start()
    }

    fun start() {
        if (ticker != null) { stop() }

        ticker = run {
            val action: TimerTask.() -> Unit =
                if (targetTime >= 0) {
                    { if (++runningTime == targetTime) stop() }
                }
                else {
                    { runningTime++ }
                }

            timer(initialDelay = 1000, period = 1000, action = action)
        }
    }

    fun stop() {
        ticker?.cancel()
        ticker = null
        timeUp = true
    }

    fun reset() {
        stop()
        runningTime = 0
        timeUp = false
        start()
    }
}