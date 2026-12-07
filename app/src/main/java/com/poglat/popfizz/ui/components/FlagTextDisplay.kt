package com.poglat.popfizz.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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
        Text(state.countryId)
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