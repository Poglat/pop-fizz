// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

/**
 * Shows a timer formatted to MM:SS
 *
 * @param state The GameTimer holding the clock
 */
@Composable
fun GameTimer(
    state: GameTimerState,
) {
    Text(
        "[ %02d:%02d ]".format(state.runningTime / 60, state.runningTime % 60),
        fontSize = 20.sp
    )
}