package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poglat.popfizz.data.GameOptions

@Composable
fun MainMenuScreen(
    startLongAnswer: (GameOptions) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MainMenuViewModel = viewModel()
) {
    // Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFA0FF))
    )
    Column(
        modifier = modifier
            .padding(horizontal = 50.dp)
        ,
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Pop Fizz!",
            style = MaterialTheme.typography.displayLarge
        )
        var expanded by remember { mutableStateOf(false) }
        var timeControl by remember { mutableStateOf("Classical") } // todo: give authority on time to ViewModel
        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            OptionText("Time Control")
            Button(
                { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("$timeControl  \\/")
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    DropdownMenuItem(
                        text = { Text("Classical: 20 Minutes") },
                        onClick = {
                            viewModel.seconds = 1200
                            timeControl = "Classical"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rapid: 10 Minutes") },
                        onClick = {
                            viewModel.seconds = 600
                            timeControl = "Rapid"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Blitz : 5 Minutes") },
                        onClick = {
                            viewModel.seconds = 300
                            timeControl = "Blitz"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Bullet: 1 Minute") },
                        onClick = {
                            viewModel.seconds = 60
                            timeControl = "Bullet"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Unlimited") },
                        onClick = {
                            viewModel.seconds = -1
                            timeControl = "Unlimited"
                            expanded = false
                        }
                    )
                }
            }
        }
        Button(
            onClick = { startLongAnswer(
                GameOptions(
                    viewModel.seconds,
                    viewModel.continents,
                    viewModel.unStatus
                )
            ) }
        ) {
            Text(
                "Start",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
@Composable
private fun OptionText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text,
        modifier = modifier
            .background(Color(0xFFFFFFFF))
            .fillMaxWidth()
        ,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmallEmphasized
    )
}

@Preview (showBackground = true)
@Composable
private fun MainMenuPreview() {MainMenuScreen({})}