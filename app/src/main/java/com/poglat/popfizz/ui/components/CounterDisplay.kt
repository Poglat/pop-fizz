package com.poglat.popfizz.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun Counter(amount: Int, total: Int) {
    Text("$amount / $total")
}