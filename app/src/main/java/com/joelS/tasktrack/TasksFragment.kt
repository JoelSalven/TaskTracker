package com.joelS.tasktrack

import android.os.Bundle

import androidx.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class TasksFragment : Fragment(R.layout.fragment_tasks) {

    private lateinit var dao: TaskDao
    private lateinit var adapter: TaskAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = Db.get(requireContext()).taskDao()

        val gridView = view.findViewById<GridView>(R.id.taskGrid)
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val taskStatusNum = view.findViewById<TextView>(R.id.taskStatusNum)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        adapter = TaskAdapter(
            requireContext(),
            ArrayList(),
            onCheckedChange = { task, isChecked ->
                viewLifecycleOwner.lifecycleScope.launch {
                    dao.update(task.copy(done = isChecked))
                }
            },
            // Confirmation dialog
            onDelete = { task ->
                if (prefs.getBoolean("confirm_delete", true)) {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Delete task?")
                        .setMessage(task.title)
                        .setPositiveButton("Delete") { _, _ ->
                            viewLifecycleOwner.lifecycleScope.launch { dao.delete(task) }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                } else {
                    viewLifecycleOwner.lifecycleScope.launch { dao.delete(task) }
                }

            }
        )
        gridView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            dao.getAll().collect { list ->
                adapter.clear()
                adapter.addAll(list)

                val done = list.count { it.done }

                taskStatusNum.text = if (list.isEmpty()) {
                    "No tasks yet"
                } else {
                    getString(R.string.tasks_status, done, list.size)
                }

                progressBar.max = list.size
                progressBar.progress = done
            }
        }

        view.findViewById<Button>(R.id.addButton).setOnClickListener {
            showAddPopup()
        }
    }

    private fun showAddPopup() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.add_task_layout, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        val newTaskText: EditText = dialogView.findViewById(R.id.newTaskText)
        val saveButton: Button = dialogView.findViewById(R.id.saveButton)
        val cancelButton: Button = dialogView.findViewById(R.id.cancelButton)

        saveButton.setOnClickListener {
            val enteredData = newTaskText.text.toString()
            if (enteredData.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a task", Toast.LENGTH_SHORT).show()
            } else {
                viewLifecycleOwner.lifecycleScope.launch {
                    dao.insert(TaskModel(title = enteredData))
                }
                dialog.dismiss()
            }
        }
        cancelButton.setOnClickListener { dialog.dismiss() }

        dialog.show()

    }

}