package com.poglat.popfizz.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainMenuViewModel: ViewModel() {
    var timeControlIndex by mutableIntStateOf(0)
    var continents by mutableIntStateOf(-1)
    var unStatus by mutableStateOf(true)
}