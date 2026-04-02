package com.example.palmapay

import android.view.LayoutInflater
import android.view.View

import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.palmapay.GananciaAdapter.ViewHolder

class PrestamoAdapter (private val lista: List<PrestamosP>): RecyclerView.Adapter< PrestamoAdapter.ViewHolder >() {

    //Aqui representamos las filas de los prestamos
    class ViewHolder(view: View): RecyclerView.ViewHolder(view){
        val nombre: TextView = view.findViewById(R.id.txtNombreEmp)
        val monto: TextView =view.findViewById(R.id.txtMontoPrestamo)
        val concepto: TextView =view.findViewById(R.id.txtConcepto)
        val fecha: TextView =view.findViewById(R.id.txtFecha)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrestamoAdapter.ViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_prestamo , parent, false)
        return ViewHolder(vista)
    }

    override fun getItemCount(): Int = lista.size

    override fun onBindViewHolder(holder: PrestamoAdapter.ViewHolder, position: Int) {
        val ptmo = lista[position]
        holder.nombre.text = "${ptmo.nombreEmpleado}"
        holder.monto.text = "Valor prestamo: $${ptmo.monto}"
        holder.concepto.text = "Descripción: ${ptmo.descripcion}"
        holder.fecha.text = "Fecha: ${ptmo.fecha}"
    }

}