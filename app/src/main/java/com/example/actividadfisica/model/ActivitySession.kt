package com.example.actividadfisica.model

import java.text.SimpleDateFormat
import java.util.*

/**
 * Clase modelo que representa una sesión de actividad física
 * Almacena la información básica de cada actividad registrada
 */
data class ActivitySession(
    val nombre: String,           // Nombre de la actividad (ej: "Correr")
    val duracion: Int,            // Duración en minutos
    val fechaHora: Date = Date()  // Fecha y hora actual por defecto
) {
    /**
     * Función auxiliar para formatear la fecha
     * Devuelve un String legible como "12/01/2026 14:30"
     */
    fun getFechaFormateada(): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formato.format(fechaHora)
    }

    /**
     * Determina el tipo de actividad según su nombre
     * Esta lógica se puede mejorar más adelante
     */
    fun getTipoActividad(): String {
        return when {
            nombre.contains("correr", ignoreCase = true) -> "Cardio"
            nombre.contains("yoga", ignoreCase = true) -> "Flexibilidad"
            nombre.contains("gimnasio", ignoreCase = true) -> "Fuerza"
            nombre.contains("caminar", ignoreCase = true) -> "Cardio ligero"
            else -> "General"
        }
    }
}