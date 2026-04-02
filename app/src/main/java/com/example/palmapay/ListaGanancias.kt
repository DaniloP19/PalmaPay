package com.example.palmapay

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ListaGanancias : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_ganancias)

        val recycler = findViewById<RecyclerView>(R.id.recyclerGanancias)
        recycler.layoutManager = LinearLayoutManager(this)

        //Recibimos el empleadoID
        val empleadoID = intent.getStringExtra("empleadoID") ?: return




        val db = FirebaseFirestore.getInstance()
        val lista = mutableListOf<GananciaP>()

        //Consultamos SOLO las ganancias de ese empleado
        db.collection("Ganancias")
            .whereEqualTo("empleadoID", empleadoID)
            .get()
            .addOnSuccessListener { result ->
                for (doc in result) {
                    val ganancia = doc.toObject(GananciaP::class.java)
                    lista.add(ganancia)
                }

                //Conectamos el adapter
                recycler.adapter = GananciaAdapter(lista)
            }
    }
}
