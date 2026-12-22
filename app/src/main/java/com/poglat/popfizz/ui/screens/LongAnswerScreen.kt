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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.poglat.popfizz.ui.components.Counter
import com.poglat.popfizz.ui.components.FlagText
import com.poglat.popfizz.ui.components.GameTimer
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * The Long Answer game mode.
 * Displays a list of flags and input boxes to be filled with their country's name
 *
 * @param viewModel Class responsible for managing persistent data
 * @param returnMenu Function called to return to the main menu
 */
@Composable
fun LongAnswerScreen(
    viewModel: LongAnswerViewModel,
    returnMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lazyState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var focusCode: String? by remember { mutableStateOf(viewModel.flagStates[0].countryId) }

    Column (modifier = modifier){
        Row (
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            GameTimer(viewModel.timeState)
            Counter(
                viewModel.correctCount,
                viewModel.totalFlags
            )
            if (viewModel.timeState.timeUp) {
                OutlinedButton(
                    onClick = {returnMenu()}
                ) {Text("Menu") }
            }
            else {
                OutlinedButton(
                    onClick = { viewModel.giveUp() }
                ) { Text("Give Up") }
            }

            OutlinedButton (
                onClick = {
                    focusManager.clearFocus()
                    viewModel.reset()
                    coroutineScope.launch {
                        lazyState.scrollToItem(0)
                    }
                    focusCode = viewModel.flagStates[0].countryId
                }
            ) {Text("Try Again") }
        }
        LazyColumn ( // todo: lazy grid for larger screens
            state = lazyState,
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
                    {
                        val currentIndex = viewModel.flagStates.indexOf(flagState)
                        val scrollIndex = viewModel.onCorrectAnswer(currentIndex)
                        if (scrollIndex != null) {
                            coroutineScope.launch {
                                // only animate on small scrolls
                                if (abs(currentIndex - scrollIndex) <= 5) {
                                    lazyState.animateScrollToItem(scrollIndex)
                                }
                                else {
                                    lazyState.scrollToItem(scrollIndex)
                                }
                            }
                            focusCode = viewModel.flagStates[scrollIndex].countryId
                        }
                    },
                    flagState.countryId == focusCode,
                    {focusCode = null}
                )
            }
        }
    }
}