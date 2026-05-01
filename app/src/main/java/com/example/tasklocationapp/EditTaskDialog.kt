package com.example.tasklocationapp

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment

class EditTaskDialog(
    private val oldTask: TaskModel,
    private val onEdit: (TaskModel) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_add_task)

        val titleInput = dialog.findViewById<EditText>(R.id.inputTitle)
        val dateInput = dialog.findViewById<EditText>(R.id.inputDate)
        val coordsInput = dialog.findViewById<EditText>(R.id.inputCoords)
        val btnSave = dialog.findViewById<Button>(R.id.btnSave)

        titleInput.setText(oldTask.title)
        dateInput.setText(oldTask.date)
        coordsInput.setText(oldTask.coords)

        btnSave.setOnClickListener {
            val updatedTask = TaskModel(
                title = titleInput.text.toString(),
                date = dateInput.text.toString(),
                coords = coordsInput.text.toString(),
                isDone = oldTask.isDone,
                id = oldTask.id
            )
            onEdit(updatedTask)
            dismiss()
        }

        return dialog
    }
}
