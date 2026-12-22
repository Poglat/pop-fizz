package com.poglat.popfizz.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel for the Main Menu
 *
 * @property timeControlIndex The index of the canonical time control selected
 * @property continents A byte representing which continents should be included
 * @property unStatus Whether only UN Member states should be included
 */
class MainMenuViewModel: ViewModel() {
    var timeControlIndex by mutableIntStateOf(0)
    var continents by mutableStateOf((-1).toUByte())
    var unStatus by mutableStateOf(true)
}