//
//NetworkService
//TichuStats
//
//Created by Leon on 28.12.2026
//

package com.Drakynem.Tichu.Services

import com.Drakynem.Tichu.Logic.EloHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import com.Drakynem.Tichu.Services.FlexibleInstantSerializer
import com.Drakynem.Tichu.Logic.Game
import com.Drakynem.Tichu.Logic.Round
import com.Drakynem.Tichu.Logic.Profile
import com.Drakynem.Tichu.Logic.Friend
import com.Drakynem.Tichu.Logic.FriendRequest
import com.Drakynem.Tichu.Logic.ProfileStats
import com.Drakynem.Tichu.Logic.SentRequest

object NetworkService {

    val currentGameId = MutableStateFlow<Int?>(null)
    val games = MutableStateFlow<List<Game>>(emptyList())
    val roundsByGame = MutableStateFlow<Map<Int, List<Round>>>(emptyMap())
    val finishGameEditing = MutableStateFlow<Boolean>(false)
    val isOnline = MutableStateFlow<Boolean>(true)
    val fetchFailed = MutableStateFlow<Boolean>(false)
    //getURL
    //NWPATHMONITOR?

    val eloHistory = MutableStateFlow<List<EloHistoryEntry>>(emptyList())
    val profiles = MutableStateFlow<List<Profile>>(emptyList())
    val friends = MutableStateFlow<List<Friend>>(emptyList())
    //ProfileImages
    val friendRequestProfiles = MutableStateFlow<List<Profile>>(emptyList())
    //fiendsRequestImages
    val friendRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val sentRequests = MutableStateFlow<List<SentRequest>>(emptyList())

    val statHistory = MutableStateFlow<Map<String,List<ProfileStats>>>(emptyMap())
}