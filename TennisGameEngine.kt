package com.courtace.tennis.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.courtace.tennis.model.BallState
import com.courtace.tennis.model.CourtSurface
import com.courtace.tennis.model.Difficulty
import com.courtace.tennis.model.MatchPhase
import com.courtace.tennis.model.PaddlePlayer
import com.courtace.tennis.model.PlayerSide
import com.courtace.tennis.model.ScoreBoard
import com.courtace.tennis.model.Vec2
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

class TennisGameEngine(
    private val soundEffects: SoundEffects
) {
    companion object {
        const val LEFT_LINE = 0.14f
        const val RIGHT_LINE = 0.86f
        const val TOP_BASELINE = 0.09f
        const val BOTTOM_BASELINE = 0.91f
        const val NET_Y = 0.50f
        const val NET_HEIGHT = 0.048f
        const val GRAVITY = 0.92f
        const val HIT_RADIUS_X = 0.085f
        const val HIT_RADIUS_Y = 0.068f
    }

    var phase by mutableStateOf(MatchPhase.MENU)
        private set

    var difficulty by mutableStateOf(Difficulty.MEDIUM)
    var surface by mutableStateOf(CourtSurface.HARD)
    var isMuted by mutableStateOf(false)
        private set

    var score by mutableStateOf(ScoreBoard())
        private set

    var ball by mutableStateOf(BallState())
        private set

    var player by mutableStateOf(PaddlePlayer(x = 0.5f, y = 0.88f))
        private set

    var ai by mutableStateOf(PaddlePlayer(x = 0.5f, y = 0.12f))
        private set

    var lastHapticTrigger by mutableStateOf(0)
        private set

    private var pointPauseTimer = 0f
    private var aiServeTimer = 0f
    private var playerTargetX = 0.5f
    private var playerTargetY = 0.88f
    private var pendingSwipeVx = 0f
    private var pendingSwipeBoost = 1f

    fun toggleMute() {
        isMuted = !isMuted
        soundEffects.isMuted = isMuted
    }

    fun startNewMatch(selectedDifficulty: Difficulty, selectedSurface: CourtSurface) {
        difficulty = selectedDifficulty
        surface = selectedSurface
        score = ScoreBoard()
        prepareServe()
    }

    fun pauseGame() {
        if (phase == MatchPhase.RALLY || phase == MatchPhase.SERVE_READY) {
            phase = MatchPhase.PAUSED
        }
    }

    fun resumeGame() {
        if (phase == MatchPhase.PAUSED) {
            phase = if (ball.inPlay) MatchPhase.RALLY else MatchPhase.SERVE_READY
        }
    }

    fun returnToMenu() {
        phase = MatchPhase.MENU
    }

    fun movePlayerTo(normX: Float, normY: Float) {
        playerTargetX = normX.coerceIn(0.08f, 0.92f)
        playerTargetY = normY.coerceIn(NET_Y + 0.08f, 0.95f)
    }

    fun onPlayerSwipe(dxNorm: Float, dyNorm: Float) {
        if (phase == MatchPhase.SERVE_READY && score.servingSide == PlayerSide.PLAYER) {
            launchPlayerServe(dxNorm)
            return
        }
        if (phase == MatchPhase.RALLY && dyNorm < -0.01f) {
            pendingSwipeVx = (dxNorm * 2.2f).coerceIn(-0.45f, 0.45f)
            pendingSwipeBoost = (1f + abs(dyNorm) * 2.0f).coerceIn(1f, 1.28f)
            player = player.copy(isSwinging = true, swingProgress = 1f)
        }
    }

    fun onPlayerTap() {
        if (phase == MatchPhase.SERVE_READY && score.servingSide == PlayerSide.PLAYER) {
            launchPlayerServe(0f)
        }
    }

    private fun prepareServe() {
        val server = score.servingSide
        val serveRight = (score.playerPoints + score.aiPoints) % 2 == 0
        val playerServeX = if (serveRight) 0.64f else 0.36f
        val aiServeX = if (serveRight) 0.36f else 0.64f

        playerTargetX = if (server == PlayerSide.PLAYER) playerServeX else 0.5f
        playerTargetY = 0.89f
        player = PaddlePlayer(x = playerTargetX, y = playerTargetY)
        ai = PaddlePlayer(x = if (server == PlayerSide.AI) aiServeX else 0.5f, y = 0.11f)

        ball = if (server == PlayerSide.PLAYER) {
            BallState(x = player.x + 0.02f, y = player.y - 0.03f, z = 0.06f, inPlay = false)
        } else {
            BallState(x = ai.x - 0.02f, y = ai.y + 0.03f, z = 0.06f, inPlay = false)
        }
        aiServeTimer = 0.75f
        pendingSwipeVx = 0f
        pendingSwipeBoost = 1f
        phase = MatchPhase.SERVE_READY
    }

    private fun launchPlayerServe(aimDx: Float) {
        val targetX = if (player.x > 0.5f) 0.32f else 0.68f
        val aimOffset = (aimDx * 0.4f).coerceIn(-0.14f, 0.14f)
        val dx = (targetX + aimOffset) - player.x
        val speed = 0.78f * difficulty.ballSpeedScale
        ball = BallState(
            x = player.x,
            y = player.y - 0.03f,
            z = 0.09f,
            vx = dx * 0.95f,
            vy = -speed,
            vz = 0.24f,
            lastHitBy = PlayerSide.PLAYER,
            bouncesOnTargetSide = 0,
            inPlay = true
        )
        player = player.copy(isSwinging = true, swingProgress = 1f)
        soundEffects.playHit(1.25f)
        lastHapticTrigger++
        phase = MatchPhase.RALLY
    }

    private fun launchAiServe() {
        val targetX = if (ai.x < 0.5f) 0.66f else 0.34f
        val jitter = Random.nextFloat() * 0.10f - 0.05f
        val dx = (targetX + jitter) - ai.x
        val speed = 0.72f * difficulty.ballSpeedScale
        ball = BallState(
            x = ai.x,
            y = ai.y + 0.03f,
            z = 0.09f,
            vx = dx * 0.95f,
            vy = speed,
            vz = 0.24f,
            lastHitBy = PlayerSide.AI,
            bouncesOnTargetSide = 0,
            inPlay = true
        )
        ai = ai.copy(isSwinging = true, swingProgress = 1f)
        soundEffects.playHit(1.1f)
        phase = MatchPhase.RALLY
    }

    fun step(dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0f, 0.033f)
        if (dt <= 0f) return

        when (phase) {
            MatchPhase.MENU, MatchPhase.PAUSED, MatchPhase.MATCH_OVER -> return
            MatchPhase.POINT_OVER -> {
                pointPauseTimer -= dt
                if (pointPauseTimer <= 0f) {
                    if (score.winner != null) {
                        phase = MatchPhase.MATCH_OVER
                    } else {
                        prepareServe()
                    }
                }
                return
            }
            MatchPhase.SERVE_READY -> {
                updatePlayerMovement(dt)
                if (score.servingSide == PlayerSide.PLAYER) {
                    ball = ball.copy(x = player.x + 0.02f, y = player.y - 0.03f)
                } else {
                    aiServeTimer -= dt
                    if (aiServeTimer <= 0f) {
                        launchAiServe()
                    }
                }
                return
            }
            MatchPhase.RALLY -> {
                updatePlayerMovement(dt)
                updateAiMovement(dt)
                updateBallPhysics(dt)
            }
        }
    }

    private fun updatePlayerMovement(dt: Float) {
        val lerpFactor = (dt * 14f).coerceIn(0f, 1f)
        val newX = player.x + (playerTargetX - player.x) * lerpFactor
        val newY = player.y + (playerTargetY - player.y) * lerpFactor
        val swing = (player.swingProgress - dt * 5f).coerceAtLeast(0f)
        player = player.copy(
            x = newX,
            y = newY,
            swingProgress = swing,
            isSwinging = swing > 0f
        )
    }

    private fun updateAiMovement(dt: Float) {
        val targetX = if (ball.vy < 0f) {
            val timeToAi = ((ai.y - ball.y) / ball.vy).coerceIn(0f, 1.5f)
            (ball.x + ball.vx * timeToAi).coerceIn(LEFT_LINE - 0.02f, RIGHT_LINE + 0.02f)
        } else {
            0.5f
        }
        val diff = targetX - ai.x
        val maxStep = difficulty.aiSpeed * dt
        val stepX = diff.coerceIn(-maxStep, maxStep)
        val swing = (ai.swingProgress - dt * 5f).coerceAtLeast(0f)
        ai = ai.copy(
            x = (ai.x + stepX).coerceIn(0.10f, 0.90f),
            swingProgress = swing,
            isSwinging = swing > 0f
        )
    }

    private fun updateBallPhysics(dt: Float) {
        val prevY = ball.y
        val nextX = ball.x + ball.vx * dt
        val nextY = ball.y + ball.vy * dt
        var nextVz = ball.vz - GRAVITY * dt
        var nextZ = ball.z + nextVz * dt
        var bounces = ball.bouncesOnTargetSide

        val updatedTrail = (ball.trail + Vec2(ball.x, ball.y)).takeLast(10)

        // Net collision check
        val crossedNet = (prevY < NET_Y && nextY >= NET_Y) || (prevY > NET_Y && nextY <= NET_Y)
        if (crossedNet && nextZ < NET_HEIGHT) {
            soundEffects.playFault()
            val winner = if (ball.lastHitBy == PlayerSide.PLAYER) PlayerSide.AI else PlayerSide.PLAYER
            finishPoint(winner, "Net")
            return
        }

        // Ground bounce check
        if (nextZ <= 0f) {
            nextZ = 0f
            nextVz = abs(nextVz) * surface.bounceDamping
            if (nextVz < 0.08f) nextVz = 0.08f
            soundEffects.playBounce()

            // First bounce determines in/out
            if (bounces == 0) {
                val onOpponentSide = if (ball.lastHitBy == PlayerSide.PLAYER) {
                    nextY in TOP_BASELINE..NET_Y
                } else {
                    nextY in NET_Y..BOTTOM_BASELINE
                }
                val insideWidth = nextX in LEFT_LINE..RIGHT_LINE

                if (!onOpponentSide || !insideWidth) {
                    soundEffects.playFault()
                    val winner = if (ball.lastHitBy == PlayerSide.PLAYER) PlayerSide.AI else PlayerSide.PLAYER
                    finishPoint(winner, "Out")
                    return
                }
                bounces = 1
            } else {
                // Second bounce -> point over!
                val winner = ball.lastHitBy
                finishPoint(winner, "Winner")
                return
            }
        }

        ball = ball.copy(
            x = nextX,
            y = nextY,
            z = nextZ,
            vz = nextVz,
            bouncesOnTargetSide = bounces,
            trail = updatedTrail
        )

        // Check if ball went far past baseline without bouncing inside
        if (nextY < -0.05f || nextY > 1.05f) {
            if (bounces == 0) {
                soundEffects.playFault()
                val winner = if (ball.lastHitBy == PlayerSide.PLAYER) PlayerSide.AI else PlayerSide.PLAYER
                finishPoint(winner, "Out")
            } else {
                finishPoint(ball.lastHitBy, "Ace / Winner")
            }
            return
        }

        // Player hit detection
        if (ball.vy > 0f && ball.lastHitBy == PlayerSide.AI) {
            val dx = abs(ball.x - player.x)
            val dy = abs(ball.y - player.y)
            if (dx <= HIT_RADIUS_X && dy <= HIT_RADIUS_Y && ball.z <= 0.22f) {
                hitByPlayer()
                return
            }
        }

        // AI hit detection
        if (ball.vy < 0f && ball.lastHitBy == PlayerSide.PLAYER) {
            val dx = abs(ball.x - ai.x)
            val dy = abs(ball.y - ai.y)
            if (dx <= HIT_RADIUS_X && dy <= HIT_RADIUS_Y && ball.z <= 0.22f) {
                hitByAi()
            }
        }
    }

    private fun hitByPlayer() {
        val offCenter = (ball.x - player.x) / HIT_RADIUS_X
        val baseAngleVx = offCenter * 0.34f + pendingSwipeVx * 0.5f
        val speed = (0.74f + abs(offCenter) * 0.08f) * pendingSwipeBoost * difficulty.ballSpeedScale

        ball = ball.copy(
            vx = baseAngleVx.coerceIn(-0.48f, 0.48f),
            vy = -speed,
            vz = 0.32f,
            lastHitBy = PlayerSide.PLAYER,
            bouncesOnTargetSide = 0
        )
        player = player.copy(isSwinging = true, swingProgress = 1f)
        pendingSwipeVx = 0f
        pendingSwipeBoost = 1f
        soundEffects.playHit(1.0f)
        lastHapticTrigger++
    }

    private fun hitByAi() {
        val targetX = if (player.x > 0.5f) {
            0.22f + Random.nextFloat() * 0.16f
        } else {
            0.62f + Random.nextFloat() * 0.16f
        }
        val errorMargin = (1f - difficulty.aiAccuracy) * (Random.nextFloat() * 0.30f - 0.15f)
        val aimX = targetX + errorMargin
        val dx = aimX - ai.x
        val speed = (0.68f + Random.nextFloat() * 0.12f) * difficulty.ballSpeedScale

        ball = ball.copy(
            vx = (dx * 0.95f).coerceIn(-0.44f, 0.44f),
            vy = speed,
            vz = 0.32f,
            lastHitBy = PlayerSide.AI,
            bouncesOnTargetSide = 0
        )
        ai = ai.copy(isSwinging = true, swingProgress = 1f)
        soundEffects.playHit(0.95f)
    }

    private fun finishPoint(winner: PlayerSide, reason: String) {
        ball = ball.copy(inPlay = false)
        score = TennisScoreEngine.awardPoint(score, winner, reason)
        soundEffects.playPointChime(winner == PlayerSide.PLAYER)
        pointPauseTimer = 1.25f
        phase = MatchPhase.POINT_OVER
    }

    fun distToBall(): Float = hypot(ball.x - player.x, ball.y - player.y)
}
