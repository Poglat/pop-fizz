// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.poglat.popfizz.data.GameOptions
import com.poglat.popfizz.ui.screens.LongAnswerScreen
import com.poglat.popfizz.ui.screens.LongAnswerViewModel
import com.poglat.popfizz.ui.screens.MainMenuScreen
import com.poglat.popfizz.ui.theme.PopFizzTheme

/**
 * Root behavior called on launch.
 * Loads Nav3 to deal with screen management
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PopFizzTheme {
                Scaffold(modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                ) { innerPadding ->
                    Nav3(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * Object to act as key for MainMenuScreen
 */
data object Home

/**
 * Object to act as key for LongAnswer.
 * Holds GameOptions to be passed into the ViewModel
 */
data class LongAnswer (val options: GameOptions)

/**
 * Navigation manager for each screen
 */
@Composable
fun Nav3(modifier: Modifier = Modifier) {
    val backStack = remember { mutableStateListOf<Any>(Home) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(rememberViewModelStoreNavEntryDecorator()),
        entryProvider = { key ->
            when (key) {
                is Home -> NavEntry(key) {
                    MainMenuScreen(
                        {
                            options: GameOptions ->
                            backStack.add(LongAnswer(options))
                        },
                        modifier
                    )
                }
                is LongAnswer -> NavEntry(key) {
                    val viewModel: LongAnswerViewModel = viewModel(
                        factory = LongAnswerViewModel.Factory(key.options)
                    )
                    LongAnswerScreen(
                        viewModel,
                        { backStack.removeLastOrNull() },
                        modifier
                    )
                }
                else -> NavEntry(key) {
                    Text("Unrecognised key: '$key'", modifier = modifier)
                }
            }
        }
    )
}