// SPDX-License-Identifier: GPL-3.0-only
// Copyright (c) 2026 Poglat
package com.poglat.popfizz.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

@Composable
fun FlagText(
    state: FlagTextState,
    timeUp: Boolean
) {
    var editable = false
    var displayText = state.formalName
    var backColor = Color.LightGray

    if (state.correct) backColor = Color.Green
    else if (timeUp) backColor = Color.Red
    else {
        editable = true
        displayText = state.inputText
    }

    Column {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("file:///android_asset/flags/${state.countryId}.svg")
                .build(),
            contentDescription = "flag with ISO 3166 Code ${state.countryId}",
            contentScale = ContentScale.Crop,
        )
        OutlinedTextField(
            readOnly = !editable,
            value = displayText,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = backColor,
                focusedContainerColor = backColor
            ),
            onValueChange = { state.updateInput(it) }
        )
        Text(
            if(state.correct) "Correct"
            else "Incorrect"
        )
    }
}