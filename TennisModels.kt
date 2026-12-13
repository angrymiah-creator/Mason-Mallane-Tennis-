package com.courtace.tennis.model

import androidx.compose.ui.graphics.Color

enum class Difficulty(
    val label: String,
    val aiSpeed: Float,
    val aiAccuracy: Float,
    val ballSpeedScale: Float
) {
    EASY("Casual", aiSpeed = 0.38f, aiAccuracy = 0.72f, ballSpeedScale = 0.85f),
    MEDIUM("Pro", aiSpeed = 0.56f, aiAccuracy = 0.86f, ballSpeedScale = 1.0f),
    HARD("Grand Slam", aiSpeed = 0.76f, aiAccuracy = 0.96f, ballSpeedScale = 1.15f)
}

enum class CourtSurface(
    val label: String,
    val outerColor: Color,
    val innerColor: Color,
    val lineColor: Color,
    val bounceDamping: Float
) {
    HARD(
        label = "Hard",
        outerColor = Color(0xFF1B4965),
        innerColor = Color(0xFF2B6CB0),
        lineColor = Color(0xFFF8FAFC),
        bounceDamping = 0.80f
    ),
    CLAY(
        label = "Clay",
        outerColor = Color(0xFF8C3B2B),
        innerColor = Color(0xFFC0563B),
        lineColor = Color(0xFFFDF8F5),
        bounceDamping = 0.72f
    ),
    GRASS(
        label = "Grass",
        outerColor = Color(0xFF1B4332),
        innerColor = Color(0xFF2D6A4F),
        lineColor = Color(0xFFF8FAFC),
        bounceDamping = 0.85f
    )
}

enum class PlayerSide {
    PLAYER,
    AI
}

enum class MatchPhase {
    MENU,
    SERVE_READY,
    RALLY,
    POINT_OVER,
    PAUSED,
    MATCH_OVER
}

data class Vec2(val x: Float, val y: Float)

data class BallState(
    val x: Float = 0.5f,
    val y: Float = 0.88f,
    val z: Float = 0.04f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val vz: Float = 0f,
    val lastHitBy: PlayerSide = PlayerSide.PLAYER,
    val bouncesOnTargetSide: Int = 0,
    val inPlay: Boolean = false,
    val trail: List<Vec2> = emptyList()
)

data class PaddlePlayer(
    val x: Float,
    val y: Float,
    val swingProgress: Float = 0f,
    val isSwinging: Boolean = false
)

data class ScoreBoard(
    val playerPoints: Int = 0,
    val aiPoints: Int = 0,
    val playerGames: Int = 0,
    val aiGames: Int = 0,
    val playerSets: Int = 0,
    val aiSets: Int = 0,
    val isTiebreak: Boolean = false,
    val servingSide: PlayerSide = PlayerSide.PLAYER,
    val bannerText: String = "",
    val winner: PlayerSide? = null
)
