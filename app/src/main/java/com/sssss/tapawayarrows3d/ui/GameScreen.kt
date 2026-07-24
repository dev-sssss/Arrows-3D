package com.sssss.tapawayarrows3d.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sssss.tapawayarrows3d.theme.*
import com.sssss.tapawayarrows3d.viewmodel.GameViewModel

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onWatchAdClicked: () -> Unit,
    onNextLevelClicked: () -> Unit
) {
    val state by viewModel.gameState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(Slate900)) {
        // 3D Gameplay is the base layer
        ThreeDGameBoard(
            blocks = state.blocks,
            onBlockTapped = { viewModel.onBlockTapped(it) },
            modifier = Modifier.fillMaxSize()
        )

        // UI Layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LevelBadge(level = state.currentLevel?.id ?: 0)
                    CurrencyBadge(score = state.score)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeBadge(time = viewModel.formatTime(state.timeRemainingSeconds))
                    PauseButton(onClick = { viewModel.togglePause() })
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Left side: Leaderboard and Daily
                Column(
                    modifier = Modifier.width(140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LeaderboardPanel(entries = state.leaderboard.take(3))
                    DailyPuzzlePanel(onClick = { viewModel.startDailyChallenge() })
                }

                // Right side: Ad button
                WatchAdButton(onClick = onWatchAdClicked)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            BannerAdView()
        }

        // State Overlays
        if (state.isLevelComplete) {
            LevelCompleteOverlay(onNextLevel = onNextLevelClicked)
        } else if (state.isGameOver && state.currentLevel != null) {
            GameOverOverlay(onWatchAd = onWatchAdClicked)
        }
    }
}

@Composable
fun LevelCompleteOverlay(onNextLevel: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.background(Slate800, RoundedCornerShape(32.dp)).padding(32.dp)
        ) {
            Text("LEVEL CLEAR!", color = Emerald400, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onNextLevel,
                modifier = Modifier.height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500)
            ) {
                Text("NEXT LEVEL", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GameOverOverlay(onWatchAd: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.background(Slate800, RoundedCornerShape(32.dp)).padding(32.dp)
        ) {
            Text("OUT OF TIME!", color = Rose400, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onWatchAd,
                modifier = Modifier.height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amber500)
            ) {
                Text("WATCH AD FOR +30s", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LevelBadge(level: Int) {
    Row(
        modifier = Modifier
            .background(Indigo600, RoundedCornerShape(12.dp))
            .border(width = 2.dp, color = Indigo800, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("LVL $level", fontSize = 16.sp, fontWeight = FontWeight.Black, color = White)
    }
}

@Composable
fun CurrencyBadge(score: Int) {
    Row(
        modifier = Modifier
            .background(Emerald500, RoundedCornerShape(12.dp))
            .border(width = 2.dp, color = Emerald700, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(16.dp).background(Yellow400, CircleShape).border(1.dp, White, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(score.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = White)
    }
}

@Composable
fun TimeBadge(time: String) {
    Row(
        modifier = Modifier
            .background(Rose500, RoundedCornerShape(12.dp))
            .border(width = 2.dp, color = Rose800, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(time, fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = White)
    }
}

@Composable
fun PauseButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Slate700, RoundedCornerShape(12.dp))
            .border(width = 2.dp, color = Slate900, shape = RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Text("II", fontSize = 16.sp, fontWeight = FontWeight.Black, color = White)
    }
}

@Composable
fun LeaderboardPanel(entries: List<com.sssss.tapawayarrows3d.model.LeaderboardEntry>) {
    Column(
        modifier = Modifier
            .background(Slate800.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        entries.forEach { entry ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${entry.rank}", fontSize = 8.sp, color = Amber400)
                Spacer(modifier = Modifier.width(4.dp))
                Text(entry.name, fontSize = 8.sp, color = White, maxLines = 1)
            }
        }
    }
}

@Composable
fun DailyPuzzlePanel(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(32.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text("DAILY PUZZLE", fontSize = 10.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun WatchAdButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(100.dp).height(60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Amber400, contentColor = Amber950),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("AD", fontSize = 10.sp)
            Text("+30s", fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}
