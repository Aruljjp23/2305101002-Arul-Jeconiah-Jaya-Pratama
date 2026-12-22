package com.example.mywebserviceapp

import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.http.*

data class User(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val jurusan: String? = null,
    val age: Int? = null
)

data class ApiResponse(
    val message: String? = null,
    val data: JsonElement? = null,
    val user: User? = null
)

data class PostRequest(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val jurusan: String? = null,
    val age: Int? = null
)

interface ApiService {
    @GET("api/data")
    fun getData(): Call<ApiResponse>

    @POST("api/data")
    fun sendData(@Body request: PostRequest): Call<ApiResponse>

    // Update data berdasarkan ID (PUT /api/data/{id})
    @PUT("api/data/{id}")
    fun updateData(
        @Path("id") id: String,
        @Body request: PostRequest
    ): Call<ApiResponse>

    // Hapus data berdasarkan ID (DELETE /api/data/{id})
    @DELETE("api/data/{id}")
    fun deleteData(
        @Path("id") id: String
    ): Call<ApiResponse>
}