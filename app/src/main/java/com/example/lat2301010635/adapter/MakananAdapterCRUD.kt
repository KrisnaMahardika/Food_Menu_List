package com.example.lat2301010635.adapter

import android.content.Intent
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.lat2301010635.databinding.ItemMakananBinding
import com.example.lat2301010635.makanan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale
import com.example.lat2301010635.DetailMakananActivity

class MakananAdapterCRUD (private var listMakanan: MutableList<makanan>, private val listener: OnItemActionListener): RecyclerView.Adapter<MakananAdapterCRUD.MakananViewHolder>() {

    interface OnItemActionListener {
        fun onEdit(makanan: makanan)
        fun onDelete(makanan: makanan)
    }

    private var filteredList = listMakanan.toMutableList()


    inner class MakananViewHolder(val binding: ItemMakananBinding): RecyclerView.ViewHolder(binding.root), View.OnLongClickListener {
        init {
            binding.root.setOnLongClickListener(this)
        }

        fun bind(item: makanan){
            binding.txtMakanan.text = item.makanan
            binding.txtDeskripsi.text = item.deskripsi

//            val formattedHarga = java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(item.harga)
//            binding.txtHarga.text = "Rp $formattedHarga"
            val formattedHarga = NumberFormat.getNumberInstance(Locale("in", "ID")).format(item.harga)
            binding.txtHarga.text = "Rp $formattedHarga"

            val imageUrl = "http://10.0.2.2:8000/images/${item.gambar}"
            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(binding.imgMakanan)

            binding.root.setOnClickListener {
                val context = binding.root.context
                val intent = Intent(context, DetailMakananActivity::class.java)
                intent.putExtra("makanan", item)
                context.startActivity(intent)
            }
        }

        override fun onLongClick(v: View?): Boolean {
            val position = adapterPosition
            if (position != RecyclerView.NO_POSITION){
                showPopup(v, filteredList[position])
            }
            return true
        }

        private fun showPopup(view: View?, makanan: makanan) {
            val popup = PopupMenu(view?.context, view)
            popup.menuInflater.inflate(com.example.lat2301010635.R.menu.menu_makanan_crud, popup.menu)
            popup.setOnMenuItemClickListener {
                when (it.itemId) {
                    com.example.lat2301010635.R.id.menu_edit -> {
                        listener.onEdit(makanan)
                        true
                    }
                    com.example.lat2301010635.R.id.menu_delete -> {
                        listener.onDelete(makanan)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MakananViewHolder{
        val binding = ItemMakananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MakananViewHolder(binding)
    }


    override fun onBindViewHolder(holder: MakananViewHolder, position: Int) {
        holder.bind(filteredList[position])
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            listMakanan.toMutableList()
        } else {
            listMakanan.filter {
                it.makanan.contains(query, ignoreCase = true) ||
                        it.harga.toString().contains(query)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun updateData(newList: List<makanan>) {
        listMakanan.clear()
        listMakanan.addAll(newList)
        filteredList = listMakanan.toMutableList() // Pastikan filteredList ikut terupdate
        notifyDataSetChanged()
    }

    fun filterKategori(kategori: String?) {
        filteredList = if (kategori.isNullOrEmpty()) {
            listMakanan.toMutableList()
        } else {
            listMakanan.filter { it.kategori == kategori }.toMutableList()
        }
        notifyDataSetChanged()
    }

}