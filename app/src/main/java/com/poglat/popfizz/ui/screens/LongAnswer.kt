package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.poglat.popfizz.ui.components.FlagText

@Composable
fun LongAnswerScreen(modifier: Modifier = Modifier) {
    val viewModel = LongAnswerViewModel()
    Column(modifier = modifier) {
        FlagText(viewModel.flagState, false)
    }
}