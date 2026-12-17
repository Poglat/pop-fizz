// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

class GameOptions (
    val timeSeconds: Int = timeControls[0].seconds,
    val validContinents: UByte = (-1).toUByte(),
    val forceUn: Boolean = true
)

data class TimeControl(val name: String, val seconds: Int)

val timeControls = listOf(
    TimeControl(name = "Classical", seconds = 1200),
    TimeControl(name = "Rapid",     seconds = 600),
    TimeControl(name = "Blitz",     seconds = 300),
    TimeControl(name = "Bullet",    seconds = 60),
    TimeControl(name = "Unlimited", seconds = 0)
)