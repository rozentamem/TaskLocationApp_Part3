package com.example.tasklocationapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api-labs.wiremockapi.cloud/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: TasksApi = retrofit.create(TasksApi::class.java)
}
