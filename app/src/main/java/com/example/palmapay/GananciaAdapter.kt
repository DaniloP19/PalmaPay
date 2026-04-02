package com.example.palmapay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GananciaAdapter (
    private val lista: List<GananciaP> )
    : RecyclerView.Adapter<GananciaAdapter.ViewHolder>() {
        //Aqui se representan las filas de los viajes y las ganancias
    class  ViewHolder(view: View): RecyclerView.ViewHolder(view)  {
        val proveedor: TextView = view.findViewById(R.id.txtProveedor)
        val viajeInfo: TextView = view.findViewById(R.id.txtViajeInfo)
        val totalViaje: TextView = view.findViewById(R.id.txtTotalViaje)
        val ganancia: TextView = view.findViewById(R.id.txtGananciaEmpleado)
        val fecha: TextView = view.findViewById(R.id.txtFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_ganancia, parent, false)
        return ViewHolder(vista)
    }

    override fun getItemCount(): Int = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val gnca = lista[position]
        holder.proveedor.text = "Proveedor: ${gnca.proveedor}"
        holder.viajeInfo.text = "Kilos: ${gnca.kilos} | Valor kilo: $${gnca.valorKilo}"
        holder.totalViaje.text = "Total Viaje: $${gnca.totalViaje}"
        holder.ganancia.text = "Ganó: $${gnca.monto}"
        holder.fecha.text = "Fecha: ${gnca.fecha}"
    }
}