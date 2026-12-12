package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SensorGeneration
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val defaultSensor by viewModel.userDefaultSensor.collectAsState()

    val zipPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importFromZipUri(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Einstellungen & Kamera") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Camera Sensor Selection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Meine Kamera / Standard-Sensor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Wähle deinen Sensor aus, damit die App automatisch passende Parameter vorauswählt (z.B. X-Trans III für deine Fujifilm X-T20):",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SensorGeneration.entries.forEach { sensor ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = defaultSensor == sensor,
                                onClick = { viewModel.setUserDefaultSensor(sensor) },
                                modifier = Modifier.testTag("sensor_radio_${sensor.name}")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(sensor.displayName, fontWeight = FontWeight.Bold)
                                Text(sensor.exampleCameras, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            // Backup & Export Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderZip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Daten-Sicherung & Import", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Exportiere alle deine Rezepte samt Beispielbildern als ZIP-Archiv, um sie zu sichern oder auf ein anderes Smartphone zu übertragen.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.exportZipBackup() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Archive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ZIP Backup Erstellen & Teilen")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { zipPickerLauncher.launch("application/zip") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Unarchive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ZIP Backup Wiederherstellen")
                    }
                }
            }

            // Sensor Differences Overview
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ℹ️ Sensor-Generationen Übersicht", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("• X-Trans III (z.B. X-T20, X-T2, X100F):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Unterstützt Acros, Grain Effect (Schwach/Stark), Highlights/Shadows (-2 bis +4), WB Shift.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("• X-Trans IV (z.B. X-T3, X-T30, X100V, X-S10):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Bringt Classic Neg., Eterna, Grain Size (Klein/Groß), Color Chrome FX Blue & Klarheit (-5 bis +5).", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("• X-Trans V (z.B. X-T5, X100VI, X-S20):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Erweitert um Nostalgic Neg. & Reala Ace mit noch präziserem Tonwert-Tuning.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
