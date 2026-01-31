package com.example.actividadfisica

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

/**
 * Activity que usa el sensor acelerómetro para detectar el nivel de actividad física
 * RECIBE DATOS mediante Intent Extras desde MainActivity
 */
class RealtimeActivity : AppCompatActivity(), SensorEventListener {

    // Declaración de vistas
    private lateinit var layoutPrincipal: LinearLayout
    private lateinit var tvEstado: TextView
    private lateinit var tvIcono: TextView
    private lateinit var tvInfoSensor: TextView
    private lateinit var btnFinalizar: Button

    // Sistema de sensores de Android
    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null

    // Variables para almacenar los datos recibidos por Intent
    private var nombreUsuario: String = ""
    private var totalActividades: Int = 0
    private var ultimaActividad: String? = null
    private var timestampInicio: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_realtime)

        // ====== RECEPCIÓN DE EXTRAS DEL INTENT ======
        recibirExtras()

        // Inicializa las vistas
        inicializarVistas()

        // Inicializa el sensor
        inicializarSensor()

        // Configura el botón de finalizar
        configurarBoton()

        // Muestra los datos recibidos
        mostrarDatosRecibidos()
    }

    /**
     * Recibe y procesa los extras enviados desde MainActivity
     * Demuestra el uso de Intent.getXxxExtra()
     */
    private fun recibirExtras() {
        // Recibe el nombre del usuario (String)
        nombreUsuario = intent.getStringExtra("NOMBRE_USUARIO") ?: "Usuario"

        // Recibe el total de actividades (Int)
        totalActividades = intent.getIntExtra("TOTAL_ACTIVIDADES", 0)

        // Recibe el nombre de la última actividad (String nullable)
        ultimaActividad = intent.getStringExtra("ULTIMA_ACTIVIDAD")

        // Recibe el timestamp de inicio (Long)
        timestampInicio = intent.getLongExtra("TIMESTAMP_INICIO", 0L)
    }

    /**
     * Muestra los datos recibidos mediante un Toast
     * Esto demuestra que los extras se recibieron correctamente
     */
    private fun mostrarDatosRecibidos() {
        val mensaje = buildString {
            append("¡Bienvenido $nombreUsuario!\n")
            append("Actividades registradas: $totalActividades\n")
            if (ultimaActividad != null) {
                append("Última actividad: $ultimaActividad")
            }
        }

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    /**
     * Enlaza las vistas del XML con las variables
     */
    private fun inicializarVistas() {
        layoutPrincipal = findViewById(R.id.layoutPrincipal)
        tvEstado = findViewById(R.id.tvEstado)
        tvIcono = findViewById(R.id.tvIcono)
        tvInfoSensor = findViewById(R.id.tvInfoSensor)
        btnFinalizar = findViewById(R.id.btnFinalizar)
    }

    /**
     * Inicializa el sensor acelerómetro
     */
    private fun inicializarSensor() {
        // Obtiene el servicio del sistema de sensores
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // Obtiene el sensor de acelerómetro
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Verifica si el dispositivo tiene acelerómetro
        if (acelerometro == null) {
            Toast.makeText(this,
                "Este dispositivo no tiene acelerómetro",
                Toast.LENGTH_LONG).show()
            tvInfoSensor.text = "Sensor no disponible"
        } else {
            tvInfoSensor.text = "Sensor activado. ¡Mueve el dispositivo!"
        }
    }

    /**
     * Configura el botón de finalizar sesión
     */
    private fun configurarBoton() {
        btnFinalizar.setOnClickListener {
            // Calcula la duración de la sesión
            val duracionSesion = (System.currentTimeMillis() - timestampInicio) / 1000

            Toast.makeText(this,
                "Sesión finalizada. Duración: ${duracionSesion}s",
                Toast.LENGTH_SHORT).show()

            finish() // Cierra esta Activity y vuelve a la anterior
        }
    }

    /**
     * Se llama cuando la Activity se vuelve visible
     * Registra el listener del sensor
     */
    override fun onResume() {
        super.onResume()
        // Registra el listener para recibir eventos del sensor
        // SENSOR_DELAY_NORMAL: actualiza cada 200ms aproximadamente
        acelerometro?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    /**
     * Se llama cuando la Activity deja de ser visible
     * Desregistra el listener para ahorrar batería
     */
    override fun onPause() {
        super.onPause()
        // Importante: siempre desregistrar el listener para no consumir batería
        sensorManager.unregisterListener(this)
    }

    /**
     * Se llama cuando el sensor detecta un cambio
     * Aquí procesamos los datos del acelerómetro
     */
    override fun onSensorChanged(event: SensorEvent?) {
        // Verifica que el evento no sea nulo y sea del acelerómetro
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            // Obtiene los valores de aceleración en los 3 ejes
            val x = event.values[0] // Aceleración en el eje X
            val y = event.values[1] // Aceleración en el eje Y
            val z = event.values[2] // Aceleración en el eje Z

            // Calcula la magnitud total del vector de aceleración
            // Fórmula: √(x² + y² + z²)
            val magnitud = sqrt(x * x + y * y + z * z)

            // Actualiza la información del sensor
            tvInfoSensor.text = String.format(
                "X: %.2f | Y: %.2f | Z: %.2f\nMagnitud: %.2f m/s²",
                x, y, z, magnitud
            )

            // Clasifica el nivel de movimiento según la magnitud
            // Nota: la gravedad terrestre es ~9.8 m/s²
            // Valores típicos: quieto ~9.8, caminando ~10-12, corriendo ~15+
            when {
                magnitud < 10.5 -> {
                    // Sin movimiento o muy leve
                    tvEstado.text = "Sin movimiento"
                    tvIcono.text = "🧍"
                    layoutPrincipal.setBackgroundColor(Color.parseColor("#E8F5E9"))
                }
                magnitud < 14.0 -> {
                    // Movimiento suave (caminar)
                    tvEstado.text = "Movimiento suave"
                    tvIcono.text = "🚶"
                    layoutPrincipal.setBackgroundColor(Color.parseColor("#FFF9C4"))
                }
                else -> {
                    // Movimiento intenso (correr, saltar)
                    tvEstado.text = "Movimiento intenso"
                    tvIcono.text = "🏃"
                    layoutPrincipal.setBackgroundColor(Color.parseColor("#FFCCBC"))
                }
            }
        }
    }

    /**
     * Se llama cuando cambia la precisión del sensor
     * No la usamos en este ejercicio, pero debe implementarse
     */
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No hacemos nada aquí, pero el método debe existir
        // porque implementamos SensorEventListener
    }
}