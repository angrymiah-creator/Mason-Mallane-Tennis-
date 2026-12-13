package com.courtace.tennis.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.courtace.tennis.engine.TennisGameEngine
import com.courtace.tennis.engine.TennisScoreEngine
import com.courtace.tennis.model.CourtSurface
import com.courtace.tennis.model.Difficulty
import com.courtace.tennis.model.MatchPhase
import com.courtace.tennis.model.PlayerSide
import com.courtace.tennis.model.ScoreBoard

@Composable
fun TennisApp(engine: TennisGameEngine) {
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(engine.lastHapticTrigger) {
        if (engine.lastHapticTrigger > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    LaunchedEffect(engine.phase) {
        if (engine.phase == MatchPhase.MENU || engine.phase == MatchPhase.PAUSED || engine.phase == MatchPhase.MATCH_OVER) {
            return@LaunchedEffect
        }
        var lastTime = 0L
        while (true) {
            withFrameNanos { frameTime ->
                if (lastTime != 0L) {
                    val dt = (frameTime - lastTime) / 1_000_000_000f
                    engine.step(dt)
                }
                lastTime = frameTime
            }
        }
    }

    when (engine.phase) {
        MatchPhase.MENU -> MainMenuScreen(
            initialDifficulty = engine.difficulty,
            initialSurface = engine.surface,
            isMuted = engine.isMuted,
            onToggleMute = { engine.toggleMute() },
            onStartMatch = { diff, surf -> engine.startNewMatch(diff, surf) }
        )
        else -> MatchScreen(engine = engine)
    }
}

@Composable
private fun MainMenuScreen(
    initialDifficulty: Difficulty,
    initialSurface: CourtSurface,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onStartMatch: (Difficulty, CourtSurface) -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(initialDifficulty) }
    var selectedSurface by remember { mutableStateOf(initialSurface) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A5F))
                )
            )
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Toggle Sound",
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFBEF264)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsTennis,
                    contentDescription = null,
                    tint = Color(0xFF1E293B),
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "MASON MALLANE\nTENNIS",
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Drag to move • Swipe up to smash",
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            SectionLabel("DIFFICULTY")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Difficulty.entries.forEach { diff ->
                    SelectorChip(
                        label = diff.label,
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = diff },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionLabel("COURT SURFACE")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CourtSurface.entries.forEach { surf ->
                    SelectorChip(
                        label = surf.label,
                        selected = selectedSurface == surf,
                        accentColor = surf.innerColor,
                        onClick = { selectedSurface = surf },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = { onStartMatch(selectedDifficulty, selectedSurface) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFBEF264),
                    contentColor = Color(0xFF0F172A)
                )
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PLAY MATCH",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color(0xFF94A3B8),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SelectorChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF38BDF8)
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color(0xFFBEF264) else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) accentColor.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun MatchScreen(engine: TennisGameEngine) {
    Box(modifier = Modifier.fillMaxSize()) {
        CourtCanvas(
            surface = engine.surface,
            player = engine.player,
            ai = engine.ai,
            ball = engine.ball,
            onMovePlayer = { x, y -> engine.movePlayerTo(x, y) },
            onSwipe = { dx, dy -> engine.onPlayerSwipe(dx, dy) },
            onTap = { engine.onPlayerTap() }
        )

        ScoreboardHud(
            score = engine.score,
            isMuted = engine.isMuted,
            onPause = { engine.pauseGame() },
            onToggleMute = { engine.toggleMute() },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )

        if (engine.phase == MatchPhase.SERVE_READY && engine.score.servingSide == PlayerSide.PLAYER) {
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 110.dp)
            ) {
                Text(
                    text = "Tap or Swipe Up to Serve",
                    color = Color(0xFFBEF264),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = engine.phase == MatchPhase.POINT_OVER && engine.score.bannerText.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = Color(0xFF0F172A).copy(alpha = 0.88f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = engine.score.bannerText,
                    color = Color(0xFFBEF264),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }

        if (engine.phase == MatchPhase.PAUSED) {
            OverlayDialog(
                title = "Match Paused",
                subtitle = "Best of 3 Sets • ${engine.difficulty.label}",
                primaryLabel = "Resume",
                onPrimary = { engine.resumeGame() },
                secondaryLabel = "Main Menu",
                onSecondary = { engine.returnToMenu() }
            )
        }

        if (engine.phase == MatchPhase.MATCH_OVER) {
            val won = engine.score.winner == PlayerSide.PLAYER
            OverlayDialog(
                title = if (won) "Victory!" else "Match Complete",
                subtitle = if (won) "You won ${engine.score.playerSets}–${engine.score.aiSets} in sets!" else "Opponent won ${engine.score.aiSets}–${engine.score.playerSets} in sets.",
                primaryLabel = "Play Again",
                onPrimary = { engine.startNewMatch(engine.difficulty, engine.surface) },
                secondaryLabel = "Main Menu",
                onSecondary = { engine.returnToMenu() }
            )
        }
    }
}

@Composable
private fun ScoreboardHud(
    score: ScoreBoard,
    isMuted: Boolean,
    onPause: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            color = Color(0xFF0F172A).copy(alpha = 0.86f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                ScoreRow(
                    name = "CPU",
                    isServing = score.servingSide == PlayerSide.AI,
                    sets = score.aiSets,
                    games = score.aiGames,
                    points = TennisScoreEngine.formatPoint(score, PlayerSide.AI),
                    accent = Color(0xFFF43F5E)
                )
                Spacer(modifier = Modifier.height(2.dp))
                ScoreRow(
                    name = "YOU",
                    isServing = score.servingSide == PlayerSide.PLAYER,
                    sets = score.playerSets,
                    games = score.playerGames,
                    points = TennisScoreEngine.formatPoint(score, PlayerSide.PLAYER),
                    accent = Color(0xFF38BDF8)
                )
            }
        }

        Row {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.78f))
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Sound",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.78f))
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ScoreRow(
    name: String,
    isServing: Boolean,
    sets: Int,
    games: Int,
    points: String,
    accent: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (isServing) Color(0xFFBEF264) else Color.Transparent)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = name,
            color = accent,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(36.dp)
        )
        Text(
            text = sets.toString(),
            color = Color(0xFF94A3B8),
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(20.dp)
        )
        Text(
            text = games.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(22.dp)
        )
        Text(
            text = points,
            color = Color(0xFFBEF264),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}

@Composable
private fun OverlayDialog(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFBEF264),
                        contentColor = Color(0xFF0F172A)
                    )
                ) {
                    Text(primaryLabel, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(secondaryLabel, color = Color.White)
                }
            }
        }
    }
}
