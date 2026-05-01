package com.example.tasklocationapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesHelper(context: Context) {

    private val prefs = context.getSharedPreferences(
        "tasks_prefs", Context.MODE_PRIVATE
    )

    private val gson = Gson()

    fun saveTasksList(tasks: List<TaskModel>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString("tasks_list", json).apply()
    }

    fun loadTasksList(): MutableList<TaskModel> {
        val json = prefs.getString("tasks_list", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addTask(task: TaskModel) {
        val tasks = loadTasksList()
        tasks.add(task)
        saveTasksList(tasks)
    }

    fun updateTaskDone(id: String, isDone: Boolean) {
        val tasks = loadTasksList()
        val updated = tasks.map {
            if (it.id == id) it.copy(isDone = isDone) else it
        }
        saveTasksList(updated)
    }

    fun updateTask(oldId: String, newTask: TaskModel) {
        val tasks = loadTasksList()
        val updated = tasks.map {
            if (it.id == oldId) newTask else it
        }
        saveTasksList(updated)
    }

    fun deleteTask(id: String) {
        val tasks = loadTasksList().filter { it.id != id }
        saveTasksList(tasks)
    }
}
