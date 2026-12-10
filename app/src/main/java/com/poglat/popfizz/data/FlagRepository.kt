// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.data

import android.content.Context

class FlagRepository (context: Context) {
    val flags = loadJSON(context)
}