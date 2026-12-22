// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

/**
 * Holds information required to start any variety of flag game
 *
 * @property timeSeconds The amount of time allowed in seconds
 * @property validContinents A byte representing which continents are to pass the filter
 * @property forceUn Whether the only allowed countries are those who are UN members
 */
class GameOptions (
    val timeSeconds: Int = timeControls[0].seconds,
    val validContinents: UByte = (-1).toUByte(),
    val forceUn: Boolean = true
)

/**
 * The name and time allowed for different settings
 *
 * @property name The name of the time mode
 * @property seconds The length in seconds of the mode
 */
data class TimeControl(val name: String, val seconds: Int)

/**
 * The canonical list of valid TimeControls
 */
val timeControls = listOf(
    TimeControl(name = "Classical", seconds = 1200),
    TimeControl(name = "Rapid",     seconds = 600),
    TimeControl(name = "Blitz",     seconds = 300),
    TimeControl(name = "Bullet",    seconds = 60),
    TimeControl(name = "Unlimited", seconds = 0)
)