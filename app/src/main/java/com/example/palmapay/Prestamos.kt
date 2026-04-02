package com.example.palmapay

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class Prestamos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_prestamos)

        val empleadoID = intent.getStringExtra("empleadoID")?: return
        val nombre = intent.getStringExtra("nombre")?: return

        //Hacemos la conexion con firebase
        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        //Creamos las variables para usar los campos del formulario

        val txtCantidad = findViewById<EditText>(R.id.CantidadEmp)
        val txtFecha = findViewById<EditText>(R.id.fechaEmp)
        val txtDescripcion = findViewById<EditText>(R.id.DescripcionPres)
        val botAgrePrestamo = findViewById<Button>(R.id.ButAgrePrestamo)

//Se configura para que el EditText muestre DatePickerDialog
        val calendar = Calendar.getInstance()

        txtFecha.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, d, m, y ->
                calendar.set(y, m, d)
                txtFecha.setText("$d/${m + 1}/$y")
            }, year, month, day).show()
        }
        //Programamos el click al boton
        botAgrePrestamo.setOnClickListener {
            val nombre = nombre
            val CantidadPres = txtCantidad.text.toString().trim()
            val FechaPres = txtFecha.text.toString().trim()
            val DescripcionPres = txtDescripcion.text.toString().trim()

            //Validamos que se llenen todos los campos
            if (nombre.isNotEmpty() && CantidadPres.isNotEmpty() && FechaPres.isNotEmpty() && DescripcionPres.isNotEmpty()) {
                val Cantidad = CantidadPres.toDouble()
                val jefeID = auth.currentUser!!.uid



                val prestamo = PrestamosP(
                    empleadoID = empleadoID,
                    nombreEmpleado = nombre,
                    monto = Cantidad,
                    fecha = FechaPres,
                    descripcion = DescripcionPres,
                    jefeID = jefeID
                )

                db.collection("Prestamos")
                    .add(prestamo)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this, "El prestamo se guardo correctamente",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this, Inicio::class.java)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this,
                            "Error al guardar el prestamo",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

            } else {

                Toast.makeText(
                    this,
                    "Complete todos los campos, son obligatorios",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener

            }
        }

    }
}