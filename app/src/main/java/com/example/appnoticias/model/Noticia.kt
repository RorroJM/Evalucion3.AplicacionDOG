package com.example.appnoticias.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

/**
 * Representa el modelo de datos para una noticia.
 *
 * Se usa @PropertyName para mapear los nombres de los campos de Firestore
 * a los nombres de las propiedades en esta clase de Kotlin. Esto permite que el código
 * sea más limpio y evita errores si los nombres en la base de datos son diferentes.
 */
data class Noticia(
    // ID del documento, no se guarda como un campo en Firestore, sino que se asigna manualmente.
    var id: String? = null,

    // Los nombres de @PropertyName deben coincidir EXACTAMENTE con los de tu base de datos.
    @get:PropertyName("titulo") @set:PropertyName("titulo")
    var titulo: String = "",

    // Mapea el campo "contenido" de Firestore a la propiedad "contenido".
    @get:PropertyName("contenido") @set:PropertyName("contenido")
    var contenido: String = "",

    // Mapea el campo "resuemn" (con el error de tipeo) a la propiedad "resumen".
    @get:PropertyName("resuemn") @set:PropertyName("resuemn")
    var resumen: String = "",

    // Mapea el campo "imagen" de Firestore a la propiedad "imageUrl".
    @get:PropertyName("imagen") @set:PropertyName("imagen")
    var imageUrl: String = "",

    // Mapea el campo "autor" (que usas para la fecha) a la propiedad "fecha".
    @get:PropertyName("autor") @set:PropertyName("autor")
    var fecha: Timestamp? = null
) {
    // Constructor vacío requerido por Firestore para la deserialización automática.
    constructor() : this(null, "", "", "", "", null)
}
