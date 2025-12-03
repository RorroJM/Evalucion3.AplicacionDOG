package com.example.appnoticias // Tu nombre de paquete

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.appnoticias.databinding.ActivityLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    // Constante para el Log y el código de solicitud
    private val TAG = "LoginActivity"

    // Contrato para manejar el resultado del inicio de sesión de Google
    private lateinit var signInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()

        // --- 1. CONFIGURACIÓN DE GOOGLE SIGN-IN ---

        // El R.string.default_web_client_id viene de tu archivo google-services.json
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Inicializar el lanzador de actividad para Google Sign-In
        signInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                // El inicio de sesión de Google fue exitoso, ahora autenticar con Firebase
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                // Fallo en la autenticación de Google
                Log.w(TAG, "Google sign in failed", e)
                mostrarAlertDialog("Error de Google Login", "Fallo al iniciar sesión con Google: ${e.statusCode}")
            }
        }

        // --- 2. LISTENERS ---

        // Botón Login Tradicional
        binding.btnIngresar.setOnClickListener {
            loginConEmailPassword()
        }

        // Botón Google Sign-In (el que cumple el requisito de la EV3)
        binding.btnGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }

        // Enlace Crear Cuenta
        binding.tvCrearCuenta.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        // Enlace Recuperar Clave
        binding.tvRecuperarClave.setOnClickListener {
            startActivity(Intent(this, RecuperarClaveActivity::class.java))
        }
    }

    // --- MÉTODOS DE LOGIN ---

    private fun loginConEmailPassword() {
        val email = binding.etEmailLogin.text.toString().trim()
        val password = binding.etPasswordLogin.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            mostrarAlertDialog("Campos Vacíos", "Por favor, complete ambos campos.")
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Éxito en Login
                    navegarAHome()
                } else {
                    // Fallo en Login
                    mostrarAlertDialog("Error de Login", task.exception?.message ?: "Credenciales inválidas.")
                }
            }
    }

    // Método que inicia el proceso de Google Sign-In
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        signInLauncher.launch(signInIntent)
    }

    // Método que usa el token de Google para autenticar con Firebase (REQUISITO)
    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Éxito: El usuario de Google ha iniciado sesión en Firebase
                    navegarAHome()
                } else {
                    // Fallo en autenticación Firebase
                    mostrarAlertDialog("Error de Autenticación", task.exception?.message ?: "No se pudo conectar a Firebase con su cuenta de Google.")
                }
            }
    }

    // --- NAVEGACIÓN Y UTILIDADES ---

    private fun navegarAHome() {
        // Navegación a la pantalla principal
        val intent = Intent(this, HomeActivity::class.java)
        // Limpia la pila de actividades para que el usuario no pueda volver al login con el botón 'Atrás'
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Método requerido para manejar errores y confirmaciones con AlertDialog [cite: 34]
    private fun mostrarAlertDialog(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}