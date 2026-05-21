package com.mountotech.babynames.data

import android.content.Context
import android.content.SharedPreferences

object HistoryManager {
    private const val PREFS_NAME = "search_history_prefs"
    private const val KEY_PREFIX_HISTORY = "prefix_history"
    private const val KEY_PARENT_HISTORY = "parent_history"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun savePrefix(prefix: String) {
        if (prefix.isBlank()) return
        val current = getPrefixHistory().toMutableSet()
        current.add(prefix.trim())
        prefs.edit().putStringSet(KEY_PREFIX_HISTORY, current).apply()
    }

    fun getPrefixHistory(): List<String> {
        return prefs.getStringSet(KEY_PREFIX_HISTORY, emptySet())?.toList()?.sorted() ?: emptyList()
    }

    fun deletePrefix(prefix: String) {
        val current = getPrefixHistory().toMutableSet()
        current.remove(prefix)
        prefs.edit().putStringSet(KEY_PREFIX_HISTORY, current).apply()
    }

    fun saveParentName(name: String) {
        if (name.isBlank()) return
        val current = getParentHistory().toMutableSet()
        current.add(name.trim())
        prefs.edit().putStringSet(KEY_PARENT_HISTORY, current).apply()
    }

    fun getParentHistory(): List<String> {
        return prefs.getStringSet(KEY_PARENT_HISTORY, emptySet())?.toList()?.sorted() ?: emptyList()
    }

    fun deleteParentName(name: String) {
        val current = getParentHistory().toMutableSet()
        current.remove(name)
        prefs.edit().putStringSet(KEY_PARENT_HISTORY, current).apply()
    }
}
