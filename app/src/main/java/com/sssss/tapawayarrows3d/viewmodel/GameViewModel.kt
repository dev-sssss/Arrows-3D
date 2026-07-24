package com.sssss.tapawayarrows3d.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sssss.tapawayarrows3d.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    GAME,
    LEADERBOARD
}

data class GameState(
    val currentScreen: Screen = Screen.HOME,
    val lastCompletedLevel: Int = 0,
    val currentLevel: LevelData? = null,
    val score: Int = 0,
    val timeRemainingSeconds: Int = 0,
    val isPlaying: Boolean = false,
    val isLevelComplete: Boolean = false,
    val isGameOver: Boolean = false,
    val blocks: List<ArrowBlock> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList()
)

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState
    
    private var timerJob: Job? = null

    init {
        loadLeaderboard()
        startTimerLoop()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            delay(1000)
            while (true) {
                delay(1000)
                _gameState.update { current ->
                    if (current.currentScreen == Screen.GAME && current.isPlaying && !current.isLevelComplete && current.timeRemainingSeconds > 0) {
                        val newTime = current.timeRemainingSeconds - 1
                        current.copy(
                            timeRemainingSeconds = newTime,
                            isGameOver = newTime <= 0,
                            isPlaying = newTime > 0
                        )
                    } else current
                }
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _gameState.update { it.copy(currentScreen = screen, isPlaying = if (screen == Screen.HOME) false else it.isPlaying) }
    }

    fun startLevel(levelId: Int) {
        val level = LevelRepository.getLevel(levelId)
        _gameState.update {
            it.copy(
                currentScreen = Screen.GAME,
                currentLevel = level,
                blocks = level.blocks.map { b -> b.copy() },
                timeRemainingSeconds = level.timeLimit ?: 120,
                isPlaying = true,
                isLevelComplete = false,
                isGameOver = false,
                score = 0
            )
        }
    }

    fun startDailyChallenge() {
        val level = LevelRepository.getDailyLevel()
        _gameState.update {
            it.copy(
                currentScreen = Screen.GAME,
                currentLevel = level,
                blocks = level.blocks.map { b -> b.copy() },
                timeRemainingSeconds = level.timeLimit ?: 60,
                isPlaying = true,
                isLevelComplete = false,
                isGameOver = false,
                score = 0
            )
        }
    }

    fun onBlockTapped(blockId: String) {
        Log.d("ArrowEscape", "Tap detected on block ID: $blockId")
        val state = _gameState.value
        if (!state.isPlaying || state.isGameOver || state.isLevelComplete) {
            Log.d("ArrowEscape", "Tap ignored: Game inactive (isPlaying=${state.isPlaying}, isGameOver=${state.isGameOver})")
            return
        }

        val blocks = state.blocks
        val block = blocks.find { it.id == blockId } ?: run {
            Log.e("ArrowEscape", "Tap ignored: Block ID $blockId not found")
            return
        }
        
        if (block.isMoving) return

        if (isPathClear(block, blocks)) {
            Log.d("ArrowEscape", "Path is CLEAR for block $blockId")
            removeBlock(blockId)
        } else {
            Log.d("ArrowEscape", "Path is BLOCKED for block $blockId at ${block.position}")
        }
    }

    private fun isPathClear(block: ArrowBlock, allBlocks: List<ArrowBlock>): Boolean {
        val solidBlocks = allBlocks.filter { !it.isMoving }
        if (solidBlocks.size <= 1) {
            Log.d("ArrowEscape", "Last block special-case triggered")
            return true
        }

        val dir = block.direction
        val pos = block.position
        
        for (i in 1..10) {
            val checkPos = Vector3(pos.x + dir.x * i, pos.y + dir.y * i, pos.z + dir.z * i)
            if (solidBlocks.any { it.position == checkPos }) return false
        }
        return true
    }

    private fun removeBlock(blockId: String) {
        viewModelScope.launch {
            Log.d("ArrowEscape", "Animation START: $blockId")
            
            _gameState.update { current ->
                current.copy(blocks = current.blocks.map { 
                    if (it.id == blockId) it.copy(isMoving = true) else it 
                })
            }

            // Immediately check if that was the last one to stop timer
            if (_gameState.value.blocks.none { !it.isMoving }) {
                _gameState.update { it.copy(isPlaying = false) }
            }

            val duration = 500L
            val startTime = System.currentTimeMillis()
            
            while (System.currentTimeMillis() - startTime < duration) {
                val progress = (System.currentTimeMillis() - startTime).toFloat() / duration
                _gameState.update { current ->
                    val updated = current.blocks.map { b ->
                        if (b.id == blockId) {
                            b.copy(
                                visualX = b.position.x + b.direction.x * progress * 15f,
                                visualY = b.position.y + b.direction.y * progress * 15f,
                                visualZ = b.position.z + b.direction.z * progress * 15f
                            )
                        } else b
                    }
                    current.copy(blocks = updated)
                }
                delay(16)
            }

            _gameState.update { current ->
                val remaining = current.blocks.filter { it.id != blockId }
                val done = remaining.isEmpty()
                Log.d("ArrowEscape", "Animation END: $blockId. Remaining: ${remaining.size}, Done: $done")
                current.copy(
                    blocks = remaining,
                    score = current.score + 100,
                    isLevelComplete = done,
                    lastCompletedLevel = if (done) maxOf(current.lastCompletedLevel, current.currentLevel?.id ?: 0) else current.lastCompletedLevel
                )
            }
        }
    }

    private fun loadLeaderboard() {
        _gameState.update { it.copy(leaderboard = listOf(
            LeaderboardEntry(1, "SkyWalker_3D", 942000),
            LeaderboardEntry(2, "You", 812000, true),
            LeaderboardEntry(3, "BlockMaster", 790000)
        )) }
    }

    fun addTime(seconds: Int) {
        _gameState.update { it.copy(
            timeRemainingSeconds = it.timeRemainingSeconds + seconds,
            isGameOver = false,
            isPlaying = true
        ) }
    }

    fun togglePause() {
        _gameState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%02d:%02d", m, s)
    }
}
