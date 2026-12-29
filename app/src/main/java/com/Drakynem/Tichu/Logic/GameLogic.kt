@file:Suppress("unused")
//
//GameLogic.kt
//TichuStats
//
//Created by Leon on 28.12.2026
//

package com.Drakynem.Tichu.Logic


import com.Drakynem.Tichu.Services.FlexibleInstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

// MARK: - Game
// A data class generates == from all constructor properties, like your Swift ==.
// Decode with flexibleJson (from NetworkService.kt) so snake_case keys match.
@Serializable
data class Game(
    val id: Int,
    @Serializable(with = FlexibleInstantSerializer::class)
    val date: Instant,

    val target: Int,
    val allowPingus: Boolean,

    val team1Player1Id: Int? = null,
    val team1Player2Id: Int? = null,
    val team2Player1Id: Int? = null,
    val team2Player2Id: Int? = null,

    val guest2Name: String? = null,
    val guest3Name: String? = null,
    val guest4Name: String? = null,

    val currentPointsTeam1: Int,
    val currentPointsTeam2: Int,

    val winner: Int? = null,
    val calculated: Boolean = false,
    val favorite: Boolean = false,
)

// MARK: - Round
@Serializable
data class Round(
    val id: Int,
    val gameId: Int,
    val roundOrder: Int,

    val firstProfileId: Int? = null,
    val secondProfileId: Int? = null,
    val thirdProfileId: Int? = null,
    val fourthProfileId: Int? = null,

    val firstBombs: Int,
    val secondBombs: Int,
    val thirdBombs: Int,
    val fourthBombs: Int,

    val tichuPointsTeam1: Int,
    val tichuPointsTeam2: Int,

    val roundPointsTeam1: Int,
    val roundPointsTeam2: Int,

    val doubleWinTeam1: Boolean,
    val doubleWinTeam2: Boolean,

    val boolWinRound: Boolean,

    val announcedTichu: List<Int>,
    val announcedBigTichu: List<Int>,
    val announcedPingu: List<Int>,
)

// MARK: - Possible targets for Tichu games
enum class TichuGameTarget(val points: Int) {
    XS(250),
    S(500),
    L(750),
    XL(1000),
    XXL(2000),
    XXXL(5000),
    XXXXL(10000),
}

// MARK: - EloHistoryEntry, used in NetworkService
@Serializable
data class EloHistoryEntry(
    val id: Int,
    val gameId: Int? = null,
    val eloChange: Double,
    @Serializable(with = FlexibleInstantSerializer::class)
    val changedAt: Instant? = null,
)