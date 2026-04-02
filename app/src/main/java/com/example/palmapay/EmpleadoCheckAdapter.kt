package com.example.palmapay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EmpleadoCheckAdapter (
    private val empleados: List<EmpleadoP>,
    private val onSeleccionCambia: () -> Unit
) : //Aqui se trabaja con RecyclerView y va a usar un ViewHolder propio
    RecyclerView.Adapter<EmpleadoCheckAdapter.ViewHolder>() {


    //aqui usamos para guardar solo los empleados que cargaron
    val seleccionados = mutableSetOf<EmpleadoP>()


   class ViewHolder(v: View): RecyclerView.ViewHolder(v){
        val check: CheckBox =v.findViewById<CheckBox>(R.id.checkEmpleado)
        val nombre: TextView = v.findViewById<TextView>(R.id.txtNombre)
    }

    //Se crea la fila
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_empleado_check, parent, false)
        return ViewHolder(view)
    }

    //Se ponen los datos en cada fila
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val empleado = empleados[position]

        holder.nombre.text = empleado.nombre


        //Con esto evitamos errores al momento de reciclar vistas
        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = seleccionados.contains(empleado)
        holder.check.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked){
                seleccionados.add(empleado)
            }else{
                seleccionados.remove(empleado)
            }
            onSeleccionCambia()
        }
    }

    override fun getItemCount(): Int= empleados.size

    fun getSeleccionados(): List<EmpleadoP> {
        return seleccionados.toList()
    }


}