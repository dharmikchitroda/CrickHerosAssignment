package com.example.cricheroes_sample.ui.scoring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.R as CoreR

@Composable
fun KeypadBtns(modifier: Modifier = Modifier) {

    val border = Color(0xFFE5E7EB) // simple white made problem on drk mode

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        // Upper 2/3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f)
        ) {
            Column(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    ScoreButton(title = "0", modifier = Modifier.weight(1f))
                    VerticalLine(border)
                    ScoreButton(title = "1", modifier = Modifier.weight(1f))
                    VerticalLine(border)
                    ScoreButton(title = "2", modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = border, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    ScoreButton(title = "3", modifier = Modifier.weight(1f))
                    VerticalLine(border)
                    ScoreButton(title = "4", subtitle = "FOUR", modifier = Modifier.weight(1f))
                    VerticalLine(border)
                    ScoreButton(title = "6", subtitle = "SIX", modifier = Modifier.weight(1f))
                }
            }

            VerticalLine(border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                ScoreButton(
                    title = "UNDO",
                    textColor = Color(0xFF009688),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                HorizontalDivider(color = border, thickness = 1.dp)
                ScoreButton(
                    title = "5, 7",
                    fontSize = 16.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
                HorizontalDivider(color = border, thickness = 1.dp)
                ScoreButton(
                    title = "OUT",
                    textColor = Color(0xFFE53935),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }

        HorizontalDivider(color = border, thickness = 1.dp)

        // Bottom row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            ScoreButton(title = "WD", fontSize = 16.sp, modifier = Modifier.weight(1f))
            VerticalLine(border)
            ScoreButton(title = "NB", fontSize = 16.sp, modifier = Modifier.weight(1f))
            VerticalLine(border)
            ScoreButton(title = "BYE", fontSize = 16.sp, modifier = Modifier.weight(1f))
            VerticalLine(border)
            ScoreButton(title = "LB", fontSize = 16.sp, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ScoreButton(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    textColor: Color = Color(0xFF4B5563),
    fontSize: TextUnit = 20.sp,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color(0xFF009688)),
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = textColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = Color(0xFF6B7280),
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun VerticalLine(color: Color) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(color)
    )
}

