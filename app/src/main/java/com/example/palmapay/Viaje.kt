package com.example.palmapay

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import kotlin.String

class Viaje : AppCompatActivity() {


    lateinit var empleadoAdapter: EmpleadoCheckAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_viaje)


        val txtproveedor = findViewById<EditText>(R.id.Proveedors)
        val numKilos = findViewById<EditText>(R.id.CanKilos)
        val valKilo = findViewById<EditText>(R.id.ValKilo)
        val dateViaje = findViewById<EditText>(R.id.fechaViaje)
        val recycler = findViewById<RecyclerView>(R.id.recyclerEmpleados)
        val valTotal = findViewById<TextView>(R.id.txtTotal)
        val valTotalXEmp = findViewById<TextView>(R.id.txtTotalXEmpleado)
        val btonAgregar = findViewById<Button>(R.id.bootonAgregarViaje  )

        recycler.layoutManager = LinearLayoutManager(this)

        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()



        //Se configura para que el EditText muestre DatePickerDialog
        val calendar = Calendar.getInstance()

        dateViaje.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, d, m, y ->
                calendar.set(y, m, d)
                dateViaje.setText("$d/${m + 1}/$y")
            }, year, month, day).show()
        }





        val uidJefe = auth.currentUser!!.uid

        db.collection("Empleados").whereEqualTo("jefeID", uidJefe).get()
            .addOnSuccessListener { result ->
                val lista = mutableListOf<EmpleadoP>()

                for (doc in result){
                    val emp = doc.toObject(EmpleadoP::class.java)
                    emp.id = doc.id
                    lista.add(emp)
                }
                empleadoAdapter = EmpleadoCheckAdapter(lista){
                    recalcularTotales(numKilos,valKilo, valTotal, valTotalXEmp)
                }
                recycler.adapter = empleadoAdapter
            }






        //En esta parte se llama a la funcion que calcula el total del viaje y el total que le corresponde a cada empleado
        //para que apenas digiten los datos que se necesitan para calcular, pes haga el calculo
        numKilos.addTextChangedListener{recalcularTotales(numKilos,valKilo, valTotal, valTotalXEmp )}
        valKilo.addTextChangedListener{recalcularTotales(numKilos,valKilo, valTotal, valTotalXEmp )}


        //Se programa el boton para para agregar el viaje y guardarlo en Firestore Databse
        btonAgregar.setOnClickListener {

            val txtproveedor = txtproveedor.text.toString().trim()
            val txtkilos = numKilos.text.toString().trim()

            val txtvalorKilo = valKilo.text.toString().trim()


                if (txtproveedor.isNotEmpty() && txtkilos.isNotEmpty() && txtvalorKilo.isNotEmpty()) {


                    val fecha = dateViaje.text.toString()
                    val kilos = txtkilos.toDouble()
                    val valorKilo = txtvalorKilo.toDouble()
                    val proveedor = txtproveedor

                    val empleadosSeleccionados = empleadoAdapter.getSeleccionados()
                    if (empleadosSeleccionados.isEmpty()) {
                        Toast.makeText(this, "Seleccione al menos un empleado", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    val empleadosViaje = empleadosSeleccionados.map { empleado->
                        EmpleadoViajeP(
                            id = empleado.id,
                            nombre = empleado.nombre
                        )
                    }

                    val totalViaje = kilos * valorKilo
                    val parteEmpleado = totalViaje / empleadosSeleccionados.size

                    val viaje = ViajeP(
                        fecha = fecha,
                        empleados = empleadosViaje,
                        proveedor = proveedor,
                        kilos = kilos,
                        valorKilo = valorKilo,
                        total = totalViaje,
                        totalCadaUno = parteEmpleado
                    )
                    db.collection("Viajes").add(viaje).addOnSuccessListener {docRef->
                        val viajeID = docRef.id

                        for (empleado in empleadosSeleccionados){
                            val ganancias = GananciaP(
                                empleadoID = empleado.id,
                                nombreEmpleado = empleado.nombre,
                                viajeID = viajeID,
                                proveedor = proveedor,
                                kilos = kilos,
                                valorKilo = valorKilo,
                                totalViaje = totalViaje,
                                monto = parteEmpleado,
                                fecha = fecha,
                                jefeID = uidJefe

                            )
                            db.collection("Ganancias").add(ganancias)
                        }
                        Toast.makeText(this, "El viaje se guardo exitosamente", Toast.LENGTH_SHORT)
                            .show()
                        val intent = Intent(this, Inicio::class.java)
                        startActivity(intent)
                        finish()

                    }.addOnFailureListener {
                        Toast.makeText(this, "El viaje no se pudo guardar", Toast.LENGTH_SHORT)
                            .show()
                        val intent = Intent(this, Inicio::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }

    //Se crea una funcion para calcular el total del viaje y el total que le corresponde a cada empleado
    private fun recalcularTotales(numKilos: EditText, valKilo: EditText,
                                  txtTotal: TextView, txtTotalXEmp: TextView){

        val kiloCal = numKilos.text.toString()
        val valKiloCal = valKilo.text.toString()
        //


        //En este if confirmamos que ya hayan ingresado los datos
        if (kiloCal.isNotEmpty() && valKiloCal.isNotEmpty()  ){
            val kilo = kiloCal.toDouble()
            val valKilo = valKiloCal.toDouble()
            val totalViaje = kilo*valKilo
            txtTotal.text="El total del valor a pagar es de: $$totalViaje"

            //En este if verificamos que el adapter este inicializado
            if (::empleadoAdapter.isInitialized ){

                val empleadosSeleccionados = empleadoAdapter.getSeleccionados()

                //Confirmamos que ya hayan empleados seleccionados
                if (empleadosSeleccionados.isNotEmpty()){
                val parteEmpleado = totalViaje / empleadosSeleccionados.size

            txtTotalXEmp.text= "El total a cada empleado es de: $$parteEmpleado"}
            }else{txtTotalXEmp.text= "¡Seleccione los empleados que cargaron el viaje! "}
            return
        }else{
            txtTotal.text= "El total del viaje es de: $0.0"
            txtTotalXEmp.text= "El total a cada empleado es de: $0.0"
            return
        }




    }

    }
