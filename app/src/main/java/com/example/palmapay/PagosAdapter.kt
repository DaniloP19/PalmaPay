package com.example.palmapay


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.sql.Date
import java.text.SimpleDateFormat
import java.util.Locale

class PagosAdapter (private val listaPagos: List<PagosP>): RecyclerView.Adapter<PagosAdapter.PagoViewHolder> (){

    //Aqui representamos lo que tiene cada fila
    class PagoViewHolder(view: View): RecyclerView.ViewHolder(view){
        val txtNombre: TextView = view.findViewById(R.id.txtNombre)
        val txtTotales: TextView = view.findViewById(R.id.txtTotales)
        val txtFecha: TextView = view.findViewById(R.id.txtFecha)
    }

    //Aqui se crea la fila con los datos de PagoViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pagos, parent, false)
        return PagoViewHolder(view)

    }


    //Mira cada posicion de la coleccion Pagos y los muestra
    override fun onBindViewHolder(holder: PagoViewHolder, position: Int) {

        val pago= listaPagos[position]
        //Asignamos el texto que llevara cada TextView
        holder.txtNombre.text= pago.nombreEmpleado
        holder.txtTotales.text= "Total Ganado: $${pago.totalGanado}\n || Total Prestado: $${pago.totalPrestamos}\n || Total Pagado: $${pago.totalPagado}"
        //Aqui convertimos la fecha aun texto legible
        val fecha = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(pago.fecha))
        holder.txtFecha.text= fecha
    }

    //Este dice la cantidad de filas que mostrara
    override fun getItemCount(): Int= listaPagos.size

}