package com.sssss.tapawayarrows3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sssss.tapawayarrows3d.theme.*
import com.sssss.tapawayarrows3d.viewmodel.GameViewModel

@Composable
fun LeaderboardScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.gameState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LEADERBOARD",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = White
            )
            IconButton(onClick = onBack) {
                Text("✕", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.leaderboard) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (entry.isLocalPlayer) Indigo900 else Slate800,
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            2.dp,
                            if (entry.isLocalPlayer) Yellow400 else Slate700,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "#${entry.rank}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber400
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = entry.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = White
                        )
                    }
                    Text(
                        text = "%,d".format(entry.score),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Indigo400
                    )
                }
            }
        }
    }
}
