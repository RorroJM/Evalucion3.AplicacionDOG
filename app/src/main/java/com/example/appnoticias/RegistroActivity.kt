package com.example.appnoticias // Asegúrate de que este sea tu nombre de paquete real

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.appnoticias.databinding.ActivityRegistroBinding // Importación generada por ViewBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    // Declaración de View Binding para acceder a los componentes del XML
    private lateinit var binding: ActivityRegistroBinding

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar View Binding y configurar la vista
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar instancias de Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Asignar listeners usando el objeto 'binding'
        binding.btnCrearCuenta.setOnClickListener {
            registrarUsuario()
        }

        binding.tvVolverLogin.setOnClickListener {
            // Regresar a la pantalla de Login
            finish()
        }
    }

    private fun registrarUsuario() {
        // Obtener datos de forma segura con View Binding
        val nombre = binding.etNombre.text.toString().trim()
        val direccion = binding.etDireccion.text.toString().trim()
        val email = binding.etEmailRegistro.text.toString().trim()
        val password = binding.etPasswordRegistro.text.toString().trim()

        // --- VALIDACIONES (Requisito: Aplicar buenas prácticas y validaciones) ---
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            mostrarAlertDialog("Campos Vacíos", "Por favor, complete los campos obligatorios.")
            return
        }
        if (password.length < 6) {
            mostrarAlertDialog("Contraseña Débil", "La contraseña debe tener al menos 6 caracteres.")
            return
        }

        // --- 1. Creación del usuario en Firebase Authentication ---
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // 2. Éxito en Auth: Guardar datos adicionales en Firestore
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        guardarDatosUsuarioFirestore(userId, nombre, direccion, email)
                    }
                } else {
                    // 3. Fallo en Auth: Mostrar error (usando AlertDialog)
                    mostrarAlertDialog("Error de Registro", task.exception?.message ?: "Ocurrió un error inesperado al crear la cuenta.")
                }
            }
    }

    private fun guardarDatosUsuarioFirestore(userId: String, nombre: String, direccion: String, email: String) {
        val userData = hashMapOf(
            "nombre" to nombre,
            "direccion" to direccion,
            "email" to email,
            "creacion" to Timestamp.now()
        )

        // Guardar en la colección 'usuarios'
        db.collection("usuarios").document(userId)
            .set(userData)
            .addOnSuccessListener {
                Toast.makeText(this, "Cuenta creada exitosamente.", Toast.LENGTH_LONG).show()
                // Después del registro, volvemos a Login (o puedes ir a Home si el flujo lo requiere)
                finish()
            }
            .addOnFailureListener { e ->
                // Si Firestore falla, eliminamos el usuario de Auth para evitar datos inconsistentes
                auth.currentUser?.delete()
                mostrarAlertDialog("Error de Datos", "Error al guardar datos adicionales. El registro ha sido cancelado.")
            }
    }


    private fun mostrarAlertDialog(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}