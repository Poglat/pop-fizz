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
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.poglat.popfizz.ui.screens.LongAnswerScreen
import com.poglat.popfizz.ui.screens.MainMenuScreen
import com.poglat.popfizz.ui.theme.PopFizzTheme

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

@Composable
fun Nav3(modifier: Modifier = Modifier) {
    val backStack = remember { mutableStateListOf(0) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                0 -> NavEntry(key) {
                    MainMenuScreen({ backStack.add(1) }, modifier)
                }
                1 -> NavEntry(key) {
                    LongAnswerScreen(modifier)
                }
                else -> NavEntry(key) {
                    Text("Unrecognised key: '$key'", modifier = modifier)
                }
            }
        }
    )
}