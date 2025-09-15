package com.example.lat2301010635

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.webkit.MimeTypeMap
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class TambahMakananActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var btnPilihGambar: Button
    private lateinit var edtMakanan: EditText
    private lateinit var radioBerat: RadioButton
    private lateinit var radioRingan: RadioButton
    private lateinit var edtDeskripsi: EditText
    private lateinit var edtHarga: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button

    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah)

        imgPreview = findViewById(R.id.imagePreview)
        btnPilihGambar = findViewById(R.id.btnPilihGambar)
        edtMakanan = findViewById(R.id.edtMakanan)
        radioBerat = findViewById(R.id.radioBerat)
        radioRingan = findViewById(R.id.radioRingan)
        edtDeskripsi = findViewById(R.id.edtDeskripsi)
        edtHarga = findViewById(R.id.edtHarga)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnBatal = findViewById(R.id.btnBatal)

        // Tambahkan aksi untuk tombol Batal
        btnBatal.setOnClickListener {
            finish() // keluar dari activity ini
        }

        // ✅ Button untuk memilih gambar dari galeri
        btnPilihGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(Intent.createChooser(intent, "Pilih Gambar"), PICK_IMAGE_REQUEST)
        }

        // ✅ Button untuk menyimpan data dan mengirim ke API
        btnSimpan.setOnClickListener {
            val makanan = edtMakanan.text.toString()
            val kategori = when {
                radioBerat.isChecked -> "Makanan Berat"
                radioRingan.isChecked -> "Makanan Ringan"
                else -> ""
            }
            val deskripsi = edtDeskripsi.text.toString()
            val hargaText = edtHarga.text.toString()

            if (selectedImageUri == null || makanan.isEmpty() || kategori.isEmpty() || deskripsi.isEmpty() || hargaText.isEmpty()) {
                Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val harga = hargaText.toIntOrNull()
            if (harga == null) {
                Toast.makeText(this, "Harga harus berupa angka", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Convert gambar menjadi MultipartBody.Part
            val imageFile = uriToFile(selectedImageUri!!)
            val requestImageFile = imageFile.asRequestBody(getMimeType(imageFile.path).toMediaTypeOrNull())
            val gambarPart = MultipartBody.Part.createFormData("gambar", imageFile.name, requestImageFile)

            // ✅ Convert text input menjadi RequestBody
            val makananRB = makanan.toRequestBody("text/plain".toMediaTypeOrNull())
            val kategoriRB = kategori.toRequestBody("text/plain".toMediaTypeOrNull())
            val deskripsiRB = deskripsi.toRequestBody("text/plain".toMediaTypeOrNull())
            val hargaRB = harga.toString().toRequestBody("text/plain".toMediaTypeOrNull())


            // ✅ Panggil fungsi insertMakanan (bukan uploadMakanan)
            RetrofitClient.instance.insertMakanan(
                gambarPart, makananRB, kategoriRB, deskripsiRB, hargaRB
            ).enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    // Tambahkan log response di sini
                    val responseBody = response.body()?.string()
                    val errorBody = response.errorBody()?.string()
                    Log.d("UPLOAD", "Response body: $responseBody")
                    Log.d("UPLOAD", "Error body: $errorBody")

                    if (response.isSuccessful) {
                        Toast.makeText(this@TambahMakananActivity, "Berhasil menambahkan makanan", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@TambahMakananActivity, "Gagal menambahkan makanan", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Toast.makeText(this@TambahMakananActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    Log.e("UPLOAD", "Failure: ${t.message}", t)
                }
            })

        }
    }

    // ✅ Tampilkan pratinjau gambar yang dipilih
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                imgPreview.setImageURI(uri)
                selectedImageUri = uri
            }
        }
    }

    // ✅ Mengubah URI menjadi File
    private fun uriToFile(uri: Uri): File {
        val fileName = getFileNameFromUri(uri) ?: "temp_image.jpg"
        val file = File(cacheDir, fileName)
        val inputStream = contentResolver.openInputStream(uri)
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    }

    // ✅ Mendapatkan nama file dari URI
    private fun getFileNameFromUri(uri: Uri): String? {
        var result: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && it.moveToFirst()) {
                result = it.getString(nameIndex)
            }
        }
        return result
    }

    // ✅ Mendapatkan MIME type dari file
    private fun getMimeType(filePath: String): String {
        val extension = MimeTypeMap.getFileExtensionFromUrl(filePath)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "image/*"
    }
}
