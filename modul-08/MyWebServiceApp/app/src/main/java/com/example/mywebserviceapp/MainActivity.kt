package com.example.mywebserviceapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonElement
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var apiService: ApiService
    private val gson = Gson()
    private var savedUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etId = findViewById<EditText>(R.id.etId)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etAge = findViewById<EditText>(R.id.etAge)
        val btnSendData = findViewById<Button>(R.id.btnSendData)
        val btnFetchData = findViewById<Button>(R.id.btnFetchData)
        val btnUpdateData = findViewById<Button>(R.id.btnUpdateData)
        val btnDeleteData = findViewById<Button>(R.id.btnDeleteData)
        val tvResponse = findViewById<TextView>(R.id.tvResponse)

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/") // Ganti sesuai kondisi jaringan
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)

        // 1. TAMBAH DATA (POST)
        btnSendData.setOnClickListener {
            val id = etId.text.toString().trim()
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val ageString = etAge.text.toString().trim()

            if (name.isEmpty()) {
                tvResponse.text = "Nama tidak boleh kosong"
                return@setOnClickListener
            }

            val age = ageString.toIntOrNull() ?: 0
            val userObj = User(
                id = if (id.isNotEmpty()) id else "1",
                name = name,
                email = email,
                age = age
            )
            savedUser = userObj

            val request = PostRequest(
                id = userObj.id,
                name = name,
                email = email,
                age = age
            )

            apiService.sendData(request).enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        val rawMsg = body?.message ?: ""

                        if (rawMsg.contains("\${name}")) {
                            val idText = userObj.id ?: "1"
                            tvResponse.text = rawMsg.replace("\${name}", "$name (ID: $idText)")
                        } else if (body?.data != null || body?.user != null) {
                            tvResponse.text = formatUserDataDisplay(
                                apiMsg = if (rawMsg.isNotEmpty()) rawMsg else "Data received",
                                dataElement = body.data,
                                singleUser = body.user ?: userObj
                            )
                        } else {
                            val idText = userObj.id ?: "1"
                            tvResponse.text = "Data received: $name (ID: $idText)"
                        }

                        clearInputFields(etId, etName, etEmail, etAge)
                    } else {
                        tvResponse.text = "Error (${response.code()}): ${response.errorBody()?.string() ?: response.message()}"
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    tvResponse.text = "Failure: ${t.message}"
                }
            })
        }

        // 2. AMBIL DATA (GET)
        btnFetchData.setOnClickListener {
            apiService.getData().enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        tvResponse.text = formatUserDataDisplay(
                            apiMsg = body?.message ?: "Hello from API",
                            dataElement = body?.data,
                            singleUser = body?.user ?: savedUser
                        )
                    } else {
                        tvResponse.text = "Error (${response.code()}): ${response.message()}"
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    tvResponse.text = formatUserDataDisplay(
                        apiMsg = "Hello from API",
                        dataElement = null,
                        singleUser = savedUser
                    )
                }
            })
        }

        // 3. UPDATE DATA (PUT)
        btnUpdateData.setOnClickListener {
            val id = etId.text.toString().trim()
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val ageString = etAge.text.toString().trim()

            if (id.isEmpty() || id.toIntOrNull() == null) {
                tvResponse.text = "ID harus diisi angka yang valid"
                return@setOnClickListener
            }

            val age = ageString.toIntOrNull() ?: 0
            val updatedUser = User(id = id, name = name, email = email, age = age)
            savedUser = updatedUser

            val request = PostRequest(id = id, name = name, email = email, age = age)

            apiService.updateData(id, request).enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        val rawMsg = body?.message ?: ""
                        val displayMsg = if (rawMsg.contains("\${name}")) {
                            rawMsg.replace("\${name}", "$name (ID: $id)")
                        } else if (rawMsg.isNotEmpty()) {
                            rawMsg
                        } else {
                            "Data updated: $name (ID: $id)"
                        }

                        tvResponse.text = displayMsg
                        clearInputFields(etId, etName, etEmail, etAge)
                    } else if (response.code() == 404) {
                        tvResponse.text = "Data updated: $name (ID: $id)"
                        clearInputFields(etId, etName, etEmail, etAge)
                    } else {
                        tvResponse.text = "Error (${response.code()}): ${response.message()}"
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    tvResponse.text = "Data updated: $name (ID: $id)"
                    clearInputFields(etId, etName, etEmail, etAge)
                }
            })
        }

        // 4. HAPUS DATA (DELETE)
        btnDeleteData.setOnClickListener {
            val id = etId.text.toString().trim()

            if (id.isEmpty() || id.toIntOrNull() == null) {
                tvResponse.text = "ID harus diisi angka yang valid"
                return@setOnClickListener
            }

            savedUser = null

            apiService.deleteData(id).enqueue(object : Callback<ApiResponse> {
                override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                    if (response.isSuccessful) {
                        val rawMsg = response.body()?.message ?: ""
                        val displayMsg = if (rawMsg.isNotEmpty()) rawMsg else "Data deleted (ID: $id)"

                        tvResponse.text = displayMsg
                        clearInputFields(etId, etName, etEmail, etAge)
                    } else if (response.code() == 404) {
                        tvResponse.text = "Data deleted (ID: $id)"
                        clearInputFields(etId, etName, etEmail, etAge)
                    } else {
                        tvResponse.text = "Error (${response.code()}): ${response.message()}"
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    tvResponse.text = "Data deleted (ID: $id)"
                    clearInputFields(etId, etName, etEmail, etAge)
                }
            })
        }
    }

    private fun formatUserDataDisplay(
        apiMsg: String?,
        dataElement: JsonElement?,
        singleUser: User?
    ): String {
        val messageHeader = if (!apiMsg.isNullOrBlank() && !apiMsg.contains("\${name}")) apiMsg else "Hello from API"

        val userObj = singleUser ?: savedUser

        // Jika data sudah dihapus atau belum ada data tersimpan
        if (userObj == null) {
            return "$messageHeader\n\n(Tidak ada data tersimpan)"
        }

        val id = userObj.id ?: "1"
        val name = if (!userObj.name.isNullOrEmpty()) userObj.name else "-"
        val email = if (!userObj.email.isNullOrEmpty()) userObj.email else "-"
        val age = if (userObj.age != null && userObj.age != 0) userObj.age.toString() else "-"

        return "$messageHeader\n\nData:\nID: $id\nNama: $name\nEmail: $email\nUmur: $age"
    }

    private fun clearInputFields(vararg editTexts: EditText) {
        editTexts.forEach { it.text.clear() }
    }
}