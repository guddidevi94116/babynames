package com.mountotech.babynames.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FavoritesManager {
    private const val PREFS_NAME = "baby_names_prefs"
    private const val FAVORITES_KEY = "favorites_list"
    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    private val _favorites = MutableStateFlow<List<BabyNameSummary>>(emptyList())
    val favorites: StateFlow<List<BabyNameSummary>> = _favorites.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadFavorites()
    }

    private fun loadFavorites() {
        val json = prefs.getString(FAVORITES_KEY, null)
        if (json != null) {
            val type = object : TypeToken<List<BabyNameSummary>>() {}.type
            val list: List<BabyNameSummary> = gson.fromJson(json, type)
            _favorites.value = list.distinctBy { it.name.trim().lowercase() }
        }
    }

    fun toggleFavorite(name: BabyNameSummary) {
        val currentList = _favorites.value.toMutableList()
        val existing = currentList.find { it.name == name.name }
        if (existing != null) {
            currentList.remove(existing)
        } else {
            currentList.add(name)
        }
        _favorites.value = currentList
        saveFavorites(currentList)
    }

    fun isFavorite(name: String): Boolean {
        return _favorites.value.any { it.name == name }
    }

    private fun saveFavorites(list: List<BabyNameSummary>) {
        val json = gson.toJson(list)
        prefs.edit().putString(FAVORITES_KEY, json).apply()
    }
}
