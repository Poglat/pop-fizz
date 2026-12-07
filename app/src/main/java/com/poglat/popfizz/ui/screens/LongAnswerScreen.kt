package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.poglat.popfizz.ui.components.FlagText
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LongAnswerScreen(
    modifier: Modifier = Modifier,
    viewModel: LongAnswerViewModel = viewModel()
) {
    Column(modifier = modifier) {
        for (state in viewModel.flagStates) {
            FlagText(state, false)
        }
    }
}