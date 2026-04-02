package com.example.palmapay

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistorialPagos : AppCompatActivity() {
    //Aqui declaramos una lista mutable en la cual declaramos datos de tipo PagosP
    private val listaPagos= mutableListOf<PagosP>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_pagos)

        //Aqui declaramos recycler para poder usar el recyclerPagos del xml
        val recycler = findViewById<RecyclerView>(R.id.recyclerPagos)
        //Aqui decimos que se muestren de forma vertical
        recycler.layoutManager = LinearLayoutManager(this)



        //Aqui creamos el adapter y le pasamos la lista de Pagos
        val  adapter= PagosAdapter(listaPagos)
        recycler.adapter= adapter

        val db= FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()
        val uidJefe = auth.currentUser!!.uid

        //Aqui traemos los datos ordenados por fecha de la coleccion Pagos, no nos conectamos sino que
        // entramos a la coleccion de pagos
       db.collection("Pagos").whereEqualTo("jefeID", uidJefe).get().addOnSuccessListener { result->
            //Limpiamos la lista para evitar que se dupliquen los datos antiguos en dado caso de cargarlo
            listaPagos.clear()
            //Aqui traemos cada documento de firestore y lo convertimos a kotlin
            for (doc in result){
                val pago= doc.toObject(PagosP::class.java)
                listaPagos.add(pago)
            }
            //aqui se le avisa al adapter que los datos cambiaron para que los muestre
            adapter.notifyDataSetChanged()
        }.addOnFailureListener {
            //En caso que no hayan pagos, se mostrara este mensaje
            Toast.makeText(this, "No hay pagos para mostrar del jefe $uidJefe", Toast.LENGTH_SHORT).show()
        }

    }


}