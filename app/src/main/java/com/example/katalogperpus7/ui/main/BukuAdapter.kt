package com.example.katalogperpus7.ui.main

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.katalogperpus7.R
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.databinding.ItemBukuBinding

class BukuAdapter(
    private val onItemClick: (Buku) -> Unit
) : RecyclerView.Adapter<BukuAdapter.BukuViewHolder>() {

    private val listBuku = mutableListOf<Buku>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<Buku>) {
        listBuku.clear()
        listBuku.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BukuViewHolder {
        val binding = ItemBukuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BukuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BukuViewHolder, position: Int) {
        holder.bind(listBuku[position])
    }

    override fun getItemCount(): Int = listBuku.size

    inner class BukuViewHolder(private val binding: ItemBukuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(buku: Buku) {
            binding.tvJudul.text = buku.judulBuku
            binding.tvTahun.text = "Tahun ${buku.tahunTerbit}"

            if (buku.jumlahEksemplar > 0) {
                binding.tvStatus.text = "Tersedia - ${buku.jumlahEksemplar}"
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_tersedia)
                binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, R.color.ink))
            } else {
                binding.tvStatus.text = "Habis"
                binding.tvStatus.setBackgroundResource(R.drawable.bg_badge_habis)
                binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, R.color.orange_alert))
            }

            if (!buku.fotoSampul.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(buku.fotoSampul)
                    .placeholder(R.drawable.bg_cover_placeholder)
                    .error(R.drawable.bg_cover_placeholder)
                    .transition(DrawableTransitionOptions.withCrossFade(200))
                    .into(binding.imgSampul)
            } else {
                binding.imgSampul.setImageResource(R.drawable.bg_cover_placeholder)
            }

            binding.root.setOnClickListener {
                onItemClick(buku)
            }
        }
    }
}
