package com.example.palmapay

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ListaPrestamos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_prestamos)

        val recycler = findViewById<RecyclerView>(R.id.recyclerPrestamos)
        recycler.layoutManager = LinearLayoutManager(this)

        //Aqui recibimos el empleado
        val empleadoID= intent.getStringExtra("empleadoID")?: return

        val db = FirebaseFirestore.getInstance()
        val lista = mutableListOf<PrestamosP>()

        //Consultamos los prestamos de el empleado que clickeamos
        db.collection("Prestamos").whereEqualTo("empleadoID", empleadoID).get().addOnSuccessListener { result ->
            for (doc in result){
                val prestamo= doc.toObject(PrestamosP::class.java)
                lista.add(prestamo)
            }
            //Conectamos el adapter
            recycler.adapter = PrestamoAdapter(lista)
        }

    }
}