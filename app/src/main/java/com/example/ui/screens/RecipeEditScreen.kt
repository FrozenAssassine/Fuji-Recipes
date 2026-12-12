package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.FilmSimulation
import com.example.data.model.Recipe
import com.example.data.model.RecipeSettings
import com.example.data.model.SensorGeneration
import com.example.ui.components.ImageViewerDialog
import com.example.ui.viewmodel.MainViewModel
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditScreen(
    recipeId: Long,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val defaultUserSensor by viewModel.userDefaultSensor.collectAsState()

    var existingRecipe by remember { mutableStateOf<Recipe?>(null) }

    // Form fields
    var title by remember { mutableStateOf("") }
    var selectedSensor by remember { mutableStateOf(defaultUserSensor) }
    var selectedSimulation by remember { mutableStateOf(FilmSimulation.CLASSIC_CHROME) }
    var notes by remember { mutableStateOf("") }
    var recommendedFor by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var sampleImages by remember { mutableStateOf<List<String>>(emptyList()) }

    // Settings fields
    var grainEffect by remember { mutableStateOf("Aus") }
    var grainSize by remember { mutableStateOf("Klein") }
    var colorChromeEffect by remember { mutableStateOf("Aus") }
    var colorChromeFxBlue by remember { mutableStateOf("Aus") }
    var smoothSkinEffect by remember { mutableStateOf("Aus") }

    var whiteBalance by remember { mutableStateOf("Auto") }
    var wbColorTempK by remember { mutableFloatStateOf(5600f) }
    var wbShiftRed by remember { mutableIntStateOf(0) }
    var wbShiftBlue by remember { mutableIntStateOf(0) }

    var dynamicRange by remember { mutableStateOf("DR200") }
    var highlightTone by remember { mutableFloatStateOf(0f) }
    var shadowTone by remember { mutableFloatStateOf(0f) }
    var color by remember { mutableIntStateOf(0) }
    var sharpness by remember { mutableIntStateOf(0) }
    var noiseReduction by remember { mutableIntStateOf(0) }
    var clarity by remember { mutableIntStateOf(0) }
    var monoWc by remember { mutableIntStateOf(0) }
    var monoMg by remember { mutableIntStateOf(0) }

    var isoMin by remember { mutableStateOf("Auto") }
    var exposureCompensation by remember { mutableStateOf("+1/3") }

    // Load existing recipe if editing
    LaunchedEffect(recipeId) {
        if (recipeId != 0L) {
            val r = viewModel.getRecipeById(recipeId)
            if (r != null) {
                existingRecipe = r
                title = r.title
                selectedSensor = r.sensorGeneration
                selectedSimulation = r.baseSimulation
                notes = r.notes
                recommendedFor = r.recommendedFor
                isFavorite = r.isFavorite
                sampleImages = r.sampleImages

                val s = r.settings
                grainEffect = s.grainEffect
                grainSize = s.grainSize
                colorChromeEffect = s.colorChromeEffect
                colorChromeFxBlue = s.colorChromeFxBlue
                smoothSkinEffect = s.smoothSkinEffect

                whiteBalance = s.whiteBalance
                wbColorTempK = s.wbColorTempK.toFloat()
                wbShiftRed = s.wbShiftRed
                wbShiftBlue = s.wbShiftBlue

                dynamicRange = s.dynamicRange
                highlightTone = s.highlightTone
                shadowTone = s.shadowTone
                color = s.color
                sharpness = s.sharpness
                noiseReduction = s.noiseReduction
                clarity = s.clarity
                monoWc = s.monochromaticColorWc
                monoMg = s.monochromaticColorMg

                isoMin = s.isoMin
                exposureCompensation = s.exposureCompensation
            }
        }
    }

    // Photo picker launcher for multiple photos
    var viewImageIndex by remember { mutableStateOf<Int?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addSampleImageUris(uris, sampleImages) { updatedList ->
                sampleImages = updatedList
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (recipeId == 0L) "Neues Rezept" else "Rezept bearbeiten")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Abbrechen")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val settings = RecipeSettings(
                                grainEffect = grainEffect,
                                grainSize = grainSize,
                                colorChromeEffect = colorChromeEffect,
                                colorChromeFxBlue = colorChromeFxBlue,
                                smoothSkinEffect = smoothSkinEffect,
                                whiteBalance = whiteBalance,
                                wbColorTempK = wbColorTempK.toInt(),
                                wbShiftRed = wbShiftRed,
                                wbShiftBlue = wbShiftBlue,
                                dynamicRange = dynamicRange,
                                highlightTone = highlightTone,
                                shadowTone = shadowTone,
                                color = color,
                                sharpness = sharpness,
                                noiseReduction = noiseReduction,
                                clarity = clarity,
                                monochromaticColorWc = monoWc,
                                monochromaticColorMg = monoMg,
                                isoMin = isoMin,
                                exposureCompensation = exposureCompensation
                            )

                            viewModel.saveRecipe(
                                id = recipeId,
                                title = title,
                                sensor = selectedSensor,
                                baseSimulation = selectedSimulation,
                                settings = settings,
                                notes = notes,
                                recommendedFor = recommendedFor,
                                sampleImages = sampleImages,
                                isFavorite = isFavorite,
                                tags = emptyList(),
                                onSuccess = onNavigateBack
                            )
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_recipe_button")
                    ) {
                        Text("Speichern")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Recipe Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Rezept Name *") },
                placeholder = { Text("z.B. Kodak Portra 400") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipe_title_input")
            )

            // Sensor Generation Selector
            Text(
                text = "1. Kamera / Sensor Generation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            var sensorExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = sensorExpanded,
                onExpandedChange = { sensorExpanded = !sensorExpanded }
            ) {
                OutlinedTextField(
                    value = "${selectedSensor.displayName} (${selectedSensor.exampleCameras})",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Sensor Generation") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sensorExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                )

                ExposedDropdownMenu(
                    expanded = sensorExpanded,
                    onDismissRequest = { sensorExpanded = false }
                ) {
                    SensorGeneration.entries.forEach { sensor ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(sensor.displayName, fontWeight = FontWeight.Bold)
                                    Text(sensor.exampleCameras, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            },
                            onClick = {
                                selectedSensor = sensor
                                // Adjust simulation if current simulation isn't available for this sensor
                                if (!selectedSimulation.isAvailableFor(sensor)) {
                                    selectedSimulation = FilmSimulation.CLASSIC_CHROME
                                }
                                sensorExpanded = false
                            }
                        )
                    }
                }
            }

            // Film Simulation Selector (Filtered by sensor!)
            Text(
                text = "2. Base Film Simulation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            var simExpanded by remember { mutableStateOf(false) }
            val availableSimulations = remember(selectedSensor) {
                FilmSimulation.entries.filter { it.isAvailableFor(selectedSensor) }
            }

            ExposedDropdownMenuBox(
                expanded = simExpanded,
                onExpandedChange = { simExpanded = !simExpanded }
            ) {
                OutlinedTextField(
                    value = selectedSimulation.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Film-Simulation") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = simExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                )

                ExposedDropdownMenu(
                    expanded = simExpanded,
                    onDismissRequest = { simExpanded = false }
                ) {
                    availableSimulations.forEach { sim ->
                        DropdownMenuItem(
                            text = { Text(sim.displayName) },
                            onClick = {
                                selectedSimulation = sim
                                simExpanded = false
                            }
                        )
                    }
                }
            }

            // Info badge if X-Trans III or EXR selected
            if (!selectedSensor.supportsClarity) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hinweis: Für ${selectedSensor.displayName} werden nur passende Optionen angezeigt (z.B. keine Klarheit/Color Chrome FX Blue).",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // 3. Parameters Form Section
            Text(
                text = "3. Einstellungen (Parameter)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Grain Section
            if (selectedSensor.supportsGrainEffect) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Körnung (Grain Effect)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Aus", "Schwach", "Stark").forEach { mode ->
                                FilterChip(
                                    selected = grainEffect == mode,
                                    onClick = { grainEffect = mode },
                                    label = { Text(mode) }
                                )
                            }
                        }

                        if (selectedSensor.supportsGrainSize && grainEffect != "Aus") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Korngröße (Grain Size)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Klein", "Groß").forEach { size ->
                                    FilterChip(
                                        selected = grainSize == size,
                                        onClick = { grainSize = size },
                                        label = { Text(size) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Color Chrome Effects (X-Trans IV & V)
            if (selectedSensor.supportsColorChromeEffect) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Color Chrome Effect", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Aus", "Schwach", "Stark").forEach { mode ->
                                FilterChip(
                                    selected = colorChromeEffect == mode,
                                    onClick = { colorChromeEffect = mode },
                                    label = { Text(mode) }
                                )
                            }
                        }

                        if (selectedSensor.supportsColorChromeFxBlue) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Color Chrome FX Blue", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Aus", "Schwach", "Stark").forEach { mode ->
                                    FilterChip(
                                        selected = colorChromeFxBlue == mode,
                                        onClick = { colorChromeFxBlue = mode },
                                        label = { Text(mode) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // White Balance & Shift
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Weißabgleich (White Balance)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    val wbOptions = listOf(
                        "Auto",
                        "Custom 1",
                        "Custom 2",
                        "Custom 3",
                        "Farbtemperatur (2500K - 10000K)",
                        "Daylight (Tageslicht)",
                        "Shade (Schatten)",
                        "Fluorescent 1 (Leuchtstoff 1)",
                        "Fluorescent 2 (Leuchtstoff 2)",
                        "Fluorescent 3 (Leuchtstoff 3)",
                        "Incandescent (Glühlampe)",
                        "Underwater (Unterwasser)"
                    )
                    var wbExpanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = wbExpanded,
                        onExpandedChange = { wbExpanded = !wbExpanded }
                    ) {
                        OutlinedTextField(
                            value = whiteBalance,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("WB Modus") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = wbExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = wbExpanded,
                            onDismissRequest = { wbExpanded = false }
                        ) {
                            wbOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        whiteBalance = option
                                        wbExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (whiteBalance.startsWith("Farbtemperatur") || whiteBalance == "Color Temperature") {
                        Spacer(modifier = Modifier.height(8.dp))
                        val tempInt = ((wbColorTempK / 100f).roundToInt() * 100).coerceIn(2500, 10000)
                        Text("Farbtemperatur: ${tempInt}K", fontSize = 13.sp)
                        Slider(
                            value = wbColorTempK,
                            onValueChange = {
                                wbColorTempK = ((it / 100f).roundToInt() * 100f).coerceIn(2500f, 10000f)
                            },
                            valueRange = 2500f..10000f,
                            steps = 74
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("WB Shift Red (Rot): ${if (wbShiftRed >= 0) "+$wbShiftRed" else wbShiftRed}", fontSize = 13.sp)
                    Slider(
                        value = wbShiftRed.toFloat(),
                        onValueChange = { wbShiftRed = it.roundToInt() },
                        valueRange = -9f..9f,
                        steps = 17
                    )

                    Text("WB Shift Blue (Blau): ${if (wbShiftBlue >= 0) "+$wbShiftBlue" else wbShiftBlue}", fontSize = 13.sp)
                    Slider(
                        value = wbShiftBlue.toFloat(),
                        onValueChange = { wbShiftBlue = it.roundToInt() },
                        valueRange = -9f..9f,
                        steps = 17
                    )
                }
            }

            // Dynamic Range & Tone Adjustments
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Dynamikbereich (Dynamic Range)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DR100", "DR200", "DR400", "Auto").forEach { dr ->
                            FilterChip(
                                selected = dynamicRange == dr,
                                onClick = { dynamicRange = dr },
                                label = { Text(dr) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Lichter (Highlight Tone): ${if (highlightTone >= 0) "+${highlightTone.toInt()}" else highlightTone.toInt()}", fontSize = 13.sp)
                    Slider(
                        value = highlightTone,
                        onValueChange = { highlightTone = it.roundToInt().toFloat() },
                        valueRange = -2f..4f,
                        steps = 5
                    )

                    Text("Schatten (Shadow Tone): ${if (shadowTone >= 0) "+${shadowTone.toInt()}" else shadowTone.toInt()}", fontSize = 13.sp)
                    Slider(
                        value = shadowTone,
                        onValueChange = { shadowTone = it.roundToInt().toFloat() },
                        valueRange = -2f..4f,
                        steps = 5
                    )

                    Text("Farbe (Color): ${if (color >= 0) "+$color" else color}", fontSize = 13.sp)
                    Slider(
                        value = color.toFloat(),
                        onValueChange = { color = it.roundToInt() },
                        valueRange = -4f..4f,
                        steps = 7
                    )

                    Text("Schärfe (Sharpness): ${if (sharpness >= 0) "+$sharpness" else sharpness}", fontSize = 13.sp)
                    Slider(
                        value = sharpness.toFloat(),
                        onValueChange = { sharpness = it.roundToInt() },
                        valueRange = -4f..4f,
                        steps = 7
                    )

                    Text("Rauschreduktion (NR): ${if (noiseReduction >= 0) "+$noiseReduction" else noiseReduction}", fontSize = 13.sp)
                    Slider(
                        value = noiseReduction.toFloat(),
                        onValueChange = { noiseReduction = it.roundToInt() },
                        valueRange = -4f..4f,
                        steps = 7
                    )

                    if (selectedSensor.supportsClarity) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Klarheit (Clarity): ${if (clarity >= 0) "+$clarity" else clarity}", fontSize = 13.sp)
                        Slider(
                            value = clarity.toFloat(),
                            onValueChange = { clarity = it.roundToInt() },
                            valueRange = -5f..5f,
                            steps = 9
                        )
                    }
                }
            }

            // ISO & Belichtungskorrektur (EV) Section
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("ISO & Belichtungskorrektur (EV)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("ISO Empfehlung:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    val isoOptions = listOf("Auto", "Auto (bis 3200)", "Auto (bis 6400)", "ISO 160", "ISO 200", "ISO 400", "ISO 800", "ISO 1600", "ISO 3200", "ISO 6400")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(isoOptions) { option ->
                            FilterChip(
                                selected = isoMin == option,
                                onClick = { isoMin = option },
                                label = { Text(option, fontSize = 11.sp) },
                                modifier = Modifier.height(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Belichtungskorrektur (EV): $exposureCompensation", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    val evOptions = listOf("-1", "-2/3", "-1/3", "0", "+1/3", "+2/3", "+1", "+1 1/3", "+1 2/3", "+2", "+2 1/3", "+2 2/3", "+3")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(evOptions) { evVal ->
                            FilterChip(
                                selected = exposureCompensation == evVal,
                                onClick = { exposureCompensation = evVal },
                                label = { Text(evVal, fontSize = 11.sp) },
                                modifier = Modifier.height(30.dp)
                            )
                        }
                    }
                }
            }

            // Recommended For & Notes
            OutlinedTextField(
                value = recommendedFor,
                onValueChange = { recommendedFor = it },
                label = { Text("Empfohlen für / Szenen") },
                placeholder = { Text("z.B. Porträts, Straßenfotografie, Neonlicht") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notizen & Tipps") },
                placeholder = { Text("z.B. Belichtung um +2/3 EV anheben für sanfte Schatten...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            )

            // Sample Photos
            Text(
                text = "4. Beispielbilder hinzufügen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Beispielbilder aus Galerie wählen (Mehrfachauswahl)")
            }

            if (sampleImages.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sampleImages.size) { index ->
                        val path = sampleImages[index]
                        Box(modifier = Modifier.size(100.dp)) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(File(path))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Vorschau",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewImageIndex = index }
                            )
                            IconButton(
                                onClick = {
                                    sampleImages = sampleImages.filterIndexed { i, _ -> i != index }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Entfernen", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                if (viewImageIndex != null) {
                    ImageViewerDialog(
                        imagePaths = sampleImages,
                        initialIndex = viewImageIndex!!,
                        onDismiss = { viewImageIndex = null }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
