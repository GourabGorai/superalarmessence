package com.outstanding.essencesuperalarm.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.outstanding.essencesuperalarm.data.model.CustomRingtone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class RingtoneRepository private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _customRingtones = MutableStateFlow<List<CustomRingtone>>(emptyList())
    val customRingtones: StateFlow<List<CustomRingtone>> = _customRingtones.asStateFlow()

    init {
        loadCustomRingtones()
    }

    private fun loadCustomRingtones() {
        val json = prefs.getString(KEY_CUSTOM_RINGTONES, null)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<CustomRingtone>>() {}.type
            try {
                val list: List<CustomRingtone> = gson.fromJson(json, type)
                _customRingtones.value = list
            } catch (e: Exception) {
                _customRingtones.value = emptyList()
            }
        }
    }

    private fun saveCustomRingtonesToPrefs(list: List<CustomRingtone>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_CUSTOM_RINGTONES, json).apply()
    }

    fun addCustomSoundFromUri(uri: Uri): CustomRingtone? {
        try {
            val displayName = getFileNameFromUri(uri) ?: "Custom Sound ${System.currentTimeMillis() % 1000}"
            val customDir = File(appContext.filesDir, "custom_ringtones")
            if (!customDir.exists()) {
                customDir.mkdirs()
            }

            val uniqueId = UUID.randomUUID().toString()
            val destFile = File(customDir, "${uniqueId}_$displayName")

            appContext.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            val ringtone = CustomRingtone(
                id = uniqueId,
                name = displayName.replace(Regex("\\.[^.]+$"), ""), // Clean extension for pretty display
                uriOrPath = destFile.absolutePath,
                isBuiltIn = false
            )

            val current = _customRingtones.value.toMutableList()
            current.add(0, ringtone)
            _customRingtones.value = current
            saveCustomRingtonesToPrefs(current)

            return ringtone
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun deleteCustomRingtone(id: String) {
        val current = _customRingtones.value.toMutableList()
        val target = current.find { it.id == id }
        if (target != null) {
            try {
                val file = File(target.uriOrPath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            current.remove(target)
            _customRingtones.value = current
            saveCustomRingtonesToPrefs(current)
        }
    }

    private fun getFileNameFromUri(uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        name = cursor.getString(index)
                    }
                }
            }
        }
        if (name == null) {
            val path = uri.path
            val cut = path?.lastIndexOf('/')
            if (cut != null && cut != -1) {
                name = path.substring(cut + 1)
            }
        }
        return name
    }

    companion object {
        private const val PREF_NAME = "essence_ringtone_prefs"
        private const val KEY_CUSTOM_RINGTONES = "key_custom_ringtones_list"

        @Volatile
        private var INSTANCE: RingtoneRepository? = null

        fun getInstance(context: Context): RingtoneRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = RingtoneRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
