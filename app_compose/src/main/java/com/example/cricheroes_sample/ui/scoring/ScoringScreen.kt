package com.example.cricheroes_sample.ui.scoring

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun ScoringScreen(modifier: Modifier = Modifier) {
    var showQuickOptions by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Bar + Score Hero
        ScoreHeroSection(modifier = Modifier.weight(0.44f))

        // Bowler + Ball Timeline
        BowlerTimelineSection()

        // Scoring Keypad Grid
        KeypadBtns(modifier = Modifier.weight(0.42f))

        // Quick Options Bar
        QuickOptionsBar(onClick = { showQuickOptions = true })
    }

    if (showQuickOptions) {
        QuickOptBottomSheet(
            onDismiss = { showQuickOptions = false }
        )
    }
}




