package com.radillo.playerwave.core.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Preferencias generales de la aplicación (SharedPreferences). */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Tiñe el acento de la interfaz con el color dominante de la carátula en reproducción. */
    val artworkColors: Boolean = true,
    /**
     * Dibuja la línea de tiempo de la canción como la gráfica de su sonido. Apagado: barra lisa, y
     * no se analiza el audio para dibujarla (menos trabajo en equipos modestos).
     */
    val waveformSeek: Boolean = true,
    /**
     * Fuerza la orientación horizontal (pantallas de coche). `null` = según el dispositivo
     * (horizontal fija si no hay acelerómetro o el sistema está en modo coche).
     */
    val lockLandscape: Boolean? = null,
)

