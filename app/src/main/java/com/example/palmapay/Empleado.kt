package com.example.palmapay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Empleado : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_empleado)

        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        val EmpCedula = findViewById<EditText>(R.id.NumCedula)
        val EmpNombre = findViewById<EditText>(R.id.Nombres)
        val EmpDireccion = findViewById<EditText>(R.id.Direccion)
        val EmpTelefono = findViewById<EditText>(R.id.Telefono)
        val btnCrear = findViewById<Button>(R.id.bootonCrearEmpleado)

        btnCrear.setOnClickListener {
            val cedula = EmpCedula.text.toString().trim()
            val nombre = EmpNombre.text.toString().trim()
            val direccion = EmpDireccion.text.toString().trim()
            val telefono = EmpTelefono.text.toString().trim()

            if (cedula.isNotEmpty() && nombre.isNotEmpty() && telefono.isNotEmpty()) {

                val uidJefe = auth.currentUser!!.uid   // ← OBTENEMOS EL JEFEID

                // Crear objeto empleado con JefeID
                val empleado = EmpleadoP(
                    cedula = cedula,
                    nombre = nombre,
                    direccion = direccion,
                    telefono = telefono,
                    jefeID = uidJefe,
                )

                db.collection("Empleados")
                    .document(cedula)
                    .set(empleado)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Empleado guardado correctamente", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this, Inicio::class.java)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error al guardar el empleado", Toast.LENGTH_SHORT).show()
                    }

            } else {
                Toast.makeText(this, "Llene los datos obligatorios", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
