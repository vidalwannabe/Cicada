package org.akanework.gramophone.logic.utils

import android.content.SharedPreferences
import androidx.core.content.edit

object FileOpUtils {
    fun readHashMapFromSharedPreferences(
        sharedPreferences: SharedPreferences,
        key: String
    ): HashMap<String, Boolean> {
        val stringSet = sharedPreferences.getStringSet(key, HashSet()) ?: HashSet()
        val hashMap = HashMap<String, Boolean>()
        for (item in stringSet) {
            val keyValue = item.split(":")
            if (keyValue.size == 2) {
                hashMap[keyValue[0]] = keyValue[1].toBoolean()
            }
        }
        return hashMap
    }

    fun writeHashMapToSharedPreferences(
        sharedPreferences: SharedPreferences,
        key: String,
        hashMap: HashMap<String, Boolean>
    ) {
        val stringSet = HashSet<String>()
        for (entry in hashMap.entries) {
            stringSet.add("${entry.key}:${entry.value}")
        }
        sharedPreferences.edit { putStringSet(key, stringSet) }
    }
}
