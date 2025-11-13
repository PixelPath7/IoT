package com.example.nuevoproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nuevoproject.data.DBHelper

class MainActivity : AppCompatActivity() {

    private lateinit var etUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var btnCrearUsuario: Button
    private lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUsuario = findViewById(R.id.etUsuario)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)

        btnCrearUsuario = findViewById(R.id.btnCrearUsuario)
        db = DBHelper(this)

        insertarUsuarioDemo()

        btnIniciarSesion.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            Log.d("MainActivity", "Botón presionado con usuario=$usuario")

            if (usuario.isEmpty() || contrasena.isEmpty()) {
                toast("Completa ambos campos")
            } else {
                val valido = db.validarCredenciales(usuario, contrasena)
                Log.d("MainActivity", "Resultado validación: $valido")
                if (valido) {
                    toast("Inicio de sesión exitoso")
                    val intent = Intent(this, item_registro::class.java)
                    startActivity(intent)
                    finish() // Opcional: evita volver atrás con el botón

                } else {
                    toast("Usuario o contraseña incorrectos")
                }
            }
        }

        btnCrearUsuario.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            Log.d("MainActivity", "Botón presionado con usuario=$usuario")

            if (usuario.isEmpty() || contrasena.isEmpty()) {
                toast("Completa ambos campos")
            } else {
                val valido = db.insertarUsuario(usuario, contrasena)
                Log.d("MainActivity", "Resultado validación: $valido")
                etUsuario.setText("")
                etContrasena.setText("")

                if (valido) {
                    toast("Usuario Creado Correctamente")
                } else {
                    toast("Error al crear usuario")
                }
            }

        }
    }


    private fun insertarUsuarioDemo() {
        val usuarioDemo = "admin"
        val contrasenaDemo = "1234"
        if (!db.validarCredenciales(usuarioDemo, contrasenaDemo)) {
            val id = db.insertarUsuario(usuarioDemo, contrasenaDemo)
            Log.d("MainActivity", "Usuario demo insertado con ID: $id")
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
