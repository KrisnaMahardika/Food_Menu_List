package com.example.lat2301010635

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010635.adapter.MakananAdapter
import com.example.lat2301010635.databinding.ActivityMainBinding
import com.example.lat2301010635.ui.theme.Lat2301010635Theme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010635.adapter.MakananAdapterCRUD
import okhttp3.ResponseBody

import kotlin.math.log

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var makananAdapter: MakananAdapter

    private lateinit var makananAdapterCRUD: MakananAdapterCRUD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userRole = intent.getStringExtra("user_role")

        if (userRole == "admin") {
            binding.btnTambahMakanan.visibility = View.VISIBLE
        } else {
            binding.btnTambahMakanan.visibility = View.GONE
        }

        binding.btnTambahMakanan.setOnClickListener {
            val intent = Intent(this, TambahMakananActivity::class.java)
            startActivity(intent)
        }

        binding.rvMakanan.layoutManager = LinearLayoutManager(this)
        getDataMakanan()

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                val userRole = intent.getStringExtra("user_role")
                if (userRole == "admin") {
                    if (::makananAdapterCRUD.isInitialized) {
                        makananAdapterCRUD.filter(query) // ✅ Filter untuk admin
                    }
                } else {
                    if (::makananAdapter.isInitialized) {
                        makananAdapter.filter(query) // ✅ Filter untuk user biasa
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnSemua.setOnClickListener {
            filterByKategori(null)
            setActiveButton(binding.btnSemua)
        }

        binding.btnMakanan.setOnClickListener {
            filterByKategori("Makanan Berat")
            setActiveButton(binding.btnMakanan)
        }

        binding.btnSnack.setOnClickListener {
            filterByKategori("Makanan Ringan")
            setActiveButton(binding.btnSnack)
        }
    }


    override fun onResume() {
        super.onResume()
        getDataMakanan()
    }

    private fun getDataMakanan() {
        RetrofitClient.instance.getMakanan().enqueue(object : Callback<List<makanan>>{
            override fun onResponse(call: Call<List<makanan>>, response: Response<List<makanan>>) {
                if (response.isSuccessful) {
                    val listMakanan = response.body()!!

                    val userRole = intent.getStringExtra("user_role")

                    if (userRole == "admin") {
                        makananAdapterCRUD = MakananAdapterCRUD(listMakanan.toMutableList(), object : MakananAdapterCRUD.OnItemActionListener {
                            override fun onEdit(makanan: makanan) {
                                val intent = Intent(this@MainActivity, EditMakananActivity::class.java)
                                intent.putExtra("makanan", makanan) // Pastikan model makanan Serializable/Parcelable
                                startActivity(intent)
                            }

                            override fun onDelete(makanan: makanan) {
                                AlertDialog.Builder(this@MainActivity)
                                    .setTitle("Konfirmasi Hapus")
                                    .setMessage("Yakin ingin menghapus ${makanan.makanan}?")
                                    .setPositiveButton("Hapus") { _, _ ->
                                        RetrofitClient.instance.deleteMakanan(makanan.id).enqueue(object : Callback<ResponseBody> {
                                            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                                                if (response.isSuccessful) {
                                                    Toast.makeText(this@MainActivity, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                                                    getDataMakanan() // Refresh data
                                                } else {
                                                    Toast.makeText(this@MainActivity, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                                Toast.makeText(this@MainActivity, "Kesalahan jaringan: ${t.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        })
                                    }
                                    .setNegativeButton("Batal", null)
                                    .show()
                            }

                        })
                        binding.rvMakanan.adapter = makananAdapterCRUD

                    } else {
                        makananAdapter = MakananAdapter(listMakanan)
                        binding.rvMakanan.adapter = makananAdapter
                    }
                }
            }
            override fun onFailure(call: Call<List<makanan>>, t: Throwable) {
                Log.e("MainActivity", "Gagal koneksi: ${t.message}")
            }
        })
    }

    private fun filterByKategori(kategori: String?) {
        val userRole = intent.getStringExtra("user_role")
        if (userRole == "admin") {
            if (::makananAdapterCRUD.isInitialized) {
                makananAdapterCRUD.filterKategori(kategori)
            }
        } else {
            if (::makananAdapter.isInitialized) {
                makananAdapter.filterKategori(kategori)
            }
        }
    }

    private fun setActiveButton(active: View) {
        val hijau = getColor(R.color.hijau)
        val abu = getColor(R.color.abu)

        val allButtons = listOf(binding.btnSemua, binding.btnMakanan, binding.btnSnack)
        allButtons.forEach { button ->
            button.setBackgroundColor(if (button == active) hijau else abu)
        }
    }

}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Lat2301010635Theme {
        Greeting("Mahardika")
    }
}