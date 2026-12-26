package com.example.cricheroes_sample.ui.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.model.ui.MatchDetailUi
import com.example.core.viewmodel.MatchDetailUiState
import com.example.core.viewmodel.MatchDetailViewModel
import com.example.cricheroes_sample.ui.component.LoadinOverlay
import com.example.cricheroes_sample.ui.theme.CricTextDark

@Composable
fun MatchDetailScreen(matchId: Int, onBackClick: () -> Unit) {
    val viewModel: MatchDetailViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(matchId) { viewModel.loadMatchDetail(matchId) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F8))
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = CricTextDark)
            }
            Text("Match Detail", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CricTextDark)
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (val state = uiState) {
                MatchDetailUiState.Idle,
                MatchDetailUiState.Loading -> LoadinOverlay()
                MatchDetailUiState.Unavailable -> Text("Details unavailable", color = CricTextDark)
                is MatchDetailUiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = CricTextDark)
                    Button(onClick = { viewModel.loadMatchDetail(matchId) }) { Text("Retry") }
                }
                is MatchDetailUiState.Success -> DetailContent(state.detail)
            }
        }
    }
}


@Composable
private fun DetailContent(detail: MatchDetailUi) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "${detail.teamA} vs ${detail.teamB}",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CricTextDark
        )
        Text(
            text = "${detail.totalScore} in ${detail.overs} overs",
            fontSize = 16.sp,
            color = CricTextDark
        )
        ScoreTable(
            title = "${detail.teamA} Innings",
            header = listOf("Batsman", "Runs", "Balls", "Strike Rate"),
            rows = detail.battingRows.map {
                listOf(it.name, "${it.runs}", "${it.balls}", it.strikeRate)
            }
        )
        ScoreTable(
            title = "${detail.teamB} Bowling",
            header = listOf("Bowler", "Overs", "Wickets", "Economy"),
            rows = detail.bowlingRows.map {
                listOf(it.name, it.overs, "${it.wickets}", it.economy)
            }
        )
        Text(detail.result, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = CricTextDark)
    }
}

@Composable
private fun ScoreTable(title: String, header: List<String>, rows: List<List<String>>) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Text(title, Modifier.padding(12.dp), fontWeight = FontWeight.Bold, color = CricTextDark)
        TableRow(header, Modifier.background(Color(0xFFE8ECF1)), Color.Gray)
        rows.forEach {
            TableRow(it)
            HorizontalDivider()
        }
    }
}

@Composable
private fun TableRow(
    cells: List<String>,
    modifier: Modifier = Modifier,
    color: Color = CricTextDark
) {
    Row(modifier.fillMaxWidth().padding(12.dp)) {
        cells.forEachIndexed { index, cell ->
            Text(
                cell,
                Modifier.weight(if (index == 0) 1.4f else 1f),
                textAlign = if (index == 0) TextAlign.Start else TextAlign.End,
                fontSize = 13.sp,
                color = color
            )
        }
    }
}
