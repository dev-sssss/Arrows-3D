package com.sssss.tapawayarrows3d.model

import java.util.*

object LevelRepository {

    fun getLevel(id: Int): LevelData {
        return when (id) {
            1 -> LevelData(
                1, "The Simple Cube",
                listOf(
                    ArrowBlock("1", Vector3(0, 0, 0), Direction.UP),
                    ArrowBlock("2", Vector3(1, 0, 0), Direction.RIGHT),
                    ArrowBlock("3", Vector3(0, 1, 0), Direction.LEFT),
                    ArrowBlock("4", Vector3(1, 1, 0), Direction.DOWN)
                )
            )
            2 -> LevelData(
                2, "Triple Threat",
                listOf(
                    ArrowBlock("1", Vector3(0, 0, 0), Direction.BACKWARD),
                    ArrowBlock("2", Vector3(0, 1, 0), Direction.FORWARD),
                    ArrowBlock("3", Vector3(1, 0, 0), Direction.RIGHT),
                    ArrowBlock("4", Vector3(1, 1, 0), Direction.LEFT),
                    ArrowBlock("5", Vector3(0, 0, 1), Direction.UP),
                    ArrowBlock("6", Vector3(1, 1, 1), Direction.DOWN)
                ),
                timeLimit = 60
            )
            else -> generateProceduralLevel(id)
        }
    }

    private fun generateProceduralLevel(id: Int): LevelData {
        val blocks = mutableListOf<ArrowBlock>()
        val size = if (id < 10) 2 else 3
        var count = 0
        for (x in 0 until size) {
            for (y in 0 until size) {
                for (z in 0 until size) {
                    val dir = Direction.values().random()
                    blocks.add(ArrowBlock(count++.toString(), Vector3(x, y, z), dir))
                }
            }
        }
        return LevelData(id, "Level $id", blocks)
    }

    fun getDailyLevel(): LevelData {
        val calendar = Calendar.getInstance()
        val seed = calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
        val random = Random(seed.toLong())
        
        val blocks = mutableListOf<ArrowBlock>()
        for (i in 0 until 12) {
            val pos = Vector3(random.nextInt(3), random.nextInt(3), random.nextInt(3))
            if (blocks.none { it.position == pos }) {
                blocks.add(ArrowBlock(i.toString(), pos, Direction.values()[random.nextInt(6)]))
            }
        }
        return LevelData(0, "Daily Challenge", blocks, timeLimit = 45)
    }
}
