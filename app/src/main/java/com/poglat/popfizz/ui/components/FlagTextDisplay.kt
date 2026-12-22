// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.poglat.popfizz.ui.theme.LightCorrect
import com.poglat.popfizz.ui.theme.LightCorrectText
import com.poglat.popfizz.ui.theme.LightIncorrect
import com.poglat.popfizz.ui.theme.LightIncorrectText
import com.poglat.popfizz.ui.theme.LongAnswerContainer
import com.poglat.popfizz.ui.theme.LongAnswerSecondary

/**
 * Gives a flag and an input box to fill with the corresponding country name
 *
 * @param state Class responsible for dealing with changes and storing information
 * @param timeUp Whether the timer has finished or the game has ended
 * @param onCorrect The function called when correct input is given
 * @param shouldFocus Whether focus should be called to the Composable
 * @param onFocus The function called when focus is called via shouldFocus
 */
@Composable
fun FlagText(
    state: FlagTextState,
    timeUp: Boolean,
    onCorrect: () -> Unit,
    shouldFocus: Boolean,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editable = false
    var displayText = state.formalName
    var backColor = LongAnswerSecondary
    var textColor = Color.White
    var bold = true
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(shouldFocus) {
        if (shouldFocus) {
            focusRequester.requestFocus()
            onFocus()
        }
    }

    // todo: add darkmode support
    if (state.correct)
    {
        backColor = LightCorrect
        textColor = LightCorrectText
    }
    else if (timeUp){
        backColor = LightIncorrect
        textColor = LightIncorrectText
    }
    else {
        editable = true
        displayText = state.inputText
        bold = false
    }

    Column( //todo: theme
        modifier = modifier
            .background(LongAnswerContainer)
            .padding(10.dp)
            .fillMaxWidth()
        ,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        AsyncImage(
            modifier = Modifier
                .height(200.dp)
                .background(LongAnswerSecondary)
                .padding(10.dp)
                .fillMaxWidth()
            ,
            model = ImageRequest.Builder(LocalContext.current)
                .data("file:///android_asset/flags/${state.countryId}.svg")
                .build(),
            contentDescription = "flag with ISO 3166 Code ${state.countryId}",
            contentScale = ContentScale.Fit,
        )
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
            ,
            readOnly = !editable,
            value = displayText,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = backColor,
                focusedContainerColor = backColor,
                unfocusedTextColor = textColor,
                focusedTextColor = textColor
            ),
            textStyle = TextStyle(
                fontWeight = if(bold) FontWeight.Bold else FontWeight.Normal,
                fontSize = 20.sp),
            onValueChange = { if (state.updateInput(it)) onCorrect() }
        )
    }
}

@Preview
@Composable
private fun FlagTextPreview() {
    FlagText(
        FlagTextState(
            "AD",
            "Andorra",
            listOf("andorra")
        ),
        true,
        {},
        false,
        {}
    )
}