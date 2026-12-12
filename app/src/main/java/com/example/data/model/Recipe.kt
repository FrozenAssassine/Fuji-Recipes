package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sensorGeneration: SensorGeneration,
    val baseSimulation: FilmSimulation,
    val settings: RecipeSettings,
    val notes: String = "",
    val recommendedFor: String = "",
    val sampleImages: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
