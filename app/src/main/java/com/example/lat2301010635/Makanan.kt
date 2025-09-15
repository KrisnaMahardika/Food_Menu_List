package com.example.lat2301010635

import java.io.Serializable

data class makanan(
    val id: Int,
    val gambar: String,
    val makanan: String,
    val kategori: String,
    val deskripsi: String,
    val harga: Int
) : Serializable