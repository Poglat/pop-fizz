// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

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
    var backColor = Color.LightGray
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(shouldFocus) {
        if (shouldFocus) {
            focusRequester.requestFocus()
            onFocus()
        }
    }

    if (state.correct) backColor = Color.Green
    else if (timeUp) backColor = Color.Red
    else {
        editable = true
        displayText = state.inputText
    }

    Column( //todo: theme
        modifier = modifier
            .background(Color(0xFF995ffc))
            .padding(10.dp)
            .fillMaxWidth()
        ,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        AsyncImage(
            modifier = Modifier
                .height(200.dp)
                .background(Color(0xff692fef))
                .padding(10.dp)
                .fillMaxWidth()
            ,
            model = ImageRequest.Builder(LocalContext.current)
                .data("file:///android_asset/flags/${state.countryId}.svg")
                .build(),
            contentDescription = "flag with ISO 3166 Code ${state.countryId}",
            contentScale = ContentScale.Fit,
        )
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
            ,
            readOnly = !editable,
            value = displayText,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = backColor,
                focusedContainerColor = backColor
            ),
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
        false,
        {},
        false,
        {}
    )
}