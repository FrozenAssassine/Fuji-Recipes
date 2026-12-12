package com.example.data.model

data class RecipeSettings(
    val grainEffect: String = "Aus",               // Aus, Schwach, Stark
    val grainSize: String = "Klein",               // Klein, Groß (X-Trans IV/V)
    val colorChromeEffect: String = "Aus",         // Aus, Schwach, Stark (X-Trans IV/V)
    val colorChromeFxBlue: String = "Aus",         // Aus, Schwach, Stark (X-Trans IV/V)
    val smoothSkinEffect: String = "Aus",          // Aus, Schwach, Stark (X-Trans IV/V)
    val whiteBalance: String = "Auto",             // Auto, Tageslicht, Schatten, Leuchtstoff 1, Leuchtstoff 2, Leuchtstoff 3, Glühlampe, Farbtemperatur, Custom
    val wbColorTempK: Int = 5600,                  // e.g. 2500 - 10000
    val wbShiftRed: Int = 0,                       // -9 to +9
    val wbShiftBlue: Int = 0,                      // -9 to +9
    val dynamicRange: String = "DR200",            // DR100, DR200, DR400, Auto
    val highlightTone: Float = 0f,                 // -2.0 to +4.0 (e.g. -1, 0, +1, +2, +3, +4)
    val shadowTone: Float = 0f,                    // -2.0 to +4.0
    val color: Int = 0,                            // -4 to +4
    val sharpness: Int = 0,                        // -4 to +4
    val noiseReduction: Int = 0,                   // -4 to +4
    val clarity: Int = 0,                          // -5 to +5 (X-Trans IV/V)
    val monochromaticColorWc: Int = 0,             // Warm/Cool -18 to +18
    val monochromaticColorMg: Int = 0,             // Magenta/Green -18 to +18
    val isoMin: String = "Auto",                   // e.g. "Auto (up to 6400)" or "ISO 160-3200"
    val exposureCompensation: String = "0"         // e.g. "+1/3 bis +2/3"
)
