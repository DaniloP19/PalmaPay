package com.example.palmapay


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.rpc.context.AttributeContext

class Perfil : AppCompatActivity() {
    val user = FirebaseAuth.getInstance().currentUser
    //val correo = auth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)


        val ImaPro = findViewById<ImageView>(R.id.imagenPerfil)
        val correoVista = findViewById<TextView>(R.id.vistaCorreo)
        val ButtonSingOut = findViewById<Button>(R.id.SingOut)

        val user= FirebaseAuth.getInstance().currentUser

        if (user != null){
            correoVista.text= user.email.toString()

        //Le decimos que hacer si tiene foto de perfil
        if (user?.photoUrl!= null){
            Glide.with(this)
                .load(user.photoUrl)
                .into(ImaPro)
        }else{
            ImaPro.setImageResource(R.drawable.profile_img)

        }}else{
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }


        //Confiurmamos con un mensaje interactivo que el usuario desee salir
        ButtonSingOut.setOnClickListener {
            AlertDialog.Builder(this).setTitle("Confirmar cierre de sesión").setMessage("¿Esta seguro de querer cerrar la sesión?").setNegativeButton("Cancelar", null)
                .setPositiveButton("Confirmar"){_,_ ->
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
                }.show()
        }



    }
}