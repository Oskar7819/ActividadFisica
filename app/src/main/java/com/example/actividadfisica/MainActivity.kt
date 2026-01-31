package com.example.actividadfisica

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfisica.adapter.ActivityAdapter
import com.example.actividadfisica.model.ActivitySession
import com.google.android.material.textfield.TextInputEditText

/**
 * Activity principal que muestra el formulario de registro
 * y la lista de actividades guardadas
 */
class MainActivity : AppCompatActivity() {

    // Declaración de vistas (se inicializan en onCreate)
    private lateinit var etNombreActividad: TextInputEditText
    private lateinit var etDuracion: TextInputEditText
    private lateinit var btnGuardar: Button
    private lateinit var btnSesionTiempoReal: Button
    private lateinit var rvActividades: RecyclerView

    // Adapter del RecyclerView
    private lateinit var adapter: ActivityAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializa las vistas enlazándolas con los IDs del XML
        inicializarVistas()

        // Configura el RecyclerView
        configurarRecyclerView()

        // Configura los listeners de los botones
        configurarListeners()
    }

    /**
     * Enlaza las vistas del XML con las variables de Kotlin
     */
    private fun inicializarVistas() {
        etNombreActividad = findViewById(R.id.etNombreActividad)
        etDuracion = findViewById(R.id.etDuracion)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnSesionTiempoReal = findViewById(R.id.btnSesionTiempoReal)
        rvActividades = findViewById(R.id.rvActividades)
    }

    /**
     * Configura el RecyclerView con su adapter y layout manager
     */
    private fun configurarRecyclerView() {
        // Crea el adapter
        adapter = ActivityAdapter()

        // Asigna el adapter y el layout manager al RecyclerView
        rvActividades.adapter = adapter
        rvActividades.layoutManager = LinearLayoutManager(this)
    }

    /**
     * Configura los listeners de los botones
     */
    private fun configurarListeners() {
        // Listener del botón "Guardar actividad"
        btnGuardar.setOnClickListener {
            guardarActividad()
        }

        // Listener del botón "Iniciar sesión en tiempo real"
        btnSesionTiempoReal.setOnClickListener {
            iniciarSesionTiempoReal()
        }
    }

    /**
     * Valida los campos y guarda la actividad
     */
    private fun guardarActividad() {
        // Obtiene el texto de los campos
        val nombre = etNombreActividad.text.toString().trim()
        val duracionTexto = etDuracion.text.toString().trim()

        // Validación: verifica que el nombre no esté vacío
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Por favor, escribe el nombre de la actividad",
                Toast.LENGTH_SHORT).show()
            return // Sale de la función si hay error
        }

        // Validación: verifica que la duración no esté vacía
        if (duracionTexto.isEmpty()) {
            Toast.makeText(this, "Por favor, escribe la duración en minutos",
                Toast.LENGTH_SHORT).show()
            return
        }

        // Intenta convertir la duración a número entero
        val duracion = try {
            duracionTexto.toInt()
        } catch (e: NumberFormatException) {
            // Si no es un número válido, muestra error
            Toast.makeText(this, "La duración debe ser un número válido",
                Toast.LENGTH_SHORT).show()
            return
        }

        // Validación adicional: verifica que la duración sea positiva
        if (duracion <= 0) {
            Toast.makeText(this, "La duración debe ser mayor que 0",
                Toast.LENGTH_SHORT).show()
            return
        }

        // Si todas las validaciones son correctas, crea el objeto ActivitySession
        val nuevaActividad = ActivitySession(
            nombre = nombre,
            duracion = duracion
            // fechaHora se asigna automáticamente con la fecha actual
        )

        // Añade la actividad al adapter
        adapter.addActivity(nuevaActividad)

        // Muestra un mensaje de confirmación
        Toast.makeText(this, "Actividad guardada: $nombre",
            Toast.LENGTH_SHORT).show()

        // Limpia los campos para permitir un nuevo registro
        limpiarCampos()
    }

    /**
     * Limpia los campos del formulario
     */
    private fun limpiarCampos() {
        etNombreActividad.text?.clear()
        etDuracion.text?.clear()
        etNombreActividad.requestFocus() // Pone el foco en el primer campo
    }

    /**
     * Inicia la activity de sesión en tiempo real
     * INCLUYE EXTRAS PARA DEMOSTRAR EL PASO DE DATOS ENTRE ACTIVITIES
     */
    private fun iniciarSesionTiempoReal() {
        // Crea un Intent para navegar a RealtimeActivity
        val intent = Intent(this, RealtimeActivity::class.java)

        // ====== PASO DE DATOS CON EXTRAS ======
        // Extra 1: Nombre del usuario (simulado)
        intent.putExtra("NOMBRE_USUARIO", "Usuario DAM")

        // Extra 2: Número total de actividades registradas
        intent.putExtra("TOTAL_ACTIVIDADES", adapter.getActivitiesCount())

        // Extra 3: Nombre de la última actividad (si existe)
        val ultimaActividad = adapter.getLastActivityName()
        if (ultimaActividad != null) {
            intent.putExtra("ULTIMA_ACTIVIDAD", ultimaActividad)
        }

        // Extra 4: Fecha actual en formato timestamp
        intent.putExtra("TIMESTAMP_INICIO", System.currentTimeMillis())

        // Inicia la nueva Activity con los extras
        startActivity(intent)
    }
}