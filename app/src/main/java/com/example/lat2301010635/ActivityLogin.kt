package com.example.lat2301010635

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ActivityLogin : AppCompatActivity() {
    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtResult: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtResult = findViewById(R.id.txtResult)
        btnLogin.setOnClickListener {
            val username = edtUsername.text.toString()
            val password = edtPassword.text.toString()
            val api = ApiClient.getService()
            api.loginUser(username, password).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response:
                Response<LoginResponse>) {
                    val res = response.body()
                    if (res?.success == true) {
                        val user = res.user!!
                        txtResult.text = "Login success. Welcome ${user.username} as ${user.role}"
// Arahkan ke aktivitas sesuai role
                        when (user.role) {
                            "admin", "user", "guest" -> {
                                val intent = Intent(this@ActivityLogin, MainActivity::class.java)
                                intent.putExtra("user_role", user.role)
                                startActivity(intent)
                                finish() // agar tidak bisa kembali ke halaman login dengan tombol back
                            }
                            else -> {
                                Toast.makeText(this@ActivityLogin, "Unknown role: ${user.role}",
                                    Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        txtResult.text = res?.message ?: "Login failed"
                    }
                }
                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    txtResult.text = "Error: ${t.message}"
                }
            })
        }
    }
}