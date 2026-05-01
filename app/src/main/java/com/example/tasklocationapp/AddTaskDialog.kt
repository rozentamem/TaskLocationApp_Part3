package com.example.tasklocationapp

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment

class AddTaskDialog(private val onAdd: (TaskModel) -> Unit) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_add_task)

        val titleInput = dialog.findViewById<EditText>(R.id.inputTitle)
        val dateInput = dialog.findViewById<EditText>(R.id.inputDate)
        val coordsInput = dialog.findViewById<EditText>(R.id.inputCoords)
        val btnSave = dialog.findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val task = TaskModel(
                titleInput.text.toString(),
                dateInput.text.toString(),
                coordsInput.text.toString()
            )
            onAdd(task)
            dismiss()
        }

        return dialog
    }
}
