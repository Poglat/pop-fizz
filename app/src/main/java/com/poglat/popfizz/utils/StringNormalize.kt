// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.utils

val whitespace = Regex("\\s+")

fun String.normalize(): String {
    return this.lowercase()
        .replace("-", " ")
        .trim()
        .replace(whitespace, " ")
}