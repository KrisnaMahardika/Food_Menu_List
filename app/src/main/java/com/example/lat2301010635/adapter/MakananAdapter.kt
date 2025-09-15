package com.example.lat2301010635.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.lat2301010635.databinding.ItemMakananBinding
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lat2301010635.DetailMakananActivity
import com.example.lat2301010635.makanan
import java.text.NumberFormat
import java.util.Locale

class MakananAdapter ( private val listmakanan: List<makanan> ) :
    RecyclerView.Adapter<MakananAdapter.MakananViewHolder> () {

    private var filteredList = listmakanan.toMutableList()

    inner class MakananViewHolder(val binding: ItemMakananBinding) :
            RecyclerView.ViewHolder (binding.root) {
            fun bind(makanan: makanan) {
                binding.txtMakanan.text = makanan.makanan
                binding.txtDeskripsi.text = makanan.deskripsi

                val formattedHarga = NumberFormat.getNumberInstance(Locale("in", "ID")).format(makanan.harga)
                binding.txtHarga.text = "Rp $formattedHarga"

                val imageUrl = "http://10.0.2.2:8000/images/${makanan.gambar}"
                Glide.with(binding.root.context)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .into(binding.imgMakanan)

                binding.root.setOnClickListener {
                    val context = binding.root.context
                    val intent = Intent(context, DetailMakananActivity::class.java)
                    intent.putExtra("makanan", makanan)
                    context.startActivity(intent)
                }
            }
            }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MakananViewHolder {
        val binding = ItemMakananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MakananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MakananViewHolder, position: Int) {
        holder.bind(filteredList[position])
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            listmakanan.toMutableList()
        } else {
            listmakanan.filter { makanan ->
                makanan.makanan.contains(query, ignoreCase = true) ||
                        makanan.harga.toString().contains(query)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun filterKategori(kategori: String?) {
        filteredList = if (kategori.isNullOrEmpty()) {
            listmakanan.toMutableList()
        } else {
            listmakanan.filter { it.kategori == kategori }.toMutableList()
        }
        notifyDataSetChanged()
    }


    }


