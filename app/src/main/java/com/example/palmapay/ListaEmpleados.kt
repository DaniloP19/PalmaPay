package com.example.palmapay

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaEmpleados : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_empleados)

        val recycler = findViewById<RecyclerView>(R.id.recyclerEmpleados)
        val txtTitulo = findViewById<TextView>(R.id.txtLista)

        recycler.layoutManager = LinearLayoutManager(this)

        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        txtTitulo.text = "Cargando empleados..."

        val uidJefe = auth.currentUser!!.uid

        db.collection("Empleados")
            .whereEqualTo("jefeID", uidJefe)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    txtTitulo.text = "No hay empleados registrados"
                    return@addOnSuccessListener
                }

                val lista = mutableListOf<EmpleadoP>()

                for (doc in result) {
                    val empleado = doc.toObject(EmpleadoP::class.java)
                    empleado.id = doc.id
                    lista.add(empleado)
                }

                txtTitulo.text = "Lista de empleados (${lista.size})"

                //--
                recycler.adapter = EmpleadoAdapter(lista){empleado->
                    val intent = Intent(this, EmpleadoDetalle::class.java)
                    intent.putExtra("empleadoID", empleado.cedula)
                    intent.putExtra("nombre", empleado.nombre)
                    startActivity(intent)
                }
                //--
            }
            .addOnFailureListener {
                txtTitulo.text = "Error cargando empleados"
            }
    }
}
