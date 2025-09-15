package com.example.lat2301010635

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.lat2301010635.databinding.ActivityEditBinding
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtil {
    fun from(context: Context, uri: Uri): File {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, "temp_image")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    }
}

class EditMakananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding
    private var makanan: com.example.lat2301010635.makanan? = null
    private var selectedImageUri: Uri? = null

    private lateinit var radioBerat: RadioButton
    private lateinit var radioRingan: RadioButton

    companion object {
        private const val PICK_IMAGE_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        radioBerat = binding.radioBerat
        radioRingan = binding.radioRingan

        makanan = intent.getSerializableExtra("makanan") as? com.example.lat2301010635.makanan

        // Isi data ke form
        makanan?.let {
            binding.edtMakanan.setText(it.makanan)
            when (it.kategori) {
                "Makanan Berat" -> radioBerat.isChecked = true
                "Makanan Ringan" -> radioRingan.isChecked = true
            }
            binding.edtDeskripsi.setText(it.deskripsi)
            binding.edtHarga.setText(it.harga.toString())

            val imageUrl = "http://10.0.2.2:8000/images/${it.gambar}"
            Glide.with(this).load(imageUrl).into(binding.imagePreview)
        }

        binding.btnPilihGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        binding.btnSimpan.setOnClickListener {
            updateMakanan()
        }

        binding.btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun updateMakanan() {
        val nama = binding.edtMakanan.text.toString()
        val kategori = when {
            radioBerat.isChecked -> "Makanan Berat"
            radioRingan.isChecked -> "Makanan Ringan"
            else -> ""
        }
        val deskripsi = binding.edtDeskripsi.text.toString()
        val harga = binding.edtHarga.text.toString().toIntOrNull() ?: 0

        val namaPart = RequestBody.create("text/plain".toMediaTypeOrNull(), nama)
        val kategoriPart = RequestBody.create("text/plain".toMediaTypeOrNull(), kategori)
        val deskripsiPart = RequestBody.create("text/plain".toMediaTypeOrNull(), deskripsi)
        val hargaPart = RequestBody.create("text/plain".toMediaTypeOrNull(), harga.toString())

        val gambarPart: MultipartBody.Part = if (selectedImageUri != null) {
            val file = FileUtil.from(this, selectedImageUri!!)
            val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), file)
            MultipartBody.Part.createFormData("gambar", file.name, requestFile)
        } else {
            val dummyFile = File(cacheDir, "dummy.jpg").apply { writeText("") }
            val dummyRequestFile = RequestBody.create("image/*".toMediaTypeOrNull(), dummyFile)
            MultipartBody.Part.createFormData("gambar", makanan?.gambar ?: "default.jpg", dummyRequestFile)
        }

        val idPart = RequestBody.create("text/plain".toMediaTypeOrNull(), makanan?.id.toString())

        RetrofitClient.instance.updateMakanan(
            idPart,
            gambarPart,
            namaPart,
            kategoriPart,
            deskripsiPart,
            hargaPart
        ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@EditMakananActivity, "Berhasil diupdate", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditMakananActivity, "Gagal update", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@EditMakananActivity, "Kesalahan jaringan: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data?.data != null) {
            selectedImageUri = data.data
            binding.imagePreview.setImageURI(selectedImageUri)
        }
    }
}
