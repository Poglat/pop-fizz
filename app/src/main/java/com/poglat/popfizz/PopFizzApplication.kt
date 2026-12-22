// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz

import android.app.Application
import com.poglat.popfizz.data.FlagRepository

/**
 * Application class for Pop Fizz.
 * Used to keep list of FlagData in memory
 *
 * @property flagsRepository Holds a list of all FLagData loaded from the JSON
 */
class PopFizzApplication: Application() {
    val flagsRepository by lazy { FlagRepository(this) }
}