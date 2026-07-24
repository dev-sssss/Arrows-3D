package com.sssss.tapawayarrows3d.model

import io.github.sceneview.math.Rotation

enum class Direction(val x: Int, val y: Int, val z: Int, val rotation: Rotation) {
    UP(0, 1, 0, Rotation(0f, 0f, 0f)),
    DOWN(0, -1, 0, Rotation(180f, 0f, 0f)),
    LEFT(-1, 0, 0, Rotation(0f, 0f, 90f)),
    RIGHT(1, 0, 0, Rotation(0f, 0f, -90f)),
    FORWARD(0, 0, 1, Rotation(90f, 0f, 0f)),
    BACKWARD(0, 0, -1, Rotation(-90f, 0f, 0f))
}

data class Vector3(val x: Int, val y: Int, val z: Int)

data class ArrowBlock(
    val id: String,
    val position: Vector3,
    val direction: Direction,
    var isMoving: Boolean = false,
    var visualX: Float = position.x.toFloat(),
    var visualY: Float = position.y.toFloat(),
    var visualZ: Float = position.z.toFloat()
)

data class LevelData(
    val id: Int,
    val name: String,
    val blocks: List<ArrowBlock>,
    val timeLimit: Int? = null
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val score: Int,
    val isLocalPlayer: Boolean = false
)
