// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

/**
 * Shows a running count against a total
 *
 * @param amount The current count
 * @param total The amount counting towards
 */
@Composable
fun Counter(
    amount: Int,
    total: Int,
) {
    Text(
        " $amount / $total ",
        fontSize = 20.sp)
}