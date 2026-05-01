package com.example.tasklocationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: List<TaskModel>,
    private val onItemClick: (TaskModel) -> Unit,
    private val onStatusChanged: (TaskModel) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.itemTitle)
        val date: TextView = view.findViewById(R.id.itemDate)
        val switchDone: Switch = view.findViewById(R.id.itemSwitch)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.title.text = task.title
        holder.date.text = task.date
        holder.switchDone.isChecked = task.isDone

        holder.itemView.setOnClickListener {
            onItemClick(task)
        }

        holder.switchDone.setOnCheckedChangeListener { _, checked ->
            task.isDone = checked
            onStatusChanged(task)
        }
    }

    override fun getItemCount(): Int = tasks.size
}
