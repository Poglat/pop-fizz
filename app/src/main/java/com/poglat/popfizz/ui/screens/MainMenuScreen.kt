package com.poglat.popfizz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poglat.popfizz.data.GameOptions
import com.poglat.popfizz.data.timeControls
import com.poglat.popfizz.utils.getContinent

/**
 * Main menu displayed on open
 *
 * @param startLongAnswer Function called to open the LongAnswer mode
 * @param viewModel Class responsible for managing persistent data
 */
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
            .background(Color(0xFFFF5FC4))
    )
    Column(
        modifier = modifier
        ,
        verticalArrangement = Arrangement.spacedBy(35.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Pop Fizz!",
            color = Color.White,
            style = MaterialTheme.typography.displayLargeEmphasized,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic
        )
        Column (
            modifier = Modifier
                .padding(horizontal = 50.dp)
            ,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "GAME SETTINGS",
                modifier = Modifier
                    .background(Color.Black)
                    .fillMaxWidth()
                ,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = Color.White
                )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFAA00))
                    .padding(6.dp)
                ,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                var timeExpanded by remember { mutableStateOf(false) }
                var contExpanded by remember { mutableStateOf(false)}
                Button(
                    { timeExpanded = !timeExpanded },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow
                    )
                ) {
                    val seconds = timeControls[viewModel.timeControlIndex].seconds
                    OptionText(
                        "%02d:%02d".format(seconds / 60, seconds % 60),
                    )
                    DropdownMenu(
                        expanded = timeExpanded,
                        onDismissRequest = { timeExpanded = false },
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
                                    timeExpanded = false
                                }
                            )
                        }
                    }
                }
                Button(
                    onClick = { contExpanded = ! contExpanded },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow
                    )
                ) {
                    OptionText(viewModel.continents.getContinent())
                    DropdownMenu(
                        expanded = contExpanded,
                        onDismissRequest = { contExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {Text("Set All")},
                            onClick = {
                                if (viewModel.continents < 252.toUByte()) {
                                    viewModel.continents = (-1).toUByte()
                                }
                                else viewModel.continents = 0.toUByte()
                            }

                        )
                        listOf("Africa",
                            "Asia",
                            "Europe",
                            "North America",
                            "Oceania",
                            "South America").forEachIndexed { index, string ->
                                val mask = (1 shl (index + 2)).toUByte()
                                val active = (viewModel.continents and mask) != 0.toUByte()

                            DropdownMenuItem(
                                text = {
                                    Text((if(active) "x " else "") + string)
                                },
                                onClick = {viewModel.continents = viewModel.continents xor mask}
                            )
                        }
                    }
                }
                Button(
                    { viewModel.unStatus = !viewModel.unStatus },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow
                    )
                ) {
                    OptionText(
                        if (viewModel.unStatus) "UN Members"
                        else "All Countries"
                    )
                }
            }
        }
        Button(
            onClick = {
                if (viewModel.continents > 3.toUByte()) {
                    startLongAnswer(
                        GameOptions(
                            timeControls[viewModel.timeControlIndex].seconds,
                            viewModel.continents,
                            viewModel.unStatus
                        )
                    )
                }},
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Green
            )
        ) {
            Text(
                if (viewModel.continents > 3.toUByte()) { "Start" }
                else "Select Continents",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineLarge,
            )
        }
    }
}

/**
 * Label for changing options in the menu
 *
 * @param text The text to be shown
 */
@Composable
private fun OptionText(
    text: String
) {
    Text( text,
        color = Color.Black,
        fontWeight = FontWeight.Black,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleLarge
    )
}

@Preview (showBackground = true)
@Composable
private fun MainMenuPreview() {MainMenuScreen({})}