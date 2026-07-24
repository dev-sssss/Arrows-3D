package com.sssss.tapawayarrows3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.android.gms.ads.MobileAds
import com.sssss.tapawayarrows3d.ads.AdManager
import com.sssss.tapawayarrows3d.theme.ArrowEscapeTheme
import com.sssss.tapawayarrows3d.ui.GameScreen
import com.sssss.tapawayarrows3d.ui.HomeScreen
import com.sssss.tapawayarrows3d.ui.LeaderboardScreen
import com.sssss.tapawayarrows3d.viewmodel.GameViewModel
import com.sssss.tapawayarrows3d.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()
    private lateinit var adManager: AdManager
    private var lastInterstitialTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        MobileAds.initialize(this) {}
        
        adManager = AdManager(this)
        adManager.loadInterstitial()
        adManager.loadRewarded()

        setContent {
            ArrowEscapeTheme {
                val state by viewModel.gameState.collectAsState()
                
                BackHandler(enabled = state.currentScreen != Screen.HOME) {
                    viewModel.navigateTo(Screen.HOME)
                }

                when (state.currentScreen) {
                    Screen.HOME -> {
                        HomeScreen(
                            viewModel = viewModel,
                            onStartGame = {
                                viewModel.startLevel(state.lastCompletedLevel + 1)
                            },
                            onPlayDaily = {
                                viewModel.startDailyChallenge()
                            },
                            onViewLeaderboard = {
                                viewModel.navigateTo(Screen.LEADERBOARD)
                            }
                        )
                    }
                    Screen.GAME -> {
                        GameScreen(
                            viewModel = viewModel,
                            onWatchAdClicked = {
                                viewModel.togglePause()
                                adManager.showRewarded(
                                    activity = this,
                                    onRewarded = { seconds ->
                                        viewModel.addTime(seconds)
                                    },
                                    onAdDismissed = {
                                        viewModel.togglePause()
                                    }
                                )
                            },
                            onNextLevelClicked = {
                                showInterstitialIfCooledDown {
                                    val nextLevel = (viewModel.gameState.value.currentLevel?.id ?: 0) + 1
                                    viewModel.startLevel(nextLevel)
                                }
                            }
                        )
                    }
                    Screen.LEADERBOARD -> {
                        LeaderboardScreen(
                            viewModel = viewModel,
                            onBack = {
                                viewModel.navigateTo(Screen.HOME)
                            }
                        )
                    }
                }
            }
        }
    }

    private fun showInterstitialIfCooledDown(onComplete: () -> Unit) {
        val now = System.currentTimeMillis()
        if (now - lastInterstitialTime > 60000) { // 1 minute cooldown
            viewModel.togglePause()
            adManager.showInterstitial(this) {
                lastInterstitialTime = now
                viewModel.togglePause()
                onComplete()
            }
        } else {
            onComplete()
        }
    }
}
