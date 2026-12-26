package com.example.cricheroes_sample.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cricheroes_sample.ui.theme.CricGreen
import com.example.cricheroes_sample.ui.theme.CricTextDark


@Composable
fun LoadinOverlay() {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        CircularProgressIndicator(
            color = CricGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Loading matches...",
            fontSize = 14.sp,
            color = CricTextDark
        )
    }
}
