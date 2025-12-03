package com.example.appnoticias

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.appnoticias.databinding.ActivityRecuperarClaveBinding
import com.google.firebase.auth.FirebaseAuth

class RecuperarClaveActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecuperarClaveBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecuperarClaveBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.btnRecuperarClave.setOnClickListener {
            val email = binding.etEmailRecuperar.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Por favor, ingrese su correo electrónico.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            enviarCorreoRecuperacion(email)
        }

        binding.tvVolverRecuperar.setOnClickListener {
            finish()
        }
    }

    private fun enviarCorreoRecuperacion(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    mostrarAlertDialog(
                        "Correo Enviado",
                        "Se ha enviado un correo a '$email' para restablecer su contraseña. Revise su bandeja de entrada."
                    )
                } else {
                    mostrarAlertDialog(
                        "Error",
                        task.exception?.message ?: "No se pudo enviar el correo de recuperación. Verifique la dirección e intente de nuevo."
                    )
                }
            }
    }

    private fun mostrarAlertDialog(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar") { dialog, _ ->
                dialog.dismiss()
                // Si el correo se envió, cerramos la actividad para volver al Login
                if (titulo == "Correo Enviado") {
                    finish()
                }
            }
            .show()
    }
}
