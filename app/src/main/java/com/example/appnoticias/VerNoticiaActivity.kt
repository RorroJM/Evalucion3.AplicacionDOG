package com.example.appnoticias

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.appnoticias.databinding.ActivityVerNoticiaBinding
import com.example.appnoticias.model.Noticia
import com.google.firebase.firestore.FirebaseFirestore

class VerNoticiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerNoticiaBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerNoticiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarVerNoticia)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""

        db = FirebaseFirestore.getInstance()

        val noticiaId = intent.getStringExtra("NOTICIA_ID")

        if (noticiaId == null) {
            Toast.makeText(this, "Error: No se pudo cargar la noticia.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        cargarDatosNoticia(noticiaId)
    }

    private fun cargarDatosNoticia(noticiaId: String) {
        // CORREGIDO: Se usa el nombre de colección correcto "noticias".
        db.collection("noticias").document(noticiaId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val noticia = document.toObject(Noticia::class.java)
                    if (noticia != null) {
                        mostrarDatos(noticia)
                    }
                } else {
                    Toast.makeText(this, "La noticia no existe.", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar la noticia: ${e.message}", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun mostrarDatos(noticia: Noticia) {
        Glide.with(this)
            .load(noticia.imageUrl)
            .centerCrop()
            .into(binding.ivVerNoticiaImagen)

        binding.collapsingToolbar.title = noticia.titulo
        binding.tvVerNoticiaTitulo.text = noticia.titulo
        binding.tvVerNoticiaContenido.text = noticia.contenido
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
