package com.example.actividadfisica.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.actividadfisica.R
import com.example.actividadfisica.model.ActivitySession

/**
 * Adapter para el RecyclerView que muestra las actividades físicas
 * Similar a HourWeatherAdapter que ya conoces
 */
class ActivityAdapter : RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder>() {

    // Lista mutable que contiene las sesiones de actividad
    private val actividades = mutableListOf<ActivitySession>()

    /**
     * ViewHolder: contiene las referencias a las vistas de cada item
     * Evita hacer findViewById() repetidamente
     */
    class ActivityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Referencias a los TextViews del layout item_activity.xml
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvDuracion: TextView = itemView.findViewById(R.id.tvDuracion)
        val tvTipo: TextView = itemView.findViewById(R.id.tvTipo)
        val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
    }

    /**
     * Crea una nueva vista (se llama cuando el RecyclerView necesita un nuevo ViewHolder)
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        // Infla el layout de cada fila
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ActivityViewHolder(view)
    }

    /**
     * Vincula los datos con las vistas (se llama para cada elemento visible)
     */
    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        // Obtiene la actividad en esta posición
        val actividad = actividades[position]

        // Asigna los datos a cada TextView
        holder.tvNombre.text = actividad.nombre
        holder.tvDuracion.text = "${actividad.duracion} min"
        holder.tvTipo.text = actividad.getTipoActividad()
        holder.tvFechaHora.text = actividad.getFechaFormateada()
    }

    /**
     * Devuelve el número total de elementos
     */
    override fun getItemCount(): Int = actividades.size

    /**
     * Actualiza la lista completa de actividades
     * Similar al submitList() de ListAdapter
     */
    fun submitList(nuevaLista: List<ActivitySession>) {
        actividades.clear()              // Limpia la lista actual
        actividades.addAll(nuevaLista)   // Añade todos los elementos nuevos
        notifyDataSetChanged()           // Notifica al RecyclerView que los datos cambiaron
    }

    /**
     * Añade una actividad nueva al principio de la lista
     */
    fun addActivity(actividad: ActivitySession) {
        actividades.add(0, actividad)  // Añade al principio (posición 0)
        notifyItemInserted(0)          // Notifica que se insertó un item en la posición 0
    }

    /**
     * Obtiene el número total de actividades registradas
     */
    fun getActivitiesCount(): Int = actividades.size

    /**
     * Obtiene el nombre de la última actividad registrada
     */
    fun getLastActivityName(): String? {
        return if (actividades.isNotEmpty()) actividades[0].nombre else null
    }
}