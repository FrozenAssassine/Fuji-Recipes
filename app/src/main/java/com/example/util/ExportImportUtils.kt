package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.Recipe
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ExportImportUtils {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    /**
     * Formats a Recipe into a clean plain text string suitable for WhatsApp or Messaging.
     */
    fun formatRecipeForWhatsApp(recipe: Recipe): String {
        val s = recipe.settings
        val sb = StringBuilder()
        sb.append("📸 FUJIFILM REZEPT: ").append(recipe.title).append("\n")
        sb.append("══════════════════════════════════\n")
        sb.append("Sensor: ").append(recipe.sensorGeneration.displayName).append("\n")
        sb.append("Film-Simulation: ").append(recipe.baseSimulation.displayName).append("\n\n")

        sb.append("⚙️ EINSTELLUNGEN:\n")

        if (recipe.sensorGeneration.supportsGrainEffect) {
            val grainStr = if (recipe.sensorGeneration.supportsGrainSize && s.grainEffect != "Aus") {
                "${s.grainEffect} (${s.grainSize})"
            } else {
                s.grainEffect
            }
            sb.append("• Körnung (Grain): ").append(grainStr).append("\n")
        }

        if (recipe.sensorGeneration.supportsColorChromeEffect && s.colorChromeEffect != "Aus") {
            sb.append("• Color Chrome Effect: ").append(s.colorChromeEffect).append("\n")
        }
        if (recipe.sensorGeneration.supportsColorChromeFxBlue && s.colorChromeFxBlue != "Aus") {
            sb.append("• Color Chrome FX Blue: ").append(s.colorChromeFxBlue).append("\n")
        }
        if (recipe.sensorGeneration.supportsSmoothSkin && s.smoothSkinEffect != "Aus") {
            sb.append("• Smooth Skin Effect: ").append(s.smoothSkinEffect).append("\n")
        }

        val wbStr = if (s.whiteBalance == "Farbtemperatur") "${s.wbColorTempK}K" else s.whiteBalance
        val wbShift = "R: ${if (s.wbShiftRed >= 0) "+${s.wbShiftRed}" else s.wbShiftRed}, B: ${if (s.wbShiftBlue >= 0) "+${s.wbShiftBlue}" else s.wbShiftBlue}"
        sb.append("• Weißabgleich (WB): ").append(wbStr).append(" (").append(wbShift).append(")\n")

        sb.append("• Dynamikbereich (DR): ").append(s.dynamicRange).append("\n")

        val hlStr = if (s.highlightTone >= 0) "+${s.highlightTone.toInt()}" else "${s.highlightTone.toInt()}"
        val shStr = if (s.shadowTone >= 0) "+${s.shadowTone.toInt()}" else "${s.shadowTone.toInt()}"
        sb.append("• Lichter / Highlights: ").append(hlStr).append("\n")
        sb.append("• Schatten / Shadows: ").append(shStr).append("\n")

        val colStr = if (s.color >= 0) "+${s.color}" else "${s.color}"
        sb.append("• Farbe / Color: ").append(colStr).append("\n")

        val shpStr = if (s.sharpness >= 0) "+${s.sharpness}" else "${s.sharpness}"
        sb.append("• Schärfe / Sharpness: ").append(shpStr).append("\n")

        val nrStr = if (s.noiseReduction >= 0) "+${s.noiseReduction}" else "${s.noiseReduction}"
        sb.append("• Rauschreduktion / NR: ").append(nrStr).append("\n")

        if (recipe.sensorGeneration.supportsClarity && s.clarity != 0) {
            val clrStr = if (s.clarity >= 0) "+${s.clarity}" else "${s.clarity}"
            sb.append("• Klarheit / Clarity: ").append(clrStr).append("\n")
        }

        if (recipe.sensorGeneration.supportsMonochromaticColor && (s.monochromaticColorWc != 0 || s.monochromaticColorMg != 0)) {
            sb.append("• S/W-Tönung: WC: ${s.monochromaticColorWc}, MG: ${s.monochromaticColorMg}\n")
        }

        if (s.isoMin.isNotBlank()) {
            sb.append("• ISO: ").append(s.isoMin).append("\n")
        }
        if (s.exposureCompensation.isNotBlank()) {
            sb.append("• Belichtung: ").append(s.exposureCompensation).append("\n")
        }

        if (recipe.recommendedFor.isNotBlank()) {
            sb.append("\n💡 EMPFOHLEN FÜR:\n").append(recipe.recommendedFor).append("\n")
        }
        if (recipe.notes.isNotBlank()) {
            sb.append("\n📝 NOTIZEN:\n").append(recipe.notes).append("\n")
        }

        sb.append("\n---\nGesendet über Fuji Recipes App 📷")
        return sb.toString()
    }

    /**
     * Share text via Android Share Sheet (e.g. WhatsApp, Email, Notes).
     */
    fun shareText(context: Context, text: String, title: String = "Rezept teilen") {
        try {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Converts a single recipe or list of recipes to JSON.
     */
    fun recipeToJson(recipe: Recipe): String = gson.toJson(recipe)

    fun recipeListToJson(recipes: List<Recipe>): String = gson.toJson(recipes)

    fun jsonToRecipe(json: String): Recipe? {
        return try {
            gson.fromJson(json, Recipe::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun jsonToRecipeList(json: String): List<Recipe> {
        return try {
            val type = object : TypeToken<List<Recipe>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Creates a ZIP file containing recipes.json and any image files referenced by the recipes.
     * Returns the Uri of the created zip file using FileProvider.
     */
    fun exportToZip(context: Context, recipes: List<Recipe>): File? {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val zipFile = File(exportDir, "fuji_recipes_backup_${System.currentTimeMillis()}.zip")
            
            FileOutputStream(zipFile).use { fos ->
                ZipOutputStream(fos).use { zos ->
                    // 1. Add recipes.json
                    val jsonString = recipeListToJson(recipes)
                    val jsonEntry = ZipEntry("recipes.json")
                    zos.putNextEntry(jsonEntry)
                    zos.write(jsonString.toByteArray())
                    zos.closeEntry()

                    // 2. Add sample images if they exist
                    val addedImages = mutableSetOf<String>()
                    recipes.forEach { recipe ->
                        recipe.sampleImages.forEach { imagePath ->
                            val imgFile = File(imagePath)
                            if (imgFile.exists() && imgFile.isFile && !addedImages.contains(imgFile.name)) {
                                addedImages.add(imgFile.name)
                                val imgEntry = ZipEntry("images/${imgFile.name}")
                                zos.putNextEntry(imgEntry)
                                FileInputStream(imgFile).use { fis ->
                                    fis.copyTo(zos)
                                }
                                zos.closeEntry()
                            }
                        }
                    }
                }
            }
            zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Shares a ZIP file via FileProvider.
     */
    fun shareZipFile(context: Context, zipFile: File) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val contentUri: Uri = FileProvider.getUriForFile(context, authority, zipFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, "Backup als ZIP teilen").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Imports recipes and images from an input stream of a ZIP file.
     */
    fun importFromZip(context: Context, inputStream: java.io.InputStream): List<Recipe> {
        var importedJson = ""
        val imageMap = mutableMapOf<String, String>() // filename to new local path
        val imagesDir = File(context.filesDir, "recipe_images").apply { mkdirs() }

        try {
            ZipInputStream(inputStream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        if (entry.name == "recipes.json" || entry.name.endsWith("/recipes.json")) {
                            importedJson = zis.bufferedReader().readText()
                        } else if (entry.name.startsWith("images/")) {
                            val fileName = File(entry.name).name
                            val destFile = File(imagesDir, "${System.currentTimeMillis()}_$fileName")
                            FileOutputStream(destFile).use { fos ->
                                zis.copyTo(fos)
                            }
                            imageMap[fileName] = destFile.absolutePath
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            if (importedJson.isNotBlank()) {
                val rawRecipes = jsonToRecipeList(importedJson)
                // Update image paths to local copied image paths
                return rawRecipes.map { recipe ->
                    val updatedImages = recipe.sampleImages.map { oldPath ->
                        val fileName = File(oldPath).name
                        imageMap[fileName] ?: oldPath
                    }
                    recipe.copy(id = 0, sampleImages = updatedImages) // Reset ID for new insert
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return emptyList()
    }
}
