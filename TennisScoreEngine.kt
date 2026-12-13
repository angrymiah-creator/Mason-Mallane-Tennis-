package com.courtace.tennis.engine

import com.courtace.tennis.model.PlayerSide
import com.courtace.tennis.model.ScoreBoard
import kotlin.math.abs

object TennisScoreEngine {

    fun formatPoint(score: ScoreBoard, side: PlayerSide): String {
        if (score.isTiebreak) {
            return if (side == PlayerSide.PLAYER) score.playerPoints.toString() else score.aiPoints.toString()
        }
        val p = score.playerPoints
        val a = score.aiPoints
        if (p >= 3 && a >= 3) {
            return when {
                p == a -> "40"
                p > a && side == PlayerSide.PLAYER -> "AD"
                a > p && side == PlayerSide.AI -> "AD"
                else -> "40"
            }
        }
        val raw = if (side == PlayerSide.PLAYER) p else a
        return when (raw) {
            0 -> "0"
            1 -> "15"
            2 -> "30"
            else -> "40"
        }
    }

    fun awardPoint(current: ScoreBoard, winner: PlayerSide, reason: String): ScoreBoard {
        var pPts = current.playerPoints
        var aPts = current.aiPoints
        var pGames = current.playerGames
        var aGames = current.aiGames
        var pSets = current.playerSets
        var aSets = current.aiSets
        var isTiebreak = current.isTiebreak
        var serving = current.servingSide
        var banner = if (winner == PlayerSide.PLAYER) "Point You! ($reason)" else "Point Opponent ($reason)"

        if (winner == PlayerSide.PLAYER) pPts++ else aPts++

        val gameWonBy: PlayerSide? = if (isTiebreak) {
            when {
                pPts >= 7 && pPts - aPts >= 2 -> PlayerSide.PLAYER
                aPts >= 7 && aPts - pPts >= 2 -> PlayerSide.AI
                else -> null
            }
        } else {
            when {
                pPts >= 4 && pPts - aPts >= 2 -> PlayerSide.PLAYER
                aPts >= 4 && aPts - pPts >= 2 -> PlayerSide.AI
                else -> null
            }
        }

        if (isTiebreak && gameWonBy == null) {
            val totalTiebreakPts = pPts + aPts
            if (totalTiebreakPts % 2 == 1) {
                serving = if (serving == PlayerSide.PLAYER) PlayerSide.AI else PlayerSide.PLAYER
            }
        }

        if (gameWonBy != null) {
            pPts = 0
            aPts = 0
            if (gameWonBy == PlayerSide.PLAYER) pGames++ else aGames++
            serving = if (serving == PlayerSide.PLAYER) PlayerSide.AI else PlayerSide.PLAYER

            val setWonBy: PlayerSide? = when {
                isTiebreak -> gameWonBy
                pGames >= 6 && pGames - aGames >= 2 -> PlayerSide.PLAYER
                aGames >= 6 && aGames - pGames >= 2 -> PlayerSide.AI
                else -> null
            }

            if (setWonBy != null) {
                if (setWonBy == PlayerSide.PLAYER) pSets++ else aSets++
                pGames = 0
                aGames = 0
                isTiebreak = false
                banner = if (setWonBy == PlayerSide.PLAYER) "Set Won!" else "Opponent Wins Set"
            } else if (pGames == 6 && aGames == 6) {
                isTiebreak = true
                banner = "Tiebreak!"
            } else {
                banner = if (gameWonBy == PlayerSide.PLAYER) "Game You!" else "Game Opponent"
            }
        } else if (!isTiebreak && pPts >= 3 && aPts >= 3) {
            banner = when {
                pPts == aPts -> "Deuce"
                pPts > aPts -> "Advantage You"
                else -> "Advantage Opponent"
            }
        }

        val matchWinner = when {
            pSets >= 2 -> PlayerSide.PLAYER
            aSets >= 2 -> PlayerSide.AI
            else -> null
        }
        if (matchWinner != null) {
            banner = if (matchWinner == PlayerSide.PLAYER) "Match Won!" else "Match Lost"
        }

        return ScoreBoard(
            playerPoints = pPts,
            aiPoints = aPts,
            playerGames = pGames,
            aiGames = aGames,
            playerSets = pSets,
            aiSets = aSets,
            isTiebreak = isTiebreak,
            servingSide = serving,
            bannerText = banner,
            winner = matchWinner
        )
    }

    fun isDeuce(score: ScoreBoard): Boolean {
        return !score.isTiebreak && score.playerPoints >= 3 && score.aiPoints >= 3 &&
            abs(score.playerPoints - score.aiPoints) == 0
    }
}
