package org.example.mykmpapp.data.prefs

import com.russhwolf.settings.Settings
//import com.russhwolf.settings.NoArgSettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer

object PromptStorage {
    private const val KEY_PROMPTS = "suggested_prompts"
    private val settings: Settings = Settings()

    fun load(): List<String>? {
        if (!settings.hasKey(KEY_PROMPTS)) return null
        val json = settings.getString(KEY_PROMPTS, "")
        if (json.isBlank()) return null
        return runCatching { Json.decodeFromString(ListSerializer(String.serializer()), json) }.getOrNull()
    }

    fun save(list: List<String>) {
        val json = Json.encodeToString(ListSerializer(String.serializer()), list)
        settings.putString(KEY_PROMPTS, json)
    }
}
