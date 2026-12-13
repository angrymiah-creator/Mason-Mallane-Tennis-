package com.courtace.tennis.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.courtace.tennis.engine.TennisGameEngine
import com.courtace.tennis.model.BallState
import com.courtace.tennis.model.CourtSurface
import com.courtace.tennis.model.PaddlePlayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CourtCanvas(
    surface: CourtSurface,
    player: PaddlePlayer,
    ai: PaddlePlayer,
    ball: BallState,
    onMovePlayer: (Float, Float) -> Unit,
    onSwipe: (Float, Float) -> Unit,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTap() }
                )
            }
            .pointerInput(Unit) {
                var accumDx = 0f
                var accumDy = 0f
                detectDragGestures(
                    onDragStart = { offset ->
                        accumDx = 0f
                        accumDy = 0f
                        onMovePlayer(offset.x / size.width, offset.y / size.height)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumDx += dragAmount.x / size.width
                        accumDy += dragAmount.y / size.height
                        onMovePlayer(change.position.x / size.width, change.position.y / size.height)
                    },
                    onDragEnd = {
                        onSwipe(accumDx, accumDy)
                    }
                )
            }
    ) {
        drawCourt(surface)
        drawNet()
        drawPlayer(ai, isBottom = false)
        drawPlayer(player, isBottom = true)
        drawBall(ball)
    }
}

private fun DrawScope.drawCourt(surface: CourtSurface) {
    val w = size.width
    val h = size.height

    // Outer apron
    drawRect(color = surface.outerColor, size = size)

    val left = w * TennisGameEngine.LEFT_LINE
    val right = w * TennisGameEngine.RIGHT_LINE
    val top = h * TennisGameEngine.TOP_BASELINE
    val bottom = h * TennisGameEngine.BOTTOM_BASELINE
    val courtW = right - left
    val courtH = bottom - top

    // Inner playable court
    drawRect(
        color = surface.innerColor,
        topLeft = Offset(left, top),
        size = Size(courtW, courtH)
    )

    val lineStroke = (w * 0.008f).coerceAtLeast(3f)
    val lineColor = surface.lineColor

    // Outer boundary
    drawRect(
        color = lineColor,
        topLeft = Offset(left, top),
        size = Size(courtW, courtH),
        style = Stroke(width = lineStroke)
    )

    // Singles sidelines
    val singlesInset = courtW * 0.10f
    drawLine(
        color = lineColor,
        start = Offset(left + singlesInset, top),
        end = Offset(left + singlesInset, bottom),
        strokeWidth = lineStroke * 0.85f
    )
    drawLine(
        color = lineColor,
        start = Offset(right - singlesInset, top),
        end = Offset(right - singlesInset, bottom),
        strokeWidth = lineStroke * 0.85f
    )

    // Service lines
    val topServiceY = h * 0.28f
    val bottomServiceY = h * 0.72f
    drawLine(
        color = lineColor,
        start = Offset(left + singlesInset, topServiceY),
        end = Offset(right - singlesInset, topServiceY),
        strokeWidth = lineStroke * 0.85f
    )
    drawLine(
        color = lineColor,
        start = Offset(left + singlesInset, bottomServiceY),
        end = Offset(right - singlesInset, bottomServiceY),
        strokeWidth = lineStroke * 0.85f
    )

    // Center service line
    val centerX = w * 0.5f
    drawLine(
        color = lineColor,
        start = Offset(centerX, topServiceY),
        end = Offset(centerX, bottomServiceY),
        strokeWidth = lineStroke * 0.85f
    )

    // Center marks on baselines
    drawLine(
        color = lineColor,
        start = Offset(centerX, top),
        end = Offset(centerX, top + h * 0.018f),
        strokeWidth = lineStroke
    )
    drawLine(
        color = lineColor,
        start = Offset(centerX, bottom - h * 0.018f),
        end = Offset(centerX, bottom),
        strokeWidth = lineStroke
    )
}

private fun DrawScope.drawNet() {
    val w = size.width
    val h = size.height
    val netY = h * TennisGameEngine.NET_Y
    val netLeft = w * (TennisGameEngine.LEFT_LINE - 0.03f)
    val netRight = w * (TennisGameEngine.RIGHT_LINE + 0.03f)

    // Net shadow
    drawLine(
        color = Color.Black.copy(alpha = 0.22f),
        start = Offset(netLeft, netY + 8f),
        end = Offset(netRight, netY + 8f),
        strokeWidth = 10f
    )

    // Net mesh dashed line
    drawLine(
        color = Color.White.copy(alpha = 0.65f),
        start = Offset(netLeft, netY),
        end = Offset(netRight, netY),
        strokeWidth = 6f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
    )

    // Top net tape
    drawLine(
        color = Color(0xFFF8FAFC),
        start = Offset(netLeft, netY - 3f),
        end = Offset(netRight, netY - 3f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    // Net posts
    drawCircle(color = Color(0xFF1E293B), radius = 7f, center = Offset(netLeft, netY))
    drawCircle(color = Color(0xFF1E293B), radius = 7f, center = Offset(netRight, netY))
}

private fun DrawScope.drawPlayer(p: PaddlePlayer, isBottom: Boolean) {
    val px = size.width * p.x
    val py = size.height * p.y
    val bodyRadius = size.width * 0.032f

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(px - bodyRadius * 1.1f, py + bodyRadius * 0.35f),
        size = Size(bodyRadius * 2.2f, bodyRadius * 0.9f)
    )

    // Racket swing arc
    val baseAngle = if (isBottom) -Math.PI / 2 else Math.PI / 2
    val swingOffset = if (p.isSwinging) {
        (p.swingProgress * 1.1f - 0.55f) * (if (isBottom) 1f else -1f)
    } else {
        0.35f * (if (isBottom) 1f else -1f)
    }
    val angle = baseAngle + swingOffset
    val racketDist = bodyRadius * 1.65f
    val rx = px + (cos(angle) * racketDist).toFloat()
    val ry = py + (sin(angle) * racketDist).toFloat()

    // Racket handle
    drawLine(
        color = Color(0xFF334155),
        start = Offset(px, py),
        end = Offset(rx, ry),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    // Racket head
    drawCircle(
        color = if (isBottom) Color(0xFF38BDF8) else Color(0xFFF43F5E),
        radius = bodyRadius * 0.72f,
        center = Offset(rx, ry),
        style = Stroke(width = 4.5f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = bodyRadius * 0.65f,
        center = Offset(rx, ry)
    )

    // Player shoulders / torso
    val shirtColor = if (isBottom) Color(0xFF0EA5E9) else Color(0xFFE11D48)
    drawCircle(
        color = shirtColor,
        radius = bodyRadius,
        center = Offset(px, py)
    )
    drawCircle(
        color = Color.White,
        radius = bodyRadius,
        center = Offset(px, py),
        style = Stroke(width = 3f)
    )
    // Head
    drawCircle(
        color = Color(0xFFFDE68A),
        radius = bodyRadius * 0.52f,
        center = Offset(px, py)
    )
}

private fun DrawScope.drawBall(ball: BallState) {
    val w = size.width
    val h = size.height

    // Motion trail
    ball.trail.forEachIndexed { index, pt ->
        val alpha = ((index + 1).toFloat() / (ball.trail.size + 1)) * 0.35f
        drawCircle(
            color = Color(0xFFD9F99D).copy(alpha = alpha),
            radius = (w * 0.014f) * ((index + 1).toFloat() / ball.trail.size),
            center = Offset(w * pt.x, h * pt.y)
        )
    }

    val bx = w * ball.x
    val by = h * ball.y
    val zOffset = ball.z * h * 0.42f
    val ballRadius = (w * 0.017f) * (1f + ball.z * 1.4f)

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = (0.30f - ball.z * 0.8f).coerceIn(0.08f, 0.30f)),
        topLeft = Offset(bx - ballRadius * 0.9f, by - ballRadius * 0.4f),
        size = Size(ballRadius * 1.8f, ballRadius * 0.9f)
    )

    // Ball body
    val ballCenter = Offset(bx, by - zOffset)
    drawCircle(
        color = Color(0xFFBEF264),
        radius = ballRadius,
        center = ballCenter
    )
    drawCircle(
        color = Color(0xFF3F6212),
        radius = ballRadius,
        center = ballCenter,
        style = Stroke(width = 1.8f)
    )
}
