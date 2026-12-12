package com.example.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.RecipeDao
import com.example.data.model.Recipe
import com.example.data.model.SensorGeneration
import com.example.util.PreloadedRecipes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class RecipeRepository(
    private val context: Context,
    private val recipeDao: RecipeDao
) {
    val allRecipes: Flow<List<Recipe>> = recipeDao.getAllRecipes()

    suspend fun checkAndPreloadData() {
        withContext(Dispatchers.IO) {
            val existing = recipeDao.getAllRecipes().first()
            if (existing.isEmpty()) {
                val defaultRecipes = PreloadedRecipes.getInitialRecipes()
                defaultRecipes.forEach { recipe ->
                    recipeDao.insertRecipe(recipe)
                }
            }
        }
    }

    suspend fun getRecipeById(id: Long): Recipe? {
        return recipeDao.getRecipeById(id)
    }

    suspend fun saveRecipe(recipe: Recipe): Long {
        return if (recipe.id == 0L) {
            recipeDao.insertRecipe(recipe)
        } else {
            recipeDao.updateRecipe(recipe)
            recipe.id
        }
    }

    suspend fun deleteRecipe(recipe: Recipe) {
        recipeDao.deleteRecipe(recipe)
    }

    suspend fun toggleFavorite(recipe: Recipe) {
        recipeDao.updateRecipe(recipe.copy(isFavorite = !recipe.isFavorite))
    }

    /**
     * Copies an image from a content Uri into app private internal storage,
     * returning the permanent local file path.
     */
    suspend fun saveSampleImageFromUri(uri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val imagesDir = File(context.filesDir, "recipe_images").apply { mkdirs() }
                val targetFile = File(imagesDir, "sample_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(targetFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                targetFile.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun importRecipes(recipes: List<Recipe>) {
        withContext(Dispatchers.IO) {
            recipes.forEach { recipe ->
                recipeDao.insertRecipe(recipe.copy(id = 0))
            }
        }
    }
}
