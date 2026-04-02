package com.example.palmapay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import org.checkerframework.common.subtyping.qual.Bottom

class Inicio : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inicio)

        val ImgProfile = findViewById<ImageButton>(R.id.fotoPerfil)
        val ButtonEmpleado = findViewById<Button>(R.id.botonEmpleado)
        val ButtonViaje = findViewById<Button>(R.id.botonViaje)
        val ButtonListaEmpleados = findViewById<Button>(R.id.botonListaEmpleados)
        val ButtonHistorialPagos = findViewById<Button>(R.id.botonHistorialPagos)

val user= FirebaseAuth.getInstance().currentUser


        //Le decimos que hacer si tiene foto de perfil
        if (user?.photoUrl!= null){
            Glide.with(this)
                .load(user.photoUrl)
                .into(ImgProfile)
        }else{
                ImgProfile.setImageResource(R.drawable.profile_img)

        }


        ImgProfile.setOnClickListener {
            startActivity(Intent(this, Perfil::class.java))
        }

        ButtonEmpleado.setOnClickListener {
            val intent= Intent(this, Empleado ::class.java)
            startActivity(intent)

        }
        ButtonViaje.setOnClickListener {
            val intent = Intent(this, Viaje::class.java)
            startActivity(intent)

        }


        ButtonListaEmpleados.setOnClickListener {
            val intent = Intent(this, ListaEmpleados::class.java)
            startActivity(intent)

        }


        ButtonHistorialPagos.setOnClickListener {
            val intent = Intent(this, HistorialPagos::class.java)
            startActivity(intent)

        }


    }
}