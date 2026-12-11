// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poglat.popfizz.ui.components.Counter
import com.poglat.popfizz.ui.components.FlagText
import com.poglat.popfizz.ui.components.GameTimer
import com.poglat.popfizz.ui.components.GiveUpButton
import com.poglat.popfizz.ui.components.ResetButton

@Composable
fun LongAnswerScreen(
    modifier: Modifier = Modifier,
    viewModel: LongAnswerViewModel = viewModel(factory = LongAnswerViewModel.Factory)
) {

    Column (modifier = modifier){
        Row {
            Counter(viewModel.correctCount, viewModel.totalFlags)
            GameTimer(viewModel.timeState)
            GiveUpButton { viewModel.giveUp() }
            ResetButton { viewModel.reset() }
        }
        LazyColumn (
            modifier = Modifier
                .background(Color(0xFFb882ff)) //todo: theme
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
            ,
            verticalArrangement = Arrangement.spacedBy(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            items(viewModel.flagStates) { flagState ->
                FlagText(
                    flagState,
                    viewModel.timeState.timeUp,
                    {viewModel.onCorrectAnswer()}
                )
            }
        }
    }
}