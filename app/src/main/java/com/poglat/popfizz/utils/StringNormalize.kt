// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.utils

val whitespace = Regex("\\s+")

/**
 * Returns a normalized string for validation.
 * Removes unnecessary whitespace, sets to lowercase, punctuation
 * TODO: Diacritics, more Punc
 *
 * @return Normalized string
 */
fun String.normalize(): String {
    return this.lowercase()
        .replace("-", " ")
        .trim()
        .replace(whitespace, " ")
}