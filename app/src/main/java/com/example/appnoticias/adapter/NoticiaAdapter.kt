package com.example.appnoticias.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appnoticias.databinding.ItemNoticiaBinding
import com.example.appnoticias.model.Noticia

class NoticiaAdapter(
    private val noticias: List<Noticia>,
    private val onItemClicked: (Noticia) -> Unit
) : RecyclerView.Adapter<NoticiaAdapter.NoticiaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticiaViewHolder {
        val binding = ItemNoticiaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoticiaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoticiaViewHolder, position: Int) {
        val noticia = noticias[position]
        holder.bind(noticia)
        holder.itemView.setOnClickListener { onItemClicked(noticia) }
    }

    override fun getItemCount(): Int = noticias.size

    class NoticiaViewHolder(private val binding: ItemNoticiaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(noticia: Noticia) {
            binding.tvNoticiaTitulo.text = noticia.titulo
            // Corregido: Se usa la propiedad "resumen" que coincide con el modelo de datos actualizado.
            binding.tvNoticiaDescripcion.text = noticia.resumen

            // Cargar la imagen desde la URL usando Glide.
            Glide.with(binding.root.context)
                .load(noticia.imageUrl)
                .into(binding.ivNoticiaImagen)
        }
    }
}
