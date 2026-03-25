package com.example.iotguardian.data.source.local

import android.content.Context
import com.example.iotguardian.data.models.Component
import com.example.iotguardian.data.models.UIType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalCacheManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val gson = Gson()
    private val cacheFile = "components_cache.json"

    fun saveComponents(components: List<Component>) {
        val json = gson.toJson(components)
        context.openFileOutput(cacheFile, Context.MODE_PRIVATE).use {
            it.write(json.toByteArray())
        }
    }

    fun loadComponents(): List<Component> {
        return try {
            val json = context.openFileInput(cacheFile).bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<Component>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            getDefaultComponents()
        }
    }

    private fun getDefaultComponents(): List<Component> {
        return listOf(
            Component(
                componentId = "switch_001",
                displayName = "Main Light",
                hardwarePin = 12,
                uiType = UIType.SWITCH,
                iconName = "lightbulb",
                actionUrl = "/command/pin12"
            ),
            Component(
                componentId = "slider_001",
                displayName = "Fan Speed",
                hardwarePin = 13,
                uiType = UIType.SLIDER,
                minValue = 0,
                maxValue = 100,
                iconName = "fan",
                actionUrl = "/command/pin13"
            ),
            Component(
                componentId = "gauge_001",
                displayName = "Temperature",
                hardwarePin = 4,
                uiType = UIType.GAUGE,
                unitLabel = "°C",
                iconName = "thermostat",
                actionUrl = "/sensor/temp"
            )
        )
    }

    fun clearCache() {
        context.deleteFile(cacheFile)
    }
}