package com.example.tasklocationapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var prefs: SharedPreferencesHelper

    private var taskList = mutableListOf<TaskModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_task_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = SharedPreferencesHelper(requireContext())

        taskList = prefs.loadTasksList()

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = TaskAdapter(
            tasks = taskList,
            onItemClick = { task ->
                openTaskDetail(task)
            },
            onStatusChanged = { task ->
                prefs.updateTaskDone(task.id, task.isDone)
                Snackbar.make(view, "Task updated", Snackbar.LENGTH_SHORT).show()
            }
        )

        recyclerView.adapter = adapter

        val btnAdd = view.findViewById<Button>(R.id.btnAddTask)
        btnAdd.setOnClickListener {
            openAddDialog()
        }

        val btnRefresh = view.findViewById<Button>(R.id.btnRefresh)
        btnRefresh.setOnClickListener {
            loadTasksFromServer()
        }
    }

    private fun openTaskDetail(task: TaskModel) {
        val fragment = TaskDetailFragment()
        val bundle = Bundle()

        bundle.putString("id", task.id)
        bundle.putString("title", task.title)
        bundle.putString("date", task.date)
        bundle.putString("coords", task.coords)
        bundle.putBoolean("isDone", task.isDone)

        fragment.arguments = bundle

        requireActivity().supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun openAddDialog() {
        val dialog = AddTaskDialog { newTask ->
            prefs.addTask(newTask)
            taskList.add(newTask)
            adapter.notifyItemInserted(taskList.size - 1)
            Snackbar.make(requireView(), "Task added", Snackbar.LENGTH_SHORT).show()
        }
        dialog.show(parentFragmentManager, "addDialog")
    }

    private fun loadTasksFromServer() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val remoteTasks = withContext(Dispatchers.IO) {
                    ApiClient.api.getTasks()
                }

                val localTasks = prefs.loadTasksList()
                val merged = mergeTasks(localTasks, remoteTasks)

                taskList.clear()
                taskList.addAll(merged)
                prefs.saveTasksList(taskList)
                adapter.notifyDataSetChanged()

                Snackbar.make(requireView(), "Tasks refreshed", Snackbar.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error loading tasks", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun mergeTasks(
        local: MutableList<TaskModel>,
        remoteDtos: List<RemoteTaskDto>
    ): MutableList<TaskModel> {
        val localById = local.associateBy { it.id }.toMutableMap()
        val result = mutableListOf<TaskModel>()

        for (dto in remoteDtos) {
            val existing = localById[dto.id]
            if (existing != null) {
                result.add(
                    existing.copy(
                        title = dto.title,
                        date = dto.date,
                        coords = dto.coords
                    )
                )
                localById.remove(dto.id)
            } else {
                result.add(
                    TaskModel(
                        title = dto.title,
                        date = dto.date,
                        coords = dto.coords,
                        isDone = false,
                        id = dto.id
                    )
                )
            }
        }

        result.addAll(localById.values)

        return result
    }
}
