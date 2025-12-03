package com.example.appnoticias

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appnoticias.adapter.NoticiaAdapter
import com.example.appnoticias.databinding.ActivityHomeBinding
import com.example.appnoticias.model.Noticia
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var noticiaAdapter: NoticiaAdapter
    private val noticiasList = mutableListOf<Noticia>()
    private var firestoreListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        sembrarDatosIniciales()

        setupRecyclerView()
        startFirestoreListener()

        binding.btnCerrarSesion.setOnClickListener {
            cerrarSesion()
        }

        binding.fabAgregarNoticia.setOnClickListener {
            startActivity(Intent(this, AgregarNoticiaActivity::class.java))
        }
    }

    private fun sembrarDatosIniciales() {
        // CORREGIDO: Apuntando a la colección "noticias" para ser consistente.
        val noticiasCollection = db.collection("noticias")

        noticiasCollection.limit(1).get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                val batch = db.batch()

                val noticiasDeEjemplo = listOf(
                    Noticia(
                        titulo = "La importancia de la adopción responsable",
                        resumen = "Adoptar un animal es un acto de amor, pero requiere compromiso. Descubre cómo hacerlo de forma responsable.",
                        contenido = "La adopción de mascotas ha crecido en los últimos años, pero es fundamental que los futuros dueños entiendan la responsabilidad que conlleva. Un animal de compañía necesita atención, cuidados veterinarios, una alimentación adecuada y, sobre todo, mucho afecto. Antes de adoptar, es vital investigar sobre la raza o tipo de animal para asegurarse de que se ajusta a nuestro estilo de vida. Organizaciones como la ASPCA ofrecen guías completas para adoptantes primerizos, ayudando a que la transición sea un éxito tanto para la familia como para la mascota.",
                        imageUrl = "https://images.unsplash.com/photo-1597443900338-9e58550c6b6e?q=80&w=2070&auto=format&fit=crop",
                        fecha = Timestamp.now()
                    ),
                    Noticia(
                        titulo = "Logran reintroducir al lince ibérico en nuevas zonas",
                        resumen = "Un nuevo éxito para el programa de conservación del felino más amenazado del planeta.",
                        contenido = "El programa de conservación del lince ibérico celebra un hito histórico con la suelta de varios ejemplares en una nueva área de la península. Gracias a los esfuerzos de cría en cautividad y a la colaboración entre comunidades autónomas, la población de linces ha pasado de menos de 100 ejemplares a más de 1,000 en las últimas dos décadas. Este proyecto es un ejemplo mundial de cómo la acción coordinada puede revertir el camino hacia la extinción de una especie. Los nuevos ejemplares liberados están equipados con collares GPS para monitorizar su adaptación al nuevo hábitat.",
                        imageUrl = "https://images.unsplash.com/photo-1557053503-6c478673b4b5?q=80&w=1934&auto=format&fit=crop",
                        fecha = Timestamp.now()
                    ),
                    Noticia(
                        titulo = "¿Por qué los perros inclinan la cabeza?",
                        resumen = "Un estudio revela las posibles razones detrás de este tierno y curioso comportamiento canino.",
                        contenido = "Un reciente estudio publicado en la revista 'Animal Cognition' sugiere que cuando los perros inclinan la cabeza, podrían estar procesando sonidos y tratando de localizar su origen con mayor precisión. La estructura de sus oídos, aunque excelente para detectar frecuencias altas, puede dificultar la localización exacta de un sonido. Al inclinar la cabeza, ajustan la orientación de sus pabellones auditivos para triangular mejor la fuente. Otra teoría complementaria es que lo hacen para vernos mejor, ya que su hocico puede obstaculizar parte de su campo de visión. En cualquier caso, es un comportamiento que nos resulta irresistiblemente adorable.",
                        imageUrl = "https://images.unsplash.com/photo-1548681528-6a5c45b66b42?q=80&w=1974&auto=format&fit=crop",
                        fecha = Timestamp.now()
                    )
                )

                noticiasDeEjemplo.forEach { noticia ->
                    val docRef = noticiasCollection.document()
                    batch.set(docRef, noticia)
                }

                batch.commit().addOnSuccessListener {
                    Log.d("HomeActivity", "¡Datos iniciales agregados exitosamente!")
                }.addOnFailureListener { e ->
                    Log.w("HomeActivity", "Error al agregar datos iniciales", e)
                }
            }
        }
    }

    private fun setupRecyclerView() {
        noticiaAdapter = NoticiaAdapter(noticiasList) { noticia ->
            val intent = Intent(this, VerNoticiaActivity::class.java)
            intent.putExtra("NOTICIA_ID", noticia.id)
            startActivity(intent)
        }
        binding.rvNoticias.layoutManager = LinearLayoutManager(this)
        binding.rvNoticias.adapter = noticiaAdapter
    }

    private fun startFirestoreListener() {
        // CORREGIDO: Apuntando a la colección "noticias" para ser consistente.
        firestoreListener = db.collection("noticias")
            .orderBy("autor", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->

                if (e != null) {
                    Log.w("HomeActivity", "Error al escuchar Firestore:", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    noticiasList.clear()
                    for (doc in snapshots.documents) {
                        val noticia = doc.toObject(Noticia::class.java)
                        noticia?.let {
                            it.id = doc.id
                            noticiasList.add(it)
                        }
                    }
                    noticiaAdapter.notifyDataSetChanged()
                }
            }
    }

    private fun cerrarSesion() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        firestoreListener?.remove()
    }
}
