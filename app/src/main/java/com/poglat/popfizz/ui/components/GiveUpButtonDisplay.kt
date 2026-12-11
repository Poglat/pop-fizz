package com.poglat.popfizz.ui.components

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun GiveUpButton(surrenderFun: () -> Unit) {
    OutlinedButton(
        onClick = { surrenderFun() }
    ) {Text("Give Up")}
}