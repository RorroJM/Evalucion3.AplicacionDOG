package com.example.appnoticias // Asegúrate de usar tu nombre de paquete real

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No necesitamos un layout específico si solo vamos a mostrar el tema de Splash.
        // Si usas un layout XML, asegúrate de que esté configurado aquí.
        // setContentView(R.layout.activity_splash)

        // Inicializar Firebase Authentication
        auth = FirebaseAuth.getInstance()

        // Tiempo de espera para que el usuario vea el splash screen (ej. 2 segundos)
        val SPLASH_TIME_OUT: Long = 2000

        // Usar un Handler para ejecutar la lógica después del tiempo de espera
        Handler(Looper.getMainLooper()).postDelayed({
            verificarSesion()
        }, SPLASH_TIME_OUT)
    }

    private fun verificarSesion() {
        // currentUser es null si no hay sesión activa.
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // El usuario está logueado. Navegar a Home.
            navegarAHome()
        } else {
            // El usuario no está logueado. Navegar a Login.
            navegarALogin()
        }
    }

    private fun navegarAHome() {
        val intent = Intent(this, HomeActivity::class.java)
        // Limpiar la pila de actividades para que el usuario no pueda volver al splash
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun navegarALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Limpiar la pila de actividades
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}