package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.FilmSimulation
import com.example.data.model.RecipeSettings
import com.example.data.model.SensorGeneration
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RecipeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromSensorGeneration(sensor: SensorGeneration): String = sensor.name

    @TypeConverter
    fun toSensorGeneration(name: String): SensorGeneration = runCatching {
        SensorGeneration.valueOf(name)
    }.getOrDefault(SensorGeneration.X_TRANS_III)

    @TypeConverter
    fun fromFilmSimulation(simulation: FilmSimulation): String = simulation.name

    @TypeConverter
    fun toFilmSimulation(name: String): FilmSimulation = runCatching {
        FilmSimulation.valueOf(name)
    }.getOrDefault(FilmSimulation.CLASSIC_CHROME)

    @TypeConverter
    fun fromRecipeSettings(settings: RecipeSettings): String = gson.toJson(settings)

    @TypeConverter
    fun toRecipeSettings(json: String): RecipeSettings = runCatching {
        gson.fromJson(json, RecipeSettings::class.java)
    }.getOrDefault(RecipeSettings())

    @TypeConverter
    fun fromStringList(list: List<String>): String = gson.toJson(list)

    @TypeConverter
    fun toStringList(json: String): List<String> = runCatching {
        val type = object : TypeToken<List<String>>() {}.type
        gson.fromJson<List<String>>(json, type)
    }.getOrDefault(emptyList())
}
