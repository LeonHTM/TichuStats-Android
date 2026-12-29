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
import com.Drakynem.Tichu.Logic.ProfileStats
import com.Drakynem.Tichu.Logic.Round
import com.Drakynem.Tichu.Logic.SentRequest
import com.Drakynem.Tichu.Logic.Storage
import kotlinx.coroutines.flow.MutableStateFlow
import com.Drakynem.Tichu.BuildConfig
import com.Drakynem.Tichu.Logic.KeychainStore
import okhttp3.Request
import okhttp3.RequestBody
import android.net.Uri
import java.util.Locale
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient


enum class URLChoice{
    front,
    api,
    devApi
}

fun getURL(url: URLChoice,auth: Boolean = false): String {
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

    //DataStore
    lateinit var storage: Storage
        private set

    fun init(context: Context) {
        storage = Storage(context)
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
    // TODO: profile images
    val friendRequestProfiles = MutableStateFlow<List<Profile>>(emptyList())
    // TODO: friend request images
    val friendRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val sentRequests = MutableStateFlow<List<SentRequest>>(emptyList())

    //Statistics History for StatsDetailScreen and Elo History for Elo-Graph
    val statHistory = MutableStateFlow<Map<String, List<ProfileStats>>>(emptyMap())
    val eloHistory = MutableStateFlow<List<EloHistoryEntry>>(emptyList())


    private lateinit var keychain: KeychainStore

    var authToken: String
        get() = keychain.get("authToken") ?: ""
        set(value) = keychain.set(value, "authToken")

    val appToken = BuildConfig.APP_TOKEN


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

    private val client = OkHttpClient()

    private suspend fun send(request: Request): String =
        withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                response.body?.string() ?: ""
            }
        }


    suspend fun sendMail(mail:String): Boolean{
        val url: String = "${apiURL.value}/login/request-code"
        println(url)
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
            println("verifyLoginCode failed: ${e.message}")
            false
        }
    }
    fun verifyLoginCode(){}
    fun logout(){}
    fun addProfile(){}
}