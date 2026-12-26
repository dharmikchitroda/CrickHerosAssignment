package com.example.cricheroes_sample.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.core.R as CoreR
import com.example.cricheroes_sample.ui.matches.MatchListScreen
import com.example.cricheroes_sample.ui.scoring.ScoringScreen

enum class MainTab {
    SCORING,
    MATCHES
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onMatchClick: (Int) -> Unit = {}
) {

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.SCORING) }

    // on matches screen back press move scoring page
    BackHandler(enabled = selectedTab != MainTab.SCORING) {
        selectedTab = MainTab.SCORING
    }
    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                // scoring
                NavigationBarItem(
                    selected = selectedTab == MainTab.SCORING, // selected only , with bc round clr
                    onClick = { selectedTab = MainTab.SCORING },
                    icon = {
                        Icon(
                            painter = painterResource(
                                id = CoreR.drawable.full_scorecard
                            ),
                            contentDescription = "Scoring",
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text("Scoring") }
                )
                // matches
                NavigationBarItem(
                    selected = selectedTab == MainTab.MATCHES,
                    onClick = { selectedTab = MainTab.MATCHES },
                    icon = {
                        Icon(
                            painter = painterResource(id = CoreR.drawable.batsman),
                            contentDescription = "Matches",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Unspecified
                        )
                    },
                    label = { Text("Matches") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                MainTab.SCORING -> ScoringScreen()
                MainTab.MATCHES -> MatchListScreen(onMatchClick = onMatchClick)
            }
        }
    }
}
