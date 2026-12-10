// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz

import android.app.Application
import com.poglat.popfizz.data.FlagRepository

class PopFizzApplication: Application() {
    val flagsRepository by lazy { FlagRepository(this) }
}