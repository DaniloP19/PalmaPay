package com.example.palmapay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EmpleadoAdapter(private val lista: List<EmpleadoP>,
    //--
    private val onEmpleadoClick: (EmpleadoP)-> Unit
    //--
    ) : RecyclerView.Adapter<EmpleadoAdapter.ViewHolder>() {

        //Aqui estamos representando las filas de la lista de empleados y lo que muestra cada una
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nombre: TextView = itemView.findViewById(R.id.itemNombre)
        val cedula: TextView = itemView.findViewById(R.id.itemCedula)
        val telefono: TextView = itemView.findViewById(R.id.itemTelefono)
    }

    //Aqui creamos las filas usando el item_empleado
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_empleado, parent, false)
        return ViewHolder(vista)
    }

    //Aqui se dice cuantas filas se deben mostrar ya que nos dice cuantos empleados hay
    override fun getItemCount(): Int = lista.size

    //Nos dice la pocision y los datos del empleado que esta en esa posicion de la fila
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val emp = lista[position]


        holder.nombre.text = emp.nombre
        holder.cedula.text = emp.cedula
        holder.telefono.text = emp.telefono
        //--
        // Aqui codificamosel click para cuando en la fila de empleados
        // se de click en un empleado lo detecte
        holder.itemView.setOnClickListener {
            onEmpleadoClick(emp)
        }
        //--
    }
}
