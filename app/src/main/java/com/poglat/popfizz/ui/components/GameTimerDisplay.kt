// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun GameTimer(
    state: GameTimerState,
) {
    val timeLeft = state.targetTime - state.runningTime
    Text(
        "[ %02d:%02d ]".format(timeLeft / 60, timeLeft % 60),
        fontSize = 20.sp
    )
}