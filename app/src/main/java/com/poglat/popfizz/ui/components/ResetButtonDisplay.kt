// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ResetButton(resetFun: () -> Unit) {
    OutlinedButton(
        onClick = { resetFun() }
    ) {Text("Reset")}
}