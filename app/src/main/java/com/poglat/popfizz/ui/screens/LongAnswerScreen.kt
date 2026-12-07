package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poglat.popfizz.ui.components.Counter
import com.poglat.popfizz.ui.components.FlagText

@Composable
fun LongAnswerScreen(
    modifier: Modifier = Modifier,
    viewModel: LongAnswerViewModel = viewModel()
) {
    Column(modifier = modifier) {
        Counter(viewModel.correctCount, viewModel.totalFlags)
        for (state in viewModel.flagStates) {
            FlagText(state, false)
        }
    }
}