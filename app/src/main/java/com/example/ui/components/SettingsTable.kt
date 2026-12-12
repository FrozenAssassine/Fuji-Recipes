package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Recipe

data class SettingItem(
    val label: String,
    val value: String,
    val isPrimary: Boolean = false
)

@Composable
fun SettingsTable(
    recipe: Recipe,
    modifier: Modifier = Modifier
) {
    val s = recipe.settings
    val sensor = recipe.sensorGeneration

    // Format values nicely
    fun fmtInt(valInt: Int): String = if (valInt > 0) "+$valInt" else "$valInt"
    fun fmtFloat(valFloat: Float): String {
        val i = valFloat.toInt()
        return if (i > 0) "+$i" else "$i"
    }

    val items = mutableListOf<SettingItem>()

    // 1. Shadows (Schatten)
    items.add(SettingItem("Schatten (Shadows)", fmtFloat(s.shadowTone), isPrimary = true))

    // 2. Highlights (Lichter)
    items.add(SettingItem("Lichter (Highlights)", fmtFloat(s.highlightTone), isPrimary = true))

    // 3. Color (Farbe)
    items.add(SettingItem("Farbe (Color)", fmtInt(s.color), isPrimary = true))

    // 4. Dynamic Range (DR)
    items.add(SettingItem("Dynamikbereich (DR)", s.dynamicRange, isPrimary = true))

    // 5. ISO & Belichtung
    val isoEv = if (s.exposureCompensation.isNotBlank()) "${s.isoMin} | EV: ${s.exposureCompensation}" else s.isoMin
    items.add(SettingItem("ISO & Belichtung", isoEv))

    // 6. Sharpness (Schärfe)
    items.add(SettingItem("Schärfe (Sharpness)", fmtInt(s.sharpness)))

    // 7. Weißabgleich & Shift
    val wbName = if (s.whiteBalance.startsWith("Farbtemperatur") || s.whiteBalance == "Farbtemperatur" || s.whiteBalance == "Color Temperature") "${s.wbColorTempK}K" else s.whiteBalance
    val rShift = if (s.wbShiftRed >= 0) "+${s.wbShiftRed}" else "${s.wbShiftRed}"
    val bShift = if (s.wbShiftBlue >= 0) "+${s.wbShiftBlue}" else "${s.wbShiftBlue}"
    items.add(SettingItem("Weißabgleich (WB)", "$wbName (R: $rShift, B: $bShift)"))

    // 8. Other parameters
    items.add(SettingItem("Rauschreduktion (NR)", fmtInt(s.noiseReduction)))

    if (sensor.supportsClarity) {
        items.add(SettingItem("Klarheit (Clarity)", fmtInt(s.clarity)))
    }

    if (sensor.supportsColorChromeEffect && s.colorChromeEffect != "Aus") {
        items.add(SettingItem("Color Chrome Effect", s.colorChromeEffect))
    }

    if (sensor.supportsColorChromeFxBlue && s.colorChromeFxBlue != "Aus") {
        items.add(SettingItem("Color Chrome FX Blue", s.colorChromeFxBlue))
    }

    if (sensor.supportsSmoothSkin && s.smoothSkinEffect != "Aus") {
        items.add(SettingItem("Smooth Skin Effect", s.smoothSkinEffect))
    }

    if (sensor.supportsMonochromaticColor && (s.monochromaticColorWc != 0 || s.monochromaticColorMg != 0)) {
        items.add(SettingItem("S/W Tönung", "WC: ${s.monochromaticColorWc} / MG: ${s.monochromaticColorMg}"))
    }

    // 9. Grain (Körnung) - Last!
    if (sensor.supportsGrainEffect) {
        val grainVal = if (sensor.supportsGrainSize && s.grainEffect != "Aus")
            "${s.grainEffect} (${s.grainSize})" else s.grainEffect
        items.add(SettingItem("Körnung (Grain)", grainVal))
    }

    // Render as a clean, bordered table card
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column {
            items.forEachIndexed { index, item ->
                val bg = if (index % 2 == 0)
                    MaterialTheme.colorScheme.surface
                else
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.label,
                        fontSize = 13.sp,
                        fontWeight = if (item.isPrimary) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (item.isPrimary) 0.95f else 0.8f)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (item.isPrimary)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.value,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isPrimary)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (index < items.size - 1) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                }
            }
        }
    }
}
