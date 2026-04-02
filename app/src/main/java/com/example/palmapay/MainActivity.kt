package com.example.palmapay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast


import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var emailField : EditText
    private lateinit var passwordField : EditText
    private lateinit var loginButton : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.main_activity)

        emailField= findViewById(R.id.emailField)
        passwordField = findViewById(R.id.passwordField)
        loginButton=findViewById(R.id.buttonLogin)
        //Con el currentUser preguntamos si hay algun usuario logeado
        val usuario = FirebaseAuth.getInstance().currentUser
        val recPassword = findViewById<TextView>(R.id.olvideContraseña)

        if (usuario != null) {
            //Ya tiene la sesion iniciada
            startActivity(Intent(this, Inicio::class.java))
            finish()
        } else {
            setup()
        }


        recPassword.setOnClickListener {
            val email = emailField.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(
                    this,
                    "Ingresa tu correo primero",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Correo de recuperación enviado",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            this,
                            "Error: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }


        }}

    private fun setup() {
        title = "Autenticación"
        val logo = findViewById<ImageView>(R.id.logoInicio)
        val createButton = findViewById<TextView>(R.id.buttonCreate)
        val buttonSign = findViewById<com.google.android.gms.common.SignInButton>(R.id.sign_in_button)


        loginButton.setOnClickListener {

            if (emailField.text.isNotEmpty() && passwordField.text.isNotEmpty()) {

                FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(
                        emailField.text.toString(),
                        passwordField.text.toString()
                    )
                    .addOnCompleteListener { task ->

                        if (task.isSuccessful) {

                            // Ir al Activity principal
                            val intent = Intent(this, Inicio::class.java)
                            startActivity(intent)
                            finish()

                        } else {

                            Toast.makeText(
                                this,
                                "Error: Correo o contraseña incorrectos",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

            } else {
                Toast.makeText(
                    this,
                    "Por favor ingresa el correo y la contraseña",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        //Se configura para ir a la pantalla de crear usuario
        createButton.setOnClickListener {
            val intent = Intent(this, Registro::class.java)
            startActivity(intent)
            finish()
        }

        //Se configura el boton para ir al inicio de google
        buttonSign.setOnClickListener {
            val intent = Intent(this, InicioGoogle::class.java)
            startActivity(intent)
            finish()
        }



    }
}