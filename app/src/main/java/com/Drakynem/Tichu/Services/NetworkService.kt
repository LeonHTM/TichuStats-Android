//
// NetworkService.kt
// TichuStats
//
// Created by Leon on 28.12.2026
//

package com.Drakynem.Tichu.Services

import android.content.Context
import com.Drakynem.Tichu.Logic.EloHistoryEntry
import com.Drakynem.Tichu.Logic.Friend
import com.Drakynem.Tichu.Logic.FriendRequest
import com.Drakynem.Tichu.Logic.Game
import com.Drakynem.Tichu.Logic.Profile
import com.Drakynem.Tichu.Logic.PickerSettingsEncoder
import com.Drakynem.Tichu.Logic.ProfileStats
import com.Drakynem.Tichu.Logic.Round
import com.Drakynem.Tichu.Logic.SentRequest
import com.Drakynem.Tichu.Logic.Storage
import kotlinx.coroutines.flow.MutableStateFlow
import com.Drakynem.Tichu.BuildConfig
import com.Drakynem.Tichu.Logic.KeychainStore
import okhttp3.Request
import okhttp3.RequestBody
import java.util.Locale
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import android.util.Log
import com.Drakynem.Tichu.Logic.PickerSettingsEncoder
import org.json.JSONException
import org.json.JSONObject
import com.Drakynem.Tichu.Logic.SortBy
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import org.json.JSONArray
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.put


enum class URLChoice{
    front,
    api,
    devApi
}

data class ApiResponse(
    val code: Int,
    val body: String
)
fun getURL(url: URLChoice): String {
    val apiURL = BuildConfig.API_URL
    val devApiURL = BuildConfig.DEV_API_URL
    val frontURL = BuildConfig.FRONT_URL

    if (url == URLChoice.devApi){
        return "http://" + devApiURL
    }else if (url == URLChoice.front){
        return "https://" + frontURL
    }else{
        return "https://" + apiURL
    }

}


object NetworkService {

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    //DataStore
    lateinit var storage: Storage
        private set

    fun init(context: Context) {
        val appContext = context.applicationContext
        storage = Storage(appContext)
        keychain = KeychainStore(appContext)
    }

    // Games Stuff
    val isLoading = MutableStateFlow(false)
    val currentGameId = MutableStateFlow<Int?>(null)
    val games = MutableStateFlow<List<Game>>(emptyList())
    val roundsByGame = MutableStateFlow<Map<Int, List<Round>>>(emptyMap())
    val finishGameEditing = MutableStateFlow(false)
    val isOnline = MutableStateFlow(true)
    val fetchFailed = MutableStateFlow(false)
    val apiURL = MutableStateFlow<String>(getURL(URLChoice.api))
    // TODO: network monitoring (ConnectivityManager, like NWPathMonitor)

    //Profiles and Friends Stuff
    val profiles = MutableStateFlow<List<Profile>>(emptyList())
    val friends = MutableStateFlow<List<Friend>>(emptyList())
    val friendRequestProfiles = MutableStateFlow<List<Profile>>(emptyList())
    val friendRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val sentRequests = MutableStateFlow<List<SentRequest>>(emptyList())

    //Statistics History for StatsDetailScreen and Elo History for Elo-Graph
    val statHistory = MutableStateFlow<Map<String, List<ProfileStats>>>(emptyMap())
    val eloHistory = MutableStateFlow<List<EloHistoryEntry>>(emptyList())

    //Settings
    val defaultTarget = MutableStateFlow<Int>(1000)
    val showPingus = MutableStateFlow<Boolean>(true)
    val defaultDragMode = MutableStateFlow<Boolean>(false)
    val showAllPlayers = MutableStateFlow<Boolean>(true)
    val sortbyPlayers = MutableStateFlow<SortBy>(SortBy.valueDown)
    val sortbyStats = MutableStateFlow<SortBy>(SortBy.valueDown)

    //private vars and vals
    private lateinit var keychain: KeychainStore
    private val client = OkHttpClient()

    //authToken valdiates client to server after creating an account
    var authToken: String
        get() = keychain.get("authToken") ?: ""
        set(value) = keychain.set(value, "authToken")

    //appToken validates client when before creating an account
    val appToken = BuildConfig.APP_TOKEN

    fun launchNetwork(
        block: suspend CoroutineScope.() -> Unit
    ) {
        serviceScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NetworkService", "Network operation failed", e)
            }
        }
    }
    private fun authorizedRequest(url: String, method: String = "GET", body: RequestBody? = null): Request =
        Request.Builder()
            .url(url=url)
            .method(method=method,body=body)
            .header(name="Authorization", value="Bearer $authToken")
            .build()

    private fun appAuthorizedRequest(url:String, method: String = "Get", body: RequestBody? = null):Request =

            Request.Builder()
                .url(url=url)
                .method(method=method,body=body)
                .header(name="Authorization",value="Bearer $appToken")
                .build()

    private suspend fun send(request: Request): ApiResponse =
        withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->
                ApiResponse(
                    code = response.code,
                    body = response.body?.string() ?: ""
                )
            }
        }


    private suspend fun completeAuth(token: String, userId: Int) {
        Log.e("NetworkService", "completeAuth() called, userId=$userId")
        withContext(Dispatchers.Main) {
            authToken = token
            storage.userId.set(userId)
            isLoading.value = true
            SocketService.refreshAuth()
        }

        try {
            // TODO: registerDevice(profileId = userId, deviceToken = pendingDeviceToken)
            fetch(true)
        } finally {
            withContext(Dispatchers.Main) {
                isLoading.value = false
                println("Succefull completeAUth")
            }
        }
    }

    suspend fun sendMail(mail:String): Boolean{
        val url: String = "${apiURL.value}/login/request-code"
        val languageCode = Locale.getDefault().language
        val body = buildJsonObject{
            put("email",mail)
            put("language_code",languageCode)
        }.toString().toRequestBody("application/json".toMediaType())
        val request = appAuthorizedRequest(url=url,method="POST",body=body)

        return try {
            val data = send(request)
            true
        }catch (e: IOException) {
            println("sendMail failed: ${e.message}")
            false
        }
    }


    suspend fun verifyLoginCode(mail: String, code: String, name: String): Boolean{
        val url: String = "${apiURL.value}/login/verify-code"
        val body = buildJsonObject {
            put("email",mail)
            put("code",code)
        }.toString().toRequestBody("application/json".toMediaType())
        val request = appAuthorizedRequest(url=url,method="POST",body=body)

        return try {
            val response = send(request)

            if (response.code !in 200..299) {
                Log.e("NetworkService", "Login failed: HTTP ${response.code}: ${response.body}")
                return false
            }

            val json = JSONObject(response.body)
            val exists = json.opt("exists") as? Boolean ?: return false

            if (exists) {
                val token = json.opt("token") as? String ?: run {
                    Log.e("NetworkService", "Existing user: missing token")
                    return false
                }
                val userId = json.opt("id") as? Int ?: run {
                    Log.e("NetworkService", "Existing user: missing id")
                    return false
                }

                completeAuth(token=token,userId = userId)
                println("Exisintg user")
                return true
            } else {
                val signUpToken = json.opt("signup_token") as? String ?: run{
                    Log.e("NetworkService", "New user: missing singup token")
                    return false
                }

                val newId = addProfile(signupToken=signUpToken,name=name)
                println("New User has been created")
                return newId != null
            }
        }catch (e: IOException) {
            println("verificaiont failed: ${e.message}")
            false
        }
        catch (e: JSONException) {
            Log.e("NetworkService", "verifyLoginCode: invalid JSON: ${e.message}")
            false
        }

    }

    suspend fun addProfile(signupToken: String, name: String): Int? {
        val body = buildJsonObject {
            put("signup_token", signupToken)
            put("name", name)
        }.toString().toRequestBody("application/json".toMediaType())

        val request = appAuthorizedRequest(url = "${apiURL.value}/add_profile", method = "POST", body = body)

        return try {
            val response = send(request)
            if (response.code !in 200..299) {
                Log.e("NetworkService", "addProfile failed: HTTP ${response.code}: ${response.body}")
                return null
            }
            val json = JSONObject(response.body)
            val token = json.opt("token") as? String
            val id = json.opt("id") as? Int

            if (token != null && id != null) {
                completeAuth(token = token, userId = id)
            }
            id
        } catch (e: IOException) {
            Log.e("NetworkService", "addProfile failed: ${e.message}")
            null
        } catch (e: JSONException) {
            Log.e("NetworkService", "addProfile: invalid JSON: ${e.message}")
            null
        }
    }
    suspend fun logout(profileId: Int, local: Boolean){
        if (!local){
            val url = "${apiURL.value}/logout/$profileId"
            val body = buildJsonObject {
                put("device_token",storage.pendingDeviceToken.get())
            }.toString().toRequestBody("application/json".toMediaType())

            val request = authorizedRequest(url= url,method= "POST",body=body)

            try{
                val data = send(request)
            }catch (e: IOException) {
                Log.e("NetworkService", "addProfile failed: ${e.message}")
            }

        }
        withContext(Dispatchers.Main){
            authToken = ""
            storage.userId.set(-69420)
            storage.userName.set("Unknown")
            storage.userElo.set(1000.0)
            storage.statsList.set(emptyList())
            storage.defaultTarget.set(1000)
            storage.dragMode.set(false)
            storage.defaultAllowPingus.set(true)
            storage.sortByProfiles.set(SortBy.nameDown)
            storage.sortByStats.set(SortBy.valueDown)
            storage.favDic.set(emptyMap())
            statHistory.value = emptyMap()

            //TODO: Widgets Deletion
        }
    }

    suspend fun fetchProfiles(): Boolean {
        val currentUserId = storage.userId.get()
        Log.e("NetworkService", "fetchProfiles() STARTED")

        if (currentUserId == -69420 || authToken.isEmpty()) {
            logout(profileId = currentUserId, local = true)
            return false
        }

        val url = "${apiURL.value}/profilessimple"
        val request = authorizedRequest(url = url, method = "GET")

        return try {
            val response = send(request)
            if (response.code == 401) {
                // Token revoked or account deleted
                logout(profileId = currentUserId, local = true)
                return false
            }

            if (response.code !in 200..299) {
                Log.e("NetworkService", "fetchProfiles HTTP ${response.code}: ${response.body}")
                return false
            }

            // Decode profiles
            val decoded = withContext(Dispatchers.Default) {
                flexibleJson.decodeFromString<List<Profile>>(response.body)
            }

            withContext(Dispatchers.Main) {
                val oldProfiles = profiles.value.associateBy { it.id }

                profiles.value = decoded.map { newProfile ->
                    val old = oldProfiles[newProfile.id]

                    if (old != null) {
                        // Preserve locally loaded statistics
                        newProfile.copy(
                            allTime = old.allTime,
                            year = old.year,
                            month = old.month,
                            week = old.week,
                            day = old.day
                        )
                    } else {
                        newProfile
                    }
                }

                decoded.firstOrNull { it.id == currentUserId }?.let { profile ->
                    storage.userName.set(profile.name ?: "Unknown")
                    storage.userElo.set(profile.elo ?: 1000.0)
                }
                Log.d("NetworkService", "Current user ID: $currentUserId")
                Log.d("NetworkService", "Fetched profile IDs")
                Log.d("NetworkService", "Fetched profile URLs: ${profiles.value.map { it.profileImageUrl }}")
                Log.d("NetworkService", "Fetched usernames")
            }

            true
        } catch (e: IOException) {
            Log.e("NetworkService", "fetchProfiles network error: ${e.message}")
            false
        } catch (e: Exception) {
            Log.e("NetworkService", "fetchProfiles error: ${e.message}", e)
            false
        }
    }

    fun profileImageUrl(path: String?): String? =
        path?.substringAfterLast('/')
            ?.takeIf { it.isNotEmpty() }
            ?.let { "${apiURL.value}/uploads/profile_images/$it" }

    suspend fun fetch(load: Boolean) = coroutineScope {
        val currentUserId = storage.userId.get()

        if (currentUserId == -69420 || authToken.isEmpty()) {
            return@coroutineScope
        }

        if (load) {
            isLoading.value = true
        }

        try {
            awaitAll(
                async {
                    val success = fetchProfiles()
                    println("FETCHED PROFILES")

                    withContext(Dispatchers.Main) {
                        fetchFailed.value = !success
                    }

                    if (!success) {
                        throw CancellationException("Profile fetch failed")
                    }

                    val matchFound = profiles.value.any {
                        it.id == currentUserId
                    }

                    if (!matchFound) {
                        logout(profileId = currentUserId, local = true)
                        throw CancellationException("Profile not found")
                    }

                },
                async{fetchFriends(profileId = currentUserId)},
                async{fetchFriendRequests(profileId = currentUserId)},
                async{fetchProfileGames(profileId = currentUserId)},
                async{fetchEloHistory(profileId = currentUserId)},
                async{fetchSelectedProfilesStats()},
                async{ fetchProfileSettings(currentUserId)}
            )
        } finally {
            if (load) {
                isLoading.value = false
            }

        }
    }

    // Needed to fecht Games
    @Serializable
    private data class ProfileGamesResponse(
        val games: List<Game>
    )

    suspend fun fetchProfileGames(profileId: Int) {
        val url = "${apiURL.value}/profile/$profileId/games"

        try {
            val response = send(authorizedRequest(url = url))

            if (response.code !in 200..299) {
                Log.e("NetworkService", "fetchProfileGames HTTP ${response.code}: ${response.body}")
                return
            }

            val decoded = withContext(Dispatchers.Default) {
                flexibleJson.decodeFromString<ProfileGamesResponse>(response.body)
            }

            val favDic = storage.favDic.get()

            withContext(Dispatchers.Main) {
                games.value = decoded.games.map { game ->
                    game.copy(favorite = favDic[game.id] == 1)
                }
            }

            // TODO: save the widget game data for widgets
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("NetworkService", "fetchProfileGames error: ${e.message}", e)
        }
    }




    suspend fun fetchEloHistory(profileId: Int) {
        val url = "${apiURL.value}/elo_history/$profileId"

        try {
            val response = send(authorizedRequest(url = url))

            if (response.code !in 200..299) {
                Log.e("NetworkService", "fetchEloHistory HTTP ${response.code}: ${response.body}")
                return
            }

            val decoded = withContext(Dispatchers.Default) {
                flexibleJson.decodeFromString<List<EloHistoryEntry>>(response.body)
            }

            // TODO:  save eloHistory, userName and userElo for widgets

            withContext(Dispatchers.Main) {
                eloHistory.value = decoded
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("NetworkService", "fetchEloHistory error: ${e.message}", e)
        }
    }


    suspend fun fetchFriendRequests(profileId: Int){
        val url = "${apiURL.value}/requests/$profileId/"
        val request = authorizedRequest(url=url)

        try{
            val response = send(request)
            if (response.code !in 200..299) {
                Log.e("NetworkService", "fetchFriendRequests HTTP ${response.code}: ${response.body}")
                return
            }

            val parsed = withContext(Dispatchers.Default) {
                val array = JSONArray(response.body)

                (0 until array.length()).mapNotNull { i ->
                    val dict = array.optJSONObject(i) ?: return@mapNotNull null
                    val id = dict.opt("id") as? Int ?: return@mapNotNull null
                    val senderId = dict.opt("sender_id") as? Int ?: return@mapNotNull null

                    FriendRequest(id = id, senderId = senderId)
                }
            }

            val senderIds = parsed.map { it.senderId }.toSet()

            withContext(Dispatchers.Main) {
                friendRequests.value = parsed
                friendRequestProfiles.value = profiles.value.filter { it.id in senderIds }
            }
        }catch (e: Exception) {
            Log.e("NetworkService", "fetchFriends error: ${e.message}", e)
        }
    }
    suspend fun fetchFriends(profileId: Int) {
        val url = "${apiURL.value}/friends/$profileId"

        try {
            val response = send(authorizedRequest(url = url))

            if (response.code !in 200..299) {
                Log.e("NetworkService", "fetchFriends HTTP ${response.code}: ${response.body}")
                return
            }

            val fetchedFriends = withContext(Dispatchers.Default) {
                flexibleJson.parseToJsonElement(response.body).jsonArray.mapNotNull { element ->
                    try {
                        val profile = flexibleJson.decodeFromJsonElement<Profile>(element)
                        val dateString = (element.jsonObject["friends_since"] as? JsonPrimitive)?.contentOrNull

                        Friend(
                            id = profile.id,
                            profile = profile,
                            friendsSince = dateString?.let { parseDate(it) }
                        )
                    } catch (e: IllegalArgumentException) {
                        Log.e("NetworkService", "fetchFriends: skipping invalid entry: ${e.message}")
                        null
                    }
                }
            }

            withContext(Dispatchers.Main) {
                friends.value = fetchedFriends
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("NetworkService", "fetchFriends error: ${e.message}", e)
        }
    }

    private fun parseDate(value: String): Instant? =
        runCatching { OffsetDateTime.parse(value).toInstant() }
            .recoverCatching { LocalDateTime.parse(value).toInstant(ZoneOffset.UTC) }
            .getOrNull()


    suspend fun fetchProfileStats(profileId: Int) = coroutineScope {
        val timeframes = listOf("all_time", "year", "month", "week", "day")
        val baseUrl = apiURL.value
        val timezone = java.util.TimeZone.getDefault().id

        // Fetch all timeframes in parallel
        val results: Map<String, ProfileStats> = timeframes.map { timeframe ->
            async(Dispatchers.IO) {
                try {
                    val url = "$baseUrl/profilesstats/$profileId"
                        .toHttpUrlOrNull()
                        ?.newBuilder()
                        ?.addQueryParameter("timeframe", timeframe)
                        ?.addQueryParameter("timezone", timezone)
                        ?.build()
                        ?: return@async null

                    val response = send(authorizedRequest(url = url.toString()))

                    if (response.code !in 200..299) {
                        Log.e("NetworkService", "fetchProfileStats ($timeframe) HTTP ${response.code}: ${response.body}")
                        return@async null
                    }

                    val stats = withContext(Dispatchers.Default) {
                        flexibleJson.decodeFromString<ProfileStats>(response.body)
                    }
                    timeframe to stats
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("NetworkService", "fetchProfileStats error ($timeframe): ${e.message}", e)
                    null
                }
            }
        }.awaitAll().filterNotNull().toMap()

        // Apply the results on the main thread
        withContext(Dispatchers.Main) {
            profiles.value = profiles.value.map { profile ->
                if (profile.id != profileId) return@map profile

                Log.d("NetworkService", "Fetched stats for: ${profile.name ?: "Unknown"}")
                profile.copy(
                    allTime = results["all_time"] ?: profile.allTime,
                    year = results["year"] ?: profile.year,
                    month = results["month"] ?: profile.month,
                    week = results["week"] ?: profile.week,
                    day = results["day"] ?: profile.day
                )
            }
        }
    }


    suspend fun fetchSelectedProfilesStats() = coroutineScope {
        val userId = storage.userId.get()
        val profileIds = (storage.statsList.get() + userId).distinct()

        profileIds.forEach { profileId ->
            launch {
                fetchProfileStats(profileId)

                // TODO: when widgets are implemented, save the current user's
                // name, Elo and stats here (if profileId == userId)
            }
        }
    }



    //USED IN PLAYSCREEN TO REFRESH
    suspend fun fetchProfileStuff() = coroutineScope {
        val currentUserId = storage.userId.get()

        awaitAll(
            async { fetchOwnProfile() },
            async { fetchFriends(profileId = currentUserId) },
            async { fetchFriendRequests(profileId = currentUserId) },
            async { fetchProfileSettings(profileId = currentUserId) }
        )
    }

    suspend fun fetchOwnProfile(): Profile?{
        val currentUserId = storage.userId.get()
        if (currentUserId == -69420 || authToken.isEmpty()) return null
        val url = "${apiURL.value}/profile/$currentUserId"
        val request = authorizedRequest(url=url,method="GET")

        try{
            val response = send(request)
            if (response.code == 401){
                logout(profileId= currentUserId,local=true)
            }else if (response.code != 200){
                println("fetchOwnProfile Failed: ${response.body}")
                return null
            }
            val profile = withContext(Dispatchers.Default) {
                flexibleJson.decodeFromString<Profile>(response.body)
            }
            withContext(Dispatchers.Main){
                val index = profiles.value.indexOfFirst { it.id == currentUserId }
                if (index != -1){
                    val old = profiles.value[index]

                    val updated = profile.copy(
                        allTime = old.allTime,
                        year = old.year,
                        month = old.month,
                        week = old.week,
                        day = old.day
                    )
                    profiles.value = profiles.value.toMutableList().apply {
                        this[index] = updated
                    }

                }else{
                    profiles.value = profiles.value + profile
                }
                storage.userName.set(profile.name ?: "Unknown")
                storage.userElo.set(profile.elo ?: 1000.0)
            }
            return profile
        }catch (e: IOException) {
            println("sendMail failed: ${e.message}")
            return null
        }

    }

    suspend fun fetchProfileSettings(profileId: Int){

        val url = "${apiURL.value}/profile/$profileId/settings"
        val request = authorizedRequest(url=url)

        try{
            val response = send(request)
            val json = JSONObject(response.body)

            val defaultTarget = json.opt("default_target") as? Int
            if (defaultTarget != null){
                NetworkService.defaultTarget.value = defaultTarget
            }

            val showPingu = json.opt("show_pingu") as? Boolean
            if (showPingu != null){
                NetworkService.showPingus.value = showPingu
            }

            val dragMode = json.opt("drag_mode") as? Boolean
            if (dragMode != null){
                NetworkService.defaultDragMode.value = dragMode
            }

            val showAll = json.opt("show_all_players") as? Boolean
            if (showAll != null){
                NetworkService.showAllPlayers.value = showAll
            }

            val sortPlayers = json.opt("sort_by_profiles") as? Int
            if (sortPlayers != null){
                NetworkService.sortbyPlayers.value = PickerSettingsEncoder(x=sortPlayers)
            }
            val sortStats = json.opt("sort_by_stats") as? Int
            if (sortStats != null){
                NetworkService.sortbyStats.value = PickerSettingsEncoder(x=sortStats)
            }

        }catch (e: IOException){
            println("fetchProfileSettings failed: ${e.message}")

        }
    }
    suspend fun updateProfileSettings(profileId: Int, target: Int, showPingu: Boolean, dragMode: Boolean, showAllPlayers: Boolean, sortByProfiles: SortBy, sortByStats: SortBy){
        val url = "${apiURL.value}/profile/$profileId/settings"
        val body = buildJsonObject {
            put("default_target",NetworkService.defaultTarget.value)
            put("show_pingu",NetworkService.showPingus.value)
            put("drag_mode",NetworkService.defaultDragMode.value)
            put("show_all_players",NetworkService.showAllPlayers.value)
            put("sort_by_profiles",PickerSettingsEncoder(x=NetworkService.sortbyPlayers.value))
            put("sort_by_stats",PickerSettingsEncoder(x=NetworkService.sortbyStats.value))
        }.toString().toRequestBody("application/json".toMediaType())

        val request = authorizedRequest(url,method="PATCH",body=body)

        try{
            val response = send(request)
        }catch (e: IOException){
            println("updateProfileSettings failed: ${e.message}")

        }
    }

    suspend fun checkEmail(email:String): Boolean{
        val url = "${apiURL.value}/check_email"
        val body = buildJsonObject {
            put("email",email)
        }.toString().toRequestBody("application/json".toMediaType())

        val request = appAuthorizedRequest(url=url,method="POST",body=body)

        try{
            val response = send(request)

            if (response.code !in 200..299) {
                Log.e("NetworkService", "checkMail failed: HTTP ${response.code}: ${response.body}")
                return false
            }
            val json = JSONObject(response.body)
            val exists = json.opt("exists") as? Boolean ?: return false
            return exists

        }catch (e: IOException){
            println("checkMail failed: ${e.message}")
            return false

        }


    }
    suspend fun checkUsername(userName:String):Boolean{
        val url = apiURL.value.toHttpUrlOrNull()
            ?.newBuilder()
            ?.addPathSegment("check_username")
            ?.addPathSegment(userName)
            ?.build()
            ?: return false

        val request = authorizedRequest(url = url.toString())

        try{
            val response = send(request)

            if (response.code !in 200..299) {
                Log.e("NetworkService", "checkUserName failed: HTTP ${response.code}: ${response.body}")
                return false
            }
            val json = JSONObject(response.body)
            val available = json.opt("available") as? Boolean ?: return false
            return available

        }catch (e: IOException){
            println("checkName failed: ${e.message}")
            return false

        }
    }

    suspend fun updateUsername(userName:String){
        val currentUserId = NetworkService.storage.userId.get()
        val url = "${apiURL.value}/update_username/${currentUserId}"

        val body = buildJsonObject {
            put("name",userName)
        }.toString().toRequestBody("application/json".toMediaType())

        val request = authorizedRequest(url=url,method="PATCH",body=body)

        try{
            val response = send(request)

            if(response.code !in 200..299){
                Log.e("NetworkService", "updateUserName failed: HTTP ${response.code}: ${response.body}")
            }

            withContext(Dispatchers.Main){
                profiles.value = profiles.value.map { profile ->
                    if (profile.id == currentUserId) profile.copy(name = userName) else profile
                }
            }


        }catch (e: IOException){
            println("updateUsername failed: ${e.message}")
            return
        }
    }

}