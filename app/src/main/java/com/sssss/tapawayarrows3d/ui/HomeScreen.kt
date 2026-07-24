package com.sssss.tapawayarrows3d.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sssss.tapawayarrows3d.theme.*
import com.sssss.tapawayarrows3d.viewmodel.GameViewModel

@Composable
fun HomeScreen(
    viewModel: GameViewModel,
    onStartGame: () -> Unit,
    onPlayDaily: () -> Unit,
    onViewLeaderboard: () -> Unit
) {
    val state by viewModel.gameState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "ARROW ESCAPE 3D",
            fontSize = 42.sp,
            fontWeight = FontWeight.Black,
            color = White,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(64.dp))

        // Last Level Button
        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CONTINUE", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("LEVEL ${state.lastCompletedLevel + 1}", fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Daily Puzzle Button
        Button(
            onClick = onPlayDaily,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(
                    brush = Brush.linearGradient(listOf(Purple700, Indigo600)),
                    shape = RoundedCornerShape(24.dp)
                ),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("DAILY CHALLENGE", fontSize = 20.sp, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Leaderboard Button
        OutlinedButton(
            onClick = onViewLeaderboard,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            border = BorderStroke(2.dp, Amber400),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber400)
        ) {
            Text("🏆 VIEW LEADERBOARD", fontWeight = FontWeight.Bold)
        }
    }
}
