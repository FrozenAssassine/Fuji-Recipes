package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.FilmSimulation
import com.example.data.model.Recipe
import com.example.data.model.RecipeSettings
import com.example.data.model.SensorGeneration
import com.example.repository.RecipeRepository
import com.example.util.ExportImportUtils
import com.example.util.QrCodeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class RecipeFilterState(
    val searchQuery: String = "",
    val selectedSensor: SensorGeneration? = null,
    val selectedSimulation: FilmSimulation? = null,
    val favoritesOnly: Boolean = false,
    val selectedTag: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RecipeRepository
    private val prefs = application.getSharedPreferences("fuji_recipes_prefs", Context.MODE_PRIVATE)

    // User Default Camera Sensor (e.g. X-Trans III X-T20)
    val userDefaultSensor = MutableStateFlow(getDefaultSensorFromPrefs())

    val filterState = MutableStateFlow(RecipeFilterState())

    val allRecipesState: StateFlow<List<Recipe>>

    val filteredRecipes: StateFlow<List<Recipe>>

    // Dialog state for QR Code
    val activeQrRecipe = MutableStateFlow<Recipe?>(null)
    val showQrScannerDialog = MutableStateFlow(false)
    val snackbarMessage = MutableStateFlow<String?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RecipeRepository(application, database.recipeDao())

        viewModelScope.launch {
            repository.checkAndPreloadData()
        }

        allRecipesState = repository.allRecipes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        filteredRecipes = combine(allRecipesState, filterState) { recipes, filter ->
            recipes.filter { recipe ->
                val matchesSearch = filter.searchQuery.isBlank() ||
                        recipe.title.contains(filter.searchQuery, ignoreCase = true) ||
                        recipe.notes.contains(filter.searchQuery, ignoreCase = true) ||
                        recipe.tags.any { it.contains(filter.searchQuery, ignoreCase = true) }

                val matchesSensor = filter.selectedSensor == null || recipe.sensorGeneration == filter.selectedSensor

                val matchesSimulation = filter.selectedSimulation == null || recipe.baseSimulation == filter.selectedSimulation

                val matchesFavorite = !filter.favoritesOnly || recipe.isFavorite

                val matchesTag = filter.selectedTag == null || recipe.tags.contains(filter.selectedTag)

                matchesSearch && matchesSensor && matchesSimulation && matchesFavorite && matchesTag
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private fun getDefaultSensorFromPrefs(): SensorGeneration {
        val name = prefs.getString("user_default_sensor", SensorGeneration.X_TRANS_III.name)
        return runCatching { SensorGeneration.valueOf(name!!) }.getOrDefault(SensorGeneration.X_TRANS_III)
    }

    fun setUserDefaultSensor(sensor: SensorGeneration) {
        userDefaultSensor.value = sensor
        prefs.edit().putString("user_default_sensor", sensor.name).apply()
        showSnackbar("Standard-Sensor geändert zu: ${sensor.displayName}")
    }

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    suspend fun getRecipeById(id: Long): Recipe? {
        return repository.getRecipeById(id)
    }

    fun setSensorFilter(sensor: SensorGeneration?) {
        filterState.value = filterState.value.copy(selectedSensor = sensor)
    }

    fun setSimulationFilter(simulation: FilmSimulation?) {
        filterState.value = filterState.value.copy(selectedSimulation = simulation)
    }

    fun toggleFavoritesFilter() {
        filterState.value = filterState.value.copy(favoritesOnly = !filterState.value.favoritesOnly)
    }

    fun setTagFilter(tag: String?) {
        filterState.value = filterState.value.copy(selectedTag = if (filterState.value.selectedTag == tag) null else tag)
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
            showSnackbar("\"${recipe.title}\" gelöscht.")
        }
    }

    fun saveRecipe(
        id: Long,
        title: String,
        sensor: SensorGeneration,
        baseSimulation: FilmSimulation,
        settings: RecipeSettings,
        notes: String,
        recommendedFor: String,
        sampleImages: List<String>,
        isFavorite: Boolean,
        tags: List<String>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val recipe = Recipe(
                id = id,
                title = title.ifBlank { "Unbenanntes Rezept" },
                sensorGeneration = sensor,
                baseSimulation = baseSimulation,
                settings = settings,
                notes = notes,
                recommendedFor = recommendedFor,
                sampleImages = sampleImages,
                isFavorite = isFavorite,
                tags = tags
            )
            repository.saveRecipe(recipe)
            showSnackbar("Rezept \"${recipe.title}\" gespeichert!")
            onSuccess()
        }
    }

    fun addSampleImageUri(uri: Uri, currentImages: List<String>, onUpdated: (List<String>) -> Unit) {
        addSampleImageUris(listOf(uri), currentImages, onUpdated)
    }

    fun addSampleImageUris(uris: List<Uri>, currentImages: List<String>, onUpdated: (List<String>) -> Unit) {
        viewModelScope.launch {
            val newPaths = mutableListOf<String>()
            for (uri in uris) {
                val localPath = repository.saveSampleImageFromUri(uri)
                if (localPath != null) {
                    newPaths.add(localPath)
                }
            }
            if (newPaths.isNotEmpty()) {
                onUpdated(currentImages + newPaths)
            } else {
                showSnackbar("Bilder konnten nicht gespeichert werden.")
            }
        }
    }

    fun showQrCode(recipe: Recipe) {
        activeQrRecipe.value = recipe
    }

    fun hideQrCode() {
        activeQrRecipe.value = null
    }

    fun shareWhatsApp(recipe: Recipe, context: Context = getApplication()) {
        val formatted = ExportImportUtils.formatRecipeForWhatsApp(recipe)
        ExportImportUtils.shareText(context, formatted, "Rezept über WhatsApp/Nachrichten teilen")
    }

    fun exportSingleRecipeJson(recipe: Recipe, context: Context = getApplication()) {
        val json = ExportImportUtils.recipeToJson(recipe)
        ExportImportUtils.shareText(context, json, "Rezept-JSON teilen")
    }

    fun exportZipBackup(context: Context = getApplication()) {
        viewModelScope.launch {
            val recipes = allRecipesState.value
            val zipFile = ExportImportUtils.exportToZip(context, recipes)
            if (zipFile != null) {
                ExportImportUtils.shareZipFile(context, zipFile)
            } else {
                showSnackbar("Fehler beim Erstellen des ZIP-Backups.")
            }
        }
    }

    fun importFromZipUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val imported = ExportImportUtils.importFromZip(getApplication(), inputStream)
                    if (imported.isNotEmpty()) {
                        repository.importRecipes(imported)
                        showSnackbar("${imported.size} Rezepte erfolgreich aus ZIP importiert!")
                    } else {
                        showSnackbar("Keine Rezepte in ZIP-Datei gefunden.")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showSnackbar("Fehler beim Importieren der ZIP-Datei.")
            }
        }
    }

    fun importFromJsonString(json: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val single = ExportImportUtils.jsonToRecipe(json)
            if (single != null) {
                repository.saveRecipe(single.copy(id = 0))
                showSnackbar("Rezept \"${single.title}\" importiert!")
                onSuccess()
                return@launch
            }
            val list = ExportImportUtils.jsonToRecipeList(json)
            if (list.isNotEmpty()) {
                repository.importRecipes(list)
                showSnackbar("${list.size} Rezepte importiert!")
                onSuccess()
            } else {
                showSnackbar("Ungültiges JSON-Format.")
            }
        }
    }

    fun showSnackbar(msg: String) {
        snackbarMessage.value = msg
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }
}
