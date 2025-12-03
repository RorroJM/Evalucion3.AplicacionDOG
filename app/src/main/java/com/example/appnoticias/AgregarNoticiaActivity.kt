package com.example.appnoticias

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.appnoticias.databinding.ActivityAgregarNoticiaBinding
import com.example.appnoticias.model.Noticia
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class AgregarNoticiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarNoticiaBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarNoticiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAgregarNoticia)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        db = FirebaseFirestore.getInstance()

        binding.btnGuardarNoticia.setOnClickListener {
            guardarNoticia()
        }
    }

    private fun guardarNoticia() {
        val titulo = binding.etTituloNoticia.text.toString().trim()
        val resumen = binding.etResumenNoticia.text.toString().trim()
        val contenido = binding.etContenidoNoticia.text.toString().trim()
        val imageUrl = binding.etImagenUrlNoticia.text.toString().trim()

        if (titulo.isEmpty() || resumen.isEmpty() || contenido.isEmpty() || imageUrl.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevaNoticia = Noticia(
            titulo = titulo,
            resumen = resumen,
            contenido = contenido,
            imageUrl = imageUrl,
            fecha = Timestamp.now()
        )

        // CORREGIDO: Se usa el nombre de colección correcto "noticias".
        db.collection("noticias")
            .add(nuevaNoticia)
            .addOnSuccessListener {
                Toast.makeText(this, "Noticia guardada exitosamente.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al guardar la noticia: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
