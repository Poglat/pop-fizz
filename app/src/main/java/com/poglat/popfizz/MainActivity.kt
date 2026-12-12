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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.poglat.popfizz.ui.screens.LongAnswerScreen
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
                    LongAnswerScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PopFizzTheme {
        LongAnswerScreen()
    }
}