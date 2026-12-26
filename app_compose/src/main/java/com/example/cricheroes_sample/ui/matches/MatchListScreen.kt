package com.example.cricheroes_sample.ui.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.model.response.MatchSummaryResponse
import com.example.core.viewmodel.MatchListUiState
import com.example.core.viewmodel.MatchListViewModel
import com.example.cricheroes_sample.ui.component.LoadinOverlay
import com.example.cricheroes_sample.ui.theme.CricGreen
import com.example.cricheroes_sample.ui.theme.CricRed
import com.example.cricheroes_sample.ui.theme.CricTeal
import com.example.cricheroes_sample.ui.theme.CricTextDark


@Composable
fun MatchListScreen(
    onMatchClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: MatchListViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F8))
    ) {
        MatchListTopBar(
            onLoadMatches = { viewModel.loadMatches() },
            onPreviewEmpty = { viewModel.showEmptyState() },
            onPreviewError = { viewModel.showErrorState() }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val state = uiState) {
                is MatchListUiState.Idle,
                is MatchListUiState.Loading -> LoadinOverlay()
                is MatchListUiState.Success -> SuccessState(
                    matches = state.matches,
                    onMatchClick = onMatchClick
                )
                is MatchListUiState.Empty -> EmptyState()
                is MatchListUiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { viewModel.loadMatches() }
                )
            }
        }
    }
}


@Composable
private fun SuccessState(
    matches: List<MatchSummaryResponse>,
    onMatchClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(
            items = matches,
            key = { it.id }
        ) { match ->
            MatchCard(
                team1 = match.teamA,
                team2 = match.teamB,
                score = match.score,
                overs = match.overs,
                status = match.status,
                onClick = { onMatchClick(match.id) }
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "No matches",
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No matches found",
                    color = CricTextDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Something went wrong",
                        color = CricTextDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message,
                        color = Color(0xFF6B7280),
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = CricTeal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "Retry", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MatchListTopBar(
    onLoadMatches: () -> Unit = {},
    onPreviewEmpty: () -> Unit = {},
    onPreviewError: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Matches",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CricTextDark
        )

        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = CricTextDark
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Load Matches") },
                    onClick = {
                        showMenu = false
                        onLoadMatches()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Preview Empty State") },
                    onClick = {
                        showMenu = false
                        onPreviewEmpty()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Preview Error State") },
                    onClick = {
                        showMenu = false
                        onPreviewError()
                    }
                )
            }
        }
    }
}

// match card
@Composable
fun MatchCard(
    team1: String,
    team2: String,
    score: String,
    overs: String,
    status: String,
    onClick: () -> Unit = {}
) {

    val statusColor = if (status == "Completed") {
        CricGreen
    } else {
        CricRed
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Team names
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = team1,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CricTextDark,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )

                    Text(
                        text = " vs ",
                        fontSize = 16.sp,
                        color = CricTextDark
                    )

                    Text(
                        text = team2,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CricTextDark,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Match status badge
                Box(
                    modifier = Modifier
                        .background(
                            color = statusColor,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                ) {
                    Text(
                        text = status,
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Match score
            Text(
                text = "$score in $overs overs",
                fontSize = 14.sp,
                color = CricTextDark
            )
        }
    }
}

