package com.poglat.popfizz.utils

/**
 * Returns the name of a continent based on a Byte.
 * 2 Least significant bits ignored
 *
 * @return Name of continent(s)
 */
fun UByte.getContinent(): String {
    return when (this.toInt().shr(2)) {
        1  -> "Africa"
        2  -> "Asia"
        4  -> "Europe"
        8  -> "North America"
        16 -> "Oceania"
        32 -> "South America"

        6  -> "Eurasia"
        7  -> "Afro-Eurasia"
        40 -> "The Americas"
        63 -> "The World"

        0 -> "None Selected"

        else -> "Custom"
    }
}