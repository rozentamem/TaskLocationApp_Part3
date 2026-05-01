package com.example.tasklocationapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar

class TaskDetailFragment : Fragment() {

    private lateinit var prefs: SharedPreferencesHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_task_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = SharedPreferencesHelper(requireContext())

        val id = arguments?.getString("id") ?: ""
        val title = arguments?.getString("title") ?: ""
        val date = arguments?.getString("date") ?: ""
        val coords = arguments?.getString("coords") ?: ""
        val isDone = arguments?.getBoolean("isDone") ?: false

        val titleText = view.findViewById<TextView>(R.id.detailTitle)
        val dateText = view.findViewById<TextView>(R.id.detailDate)
        val coordsText = view.findViewById<TextView>(R.id.detailCoords)
        val switchDone = view.findViewById<Switch>(R.id.switchDone)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)

        titleText.text = title
        dateText.text = date
        coordsText.text = coords
        switchDone.isChecked = isDone

        switchDone.setOnCheckedChangeListener { _, checked ->
            prefs.updateTaskDone(id, checked)
            Snackbar.make(view, "Status updated", Snackbar.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            prefs.deleteTask(id)
            Snackbar.make(view, "Task deleted", Snackbar.LENGTH_SHORT).show()
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        btnEdit.setOnClickListener {
            val dialog = EditTaskDialog(
                oldTask = TaskModel(title, date, coords, isDone, id)
            ) { updatedTask ->
                prefs.updateTask(id, updatedTask)
                Snackbar.make(view, "Task updated", Snackbar.LENGTH_SHORT).show()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            dialog.show(parentFragmentManager, "editDialog")
        }
    }
}
