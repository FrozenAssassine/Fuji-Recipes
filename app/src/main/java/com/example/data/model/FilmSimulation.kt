package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class FilmSimulation(
    val displayName: String,
    val badgeBgColorHex: Long,
    val badgeTextColorHex: Long,
    val minSensor: SensorGeneration,
    val description: String
) {
    PROVIA("Provia / Standard", 0xFF2C3E50, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Allround Standard-Farbwiedergabe mit natürlichen Tönen."),
    VELVIA("Velvia / Vivid", 0xFFC0392B, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Hohe Sättigung und kräftige Kontraste für Landschaft & Natur."),
    ASTIA("Astia / Soft", 0xFFE67E22, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Weiche Hauttöne und sanfte Kontraste für Porträts."),
    CLASSIC_CHROME("Classic Chrome", 0xFF7F8C8D, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Gedämpfte Farben und tiefe Schatten – der zeitlose Reportage-Look."),
    PRO_NEG_HI("PRO Neg. Hi", 0xFF16A085, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Leicht erhöhter Kontrast mit flachen Hauttönen für Mode & Studio."),
    PRO_NEG_STD("PRO Neg. Std", 0xFF2980B9, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Flaches Profil mit neutralen Farben für maximale Nachbearbeitung."),
    CLASSIC_NEG("Classic Neg.", 0xFFD35400, 0xFFFFFFFF, SensorGeneration.X_TRANS_IV, "Hoher Kontrast mit satten analogen Fujicolor-Print-Farben."),
    NOSTALGIC_NEG("Nostalgic Neg.", 0xFFB7950B, 0xFFFFFFFF, SensorGeneration.X_TRANS_V, "Warme Gelbtöne im Highlight und sanfte Schatten im 70er-Jahre-Stil."),
    REALA_ACE("Reala Ace", 0xFF8E44AD, 0xFFFFFFFF, SensorGeneration.X_TRANS_V, "Akkurate Farbwiedergabe mit harten Gradationsstufen."),
    ETERNA("Eterna / Cinema", 0xFF34495E, 0xFFFFFFFF, SensorGeneration.X_TRANS_IV, "Geringe Sättigung und weicher Kontrast für cinematisches Filmgefühl."),
    ETERNA_BLEACH_BYPASS("Eterna Bleach Bypass", 0xFF4A6572, 0xFFFFFFFF, SensorGeneration.X_TRANS_IV, "Sehr geringe Sättigung bei extrem hohem Kontrast (Bleichauslassung)."),
    ACROS("Acros", 0xFF1E272C, 0xFFFFFFFF, SensorGeneration.X_TRANS_III, "Tiefes, feinkörniges Schwarzweiß mit erweiterter Tonalität."),
    ACROS_YE("Acros + Ye Filter", 0xFF2C3E50, 0xFFFFFFFF, SensorGeneration.X_TRANS_III, "Acros mit Gelbfilter – dunkelt blauen Himmel leicht ab."),
    ACROS_R("Acros + R Filter", 0xFF8E44AD, 0xFFFFFFFF, SensorGeneration.X_TRANS_III, "Acros mit Rotfilter – starker Wolkenkontrast & dramatische Landschaft."),
    ACROS_G("Acros + G Filter", 0xFF27AE60, 0xFFFFFFFF, SensorGeneration.X_TRANS_III, "Acros mit Grünfilter – hellt Hauttöne & Laub sanft auf."),
    MONOCHROME("Monochrome", 0xFF34495E, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Standard Schwarzweiß-Simulation."),
    MONOCHROME_YE("Monochrome + Ye", 0xFF34495E, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Monochrome mit Gelbfilter."),
    MONOCHROME_R("Monochrome + R", 0xFF34495E, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Monochrome mit Rotfilter."),
    MONOCHROME_G("Monochrome + G", 0xFF34495E, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Monochrome mit Grünfilter."),
    SEPIA("Sepia", 0xFF6E2C00, 0xFFFFFFFF, SensorGeneration.EXR_CMOS_XTRANS_I_II, "Warmes Sepia-Tonungsprofil.");

    val badgeBgColor: Color get() = Color(badgeBgColorHex)
    val badgeTextColor: Color get() = Color(badgeTextColorHex)

    fun isAvailableFor(sensor: SensorGeneration): Boolean {
        return sensor.ordinal >= minSensor.ordinal
    }
}
