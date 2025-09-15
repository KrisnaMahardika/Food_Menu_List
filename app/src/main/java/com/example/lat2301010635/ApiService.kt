package com.example.lat2301010635

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @GET("get_makanan.php")
    fun getMakanan(): Call<List<makanan>>

    @Multipart
    @POST("insert_makanan.php")
    fun insertMakanan(
        @Part gambar: MultipartBody.Part,
        @Part("makanan") makanan: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody
    ): Call<ResponseBody>

    @Multipart
    @POST("update_makanan.php")
    fun updateMakanan(
        @Part("id") id: RequestBody,
        @Part gambar: MultipartBody.Part,
        @Part("makanan") makanan: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("delete_makanan.php")
    fun deleteMakanan(
        @Field("id") id: Int
    ): Call<ResponseBody>
}
