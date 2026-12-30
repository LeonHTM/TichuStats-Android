//
//AppStorageLogic.kt
//TichuStats
//
//Created by Leon on 29.12.2026
//

package com.Drakynem.Tichu.Logic

import android.content.Context
import android.net.http.UrlRequest
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json


val Context.dataStore by preferencesDataStore(name = "settings")

class AppStorage<S, T>(
    private val store: DataStore<Preferences>,
    private val key: Preferences.Key<S>,
    private val default: T,
    private val decode: (S) -> T,
    private val encode: (T) -> S,
) {
    val flow: Flow<T> = store.data.map { p -> p[key]?.let(decode) ?: default }
    suspend fun get(): T = flow.first()
    suspend fun set(value: T) { store.edit { it[key] = encode(value) } }
}



class Storage(context: Context) {
    private val store = context.applicationContext.dataStore

    private fun <T> pref(key: Preferences.Key<T>, default: T) =
        AppStorage<T, T>(store, key, default, { it }, { it })

    private inline fun <reified T> json(name: String, default: T) =
        AppStorage<String, T>(store, stringPreferencesKey(name), default,
            { Json.decodeFromString<T>(it) }, { Json.encodeToString(it) })

    private fun sort(name: String, default: SortBy) =
        AppStorage<String, SortBy>(store, stringPreferencesKey(name), default,
            { s -> SortBy.entries.find { it.name == s } ?: default }, { it.name })

    val userId = pref(intPreferencesKey("userId"), -69420)
    val userName = pref(stringPreferencesKey("userName"), "Unknown")
    val userElo = pref(doublePreferencesKey("userElo"), 1000.0)
    val pendingDeviceToken = pref(stringPreferencesKey("pendingDeviceToken"), "")
    val statsList = json("statsList", emptyList<Int>())
    val favDic = json("favDic", emptyMap<Int, Int>())

    val defaultTarget = pref(intPreferencesKey("defaultTarget"), 1000)
    val defaultAllowPingus = pref(booleanPreferencesKey("defaultAllowPingus"), true)

    val dragMode = pref(booleanPreferencesKey("dragMode"), false)
    val showPingus = pref(booleanPreferencesKey("showPingus"), true)
    val showAllPlayers = pref(booleanPreferencesKey("showAllPlayers"), false)
    val sortByProfiles = sort("sortByProfiles", SortBy.nameDown)
    val sortByStats = sort("sortByStats", SortBy.valueDown)


}