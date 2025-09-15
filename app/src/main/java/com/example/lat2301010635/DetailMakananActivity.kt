package com.example.lat2301010635

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.lat2301010635.databinding.ActivityDetailBinding
import java.text.NumberFormat
import java.util.Locale

class DetailMakananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val makanan = intent.getSerializableExtra("makanan") as? makanan
        makanan?.let {
            binding.txtNama.text = it.makanan
            binding.txtDeskripsi.text = it.deskripsi
            binding.txtKategori.text = it.kategori
            binding.txtHarga.text = "Rp ${it.harga}"

            val imageUrl = "http://10.0.2.2:8000/images/${it.gambar}"
            Glide.with(this).load(imageUrl).into(binding.imgDetail)

            val formattedHarga = NumberFormat.getNumberInstance(Locale("in", "ID")).format(makanan.harga)
            binding.txtHarga.text = "Rp $formattedHarga"
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }
    }
}