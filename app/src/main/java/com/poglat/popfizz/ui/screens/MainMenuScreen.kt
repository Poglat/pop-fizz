package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.poglat.popfizz.data.timeControls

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
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Column {
                var expanded by remember { mutableStateOf(false) }
                OptionText("Time Control")
                Button(
                    { expanded = !expanded },
                ) {
                    Text("${timeControls[viewModel.timeControlIndex].name}  \\/")
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        timeControls.forEachIndexed { i, (name, seconds) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (seconds > 0) "$name: %02d:%02d"
                                            .format(seconds / 60, seconds % 60)
                                        else name
                                    )
                                },
                                onClick = {
                                    viewModel.timeControlIndex = i
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            Column {
                OptionText("UN Membership")
                Button(
                    {viewModel.unStatus = !viewModel.unStatus }
                ) {Text(
                    if(viewModel.unStatus) "Only UN Members"
                    else "All Countries"
                )}

            }
        }
        Button(
            onClick = { startLongAnswer(
                GameOptions(
                    timeControls[viewModel.timeControlIndex].seconds,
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
        ,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmallEmphasized
    )
}

@Preview (showBackground = true)
@Composable
private fun MainMenuPreview() {MainMenuScreen({})}