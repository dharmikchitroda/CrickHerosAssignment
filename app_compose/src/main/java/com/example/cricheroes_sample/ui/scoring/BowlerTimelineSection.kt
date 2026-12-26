package com.example.cricheroes_sample.ui.scoring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.R as CoreR

private data class BallUiModel(
    val text: String,
    val bgColor: Color,
    val extraLabel: String? = null
)

@Composable
fun BowlerTimelineSection(modifier: Modifier = Modifier) {
    val balls = remember {
        listOf(
            BallUiModel("0", Color.White),
            BallUiModel("4", Color(0xFFF59E0B)),
            BallUiModel("1", Color.White),
            BallUiModel("2", Color(0xFFA0ABB5), "NB"),
            BallUiModel("6", Color(0xFF9AC92B)),
            BallUiModel("2", Color(0xFFA0ABB5), "BYE")
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF2B3742))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = CoreR.drawable.bowler),
                    contentDescription = "Bowler",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Abhilash",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = CoreR.drawable.select_wicket_type),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = "0.5-0-12-0",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(balls) { ball ->
                BallChip(ball = ball)
            }
        }
    }
}

// one Ball Round circle
@Composable
private fun BallChip(ball: BallUiModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(ball.bgColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ball.text,
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (ball.extraLabel != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = ball.extraLabel,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 11.sp
            )
        }
    }
}
