package com.example.palmapay

import android.content.Intent
import android.os.Bundle
import androidx.core.widget.addTextChangedListener
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class Registro : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        val nombre= findViewById<EditText>(R.id.nombreRegistro)
        val txtBienvenida= findViewById<TextView>(R.id.txtBienvenida)

        nombre.addTextChangedListener {bienvenida(nombre, txtBienvenida)}

        registrar()
    }
    private fun registrar(){
        val emailReg = findViewById<EditText>(R.id.EmailRegistro)
        val passwordReg = findViewById<EditText>(R.id.PasswordRegistro)
        val buttonCrear = findViewById<Button>(R.id.BottonRegistrar)
        buttonCrear.setOnClickListener {
            val emailFormulario = emailReg.text.toString()
            val passwordFormulario = passwordReg.text.toString()
            if ( emailFormulario.isNotEmpty() && passwordFormulario.isNotEmpty() ){
                FirebaseAuth.getInstance().createUserWithEmailAndPassword(emailFormulario, passwordFormulario)
                    .addOnCompleteListener {task ->
                        if (task.isSuccessful){
                            Toast.makeText(this, "Usuario creado con exito", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        }else{
                            Toast.makeText(this, "Error, el conrreo ya existe!", Toast.LENGTH_SHORT).show()
                        }
                    }

            }else{
                Toast.makeText(this, "Complete todos los datos", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun bienvenida(nombre: EditText, txtBienvenida: TextView){
        val txtNombre= nombre.text.toString().trim()
        if (txtNombre.isNotEmpty()){
            txtBienvenida.text="Bienvenid@ ${txtNombre}"
        }else{
            Toast.makeText(this, "Escriba el nombre", Toast.LENGTH_SHORT).show()}
    }
}