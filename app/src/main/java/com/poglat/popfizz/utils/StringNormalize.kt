package com.poglat.popfizz.utils

val whitespace = Regex("\\s+")

fun String.normalize(): String {
    return this.lowercase()
        .trim()
        .replace(whitespace, " ")
}