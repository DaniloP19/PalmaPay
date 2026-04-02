package com.example.palmapay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth


import com.google.firebase.firestore.FirebaseFirestore

class EmpleadoDetalle : AppCompatActivity() {
    var totalGanado = 0.0
    var totalPrestamo = 0.0
    var totalNeto = 0.0
    private var abrirDialogo= false

    private lateinit var bttpagar: Button
    private lateinit var txtTotalNeto: TextView

    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_empleado_detalle)

        val txtTotalGanado = findViewById<TextView>(R.id.txtTotalGanado)
        val txtTotalPrestado = findViewById<TextView>(R.id.txtTotalPrestamo)
        txtTotalNeto = findViewById(R.id.txtTotalNeto)
        val txtGanancias = findViewById<TextView>(R.id.txtVerGanancias)
        val txtPrestamos = findViewById<TextView>(R.id.txtVerPrestamos)
        bttpagar = findViewById(R.id.btnPagarTotal)
        val bttprestamo = findViewById<Button>(R.id.btnPrestamo)


        //Aqui recibimos el ID del empleado que presionamos en la pantalla anterior
        val empleadoID = intent.getStringExtra("empleadoID")?: return
        val nombre = intent.getStringExtra("nombre")?: return

        //Enviamos el id del empleado para el prestamos
        bttprestamo.setOnClickListener {
            val intent = Intent(this, Prestamos::class.java)
            intent.putExtra("empleadoID", empleadoID)
            intent.putExtra("nombre", nombre)
            startActivity(intent)
        }

        //Aqui codificamos para que al dar click al texto ver ganancias nos muestre las ganancias
        txtGanancias.setOnClickListener {
            val intent = Intent(this, ListaGanancias::class.java)
            intent.putExtra("empleadoID", empleadoID)
            startActivity(intent)

        }

        //Aqui codificamos para que al dar click al texto ver ganancias nos muestre los prestamps
        txtPrestamos.setOnClickListener {
            val intent = Intent(this, ListaPrestamos::class.java)
            intent.putExtra("empleadoID", empleadoID)
            startActivity(intent)
        }

        val db = FirebaseFirestore.getInstance()


        //Aqui sumamos las ganancias
        db.collection("Ganancias").whereEqualTo("empleadoID", empleadoID).get().addOnSuccessListener {result->

            totalGanado = 0.0
            for (doc in result){
                val ganacia = doc.toObject(GananciaP::class.java)
                totalGanado += ganacia.monto
            }

            actualizarDatos(txtTotalGanado, txtTotalPrestado, txtTotalNeto)
        }

        //Aqui se suman los prestamos
        db.collection("Prestamos").whereEqualTo("empleadoID", empleadoID).get().addOnSuccessListener { prestamoResult ->
            totalPrestamo = 0.0
            for (doc in prestamoResult){
                val prestamo = doc.toObject(PrestamosP::class.java)
                totalPrestamo += prestamo.monto

            }
            actualizarDatos(txtTotalGanado, txtTotalPrestado, txtTotalNeto)

        }
        bttpagar.setOnClickListener {
            if (abrirDialogo) return@setOnClickListener
            abrirDialogo= true
            pagarTotal(empleadoID, nombre)

        }




        }

    private fun actualizarDatos(txtTotalGanado: TextView,
                                txtTotalPrestado: TextView,
                                txtTotalNeto: TextView){
        txtTotalGanado.text = "Total Ganado= $${totalGanado}"
        txtTotalPrestado.text = "Total Prestado= $${totalPrestamo}"
        totalNeto = totalGanado-totalPrestamo
        txtTotalNeto.text = "Total Neto= $${totalNeto}"

        //Aqui usamos la funcion para cambiar el color del total neto, dependiendo
        // si tiene saldo a favor o en contra, ya que aqui cambiamos a los valores
        // que le corresponde a cada total.
        cambiarColor(txtTotalNeto)
    }

    //Aqui creamos la funcion para habilitar o deshabilitar el boton pagar
    private fun pagarTotal(empleadoID: String, nombre: String){
        if (totalNeto == 0.0){
            Toast.makeText(this, "No hay saldo a pagar", Toast.LENGTH_SHORT).show()
            return
        }
        if (totalNeto<0 ){
            Toast.makeText(this, "El empleado ${nombre} debe $${kotlin.math.abs(totalNeto)}", Toast.LENGTH_SHORT).show()
            return
        }
        if (totalNeto>0) {
            //Aqui llamamos la función de confirmar el pago para el mensaje interactivo
            confirmarPago(empleadoID, nombre)



        }
    }

//
    //Aqui creamos la funcion para realizar el pago
    private fun realizarPago(empleadoID: String, nombre: String) {
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        val refPago = db.collection("Pagos").document()
    val auth =FirebaseAuth.getInstance()
    val uidJefe = auth.currentUser!!.uid
        val pago = hashMapOf(
            "jefeID" to uidJefe,
            "empleadoID" to empleadoID,
            "nombreEmpleado" to nombre,
            "totalGanado" to totalGanado,
            "totalPrestamos" to totalPrestamo,
            "totalPagado" to totalNeto,
            "fecha" to System.currentTimeMillis()
        )
        batch.set(refPago, pago)

        //Aqui eliminamos las ganancias
        db.collection("Ganancias").whereEqualTo("empleadoID", empleadoID).get()
            .addOnSuccessListener { result ->
                for (doc in result) {
                    batch.delete(doc.reference)

                }


        //Eliminamos los prestamos
        db.collection("Prestamos").whereEqualTo("empleadoID", empleadoID).get()
            .addOnSuccessListener { result ->
                for (doc in result) {
                    batch.delete(doc.reference)

                }
                //Con este batch damos la orden de realizar todos los procesos pendientes
                batch.commit().addOnSuccessListener {
                    limpiarDatosEmpleado()
                    Toast.makeText(this, "Pago realizado con éxito!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, Inicio::class.java))
                    finish()

                }.addOnFailureListener { result->
                    Toast.makeText(this, "Ocurrio un error al registrar tu pago", Toast.LENGTH_SHORT).show()
                }
            }
            }

    }

    //en esta funcion enviamos un mensaje de confirmar pago
    private fun confirmarPago(empleadoID: String, nombre: String){
        AlertDialog.Builder(this).setTitle("Confirmar pago").setMessage("Pagar a ${nombre} el total de $${totalNeto}?\n" +
                "Al confirmar no se podra deshacer esta acción").setNegativeButton("Cancelar"){_,_ ->
                    abrirDialogo=false
        }.setPositiveButton("confirmar"){
                    _,_ ->
            bttpagar.isEnabled= false
            bttpagar.alpha= 0.5f

                    realizarPago(empleadoID, nombre)
        }.show()
    }


    private fun limpiarDatosEmpleado(){

        totalGanado= 0.0
        totalPrestamo= 0.0
        totalNeto = 0.0

        actualizarDatos(findViewById(R.id.txtTotalGanado),findViewById(R.id.txtTotalPrestamo), findViewById(R.id.txtTotalNeto))


        Toast.makeText(this, "El pago se realizo y registro correctamente", Toast.LENGTH_SHORT).show()
    }

    private fun estadoButton(){
        if (totalNeto>0){
            bttpagar.isEnabled= true
            bttpagar.alpha=1f

        }else{
            bttpagar.isEnabled= false
            bttpagar.alpha=0.5f
        }
    }

    //Creamos la funcion para actualizar el color del total neto en la pantalla de pagar
    private fun cambiarColor(txtTotalNeto: TextView){
        when{
            totalNeto > 0 ->{
                txtTotalNeto.setTextColor(getColor(android.R.color.holo_green_light))
            } totalNeto < 0 ->{
            txtTotalNeto.setTextColor(getColor(android.R.color.holo_red_light))
        }else ->{
            txtTotalNeto.setTextColor(getColor(android.R.color.darker_gray))
        }

        }
        estadoButton()

    }

}

