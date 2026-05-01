package com.example.tasklocationapp

import retrofit2.http.GET

interface TasksApi {

    @GET("tasks-with-coordinates")
    suspend fun getTasks(): List<RemoteTaskDto>
}
