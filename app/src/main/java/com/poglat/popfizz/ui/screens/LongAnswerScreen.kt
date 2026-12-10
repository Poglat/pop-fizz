// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poglat.popfizz.ui.components.Counter
import com.poglat.popfizz.ui.components.FlagText
import com.poglat.popfizz.ui.components.GameTimer

@Composable
fun LongAnswerScreen(
    modifier: Modifier = Modifier,
    viewModel: LongAnswerViewModel = viewModel(factory = LongAnswerViewModel.Factory)
) {

    Column (modifier = modifier){
        Row {
            Counter(viewModel.correctCount, viewModel.totalFlags)
            GameTimer(viewModel.timeState)
        }
        LazyColumn{
            items(viewModel.flagStates) { flagState ->
                FlagText(flagState, viewModel.timeState.timeUp)
            }
        }
    }
}