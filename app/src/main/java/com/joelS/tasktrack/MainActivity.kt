package com.joelS.tasktrack

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var gridView: GridView
    private lateinit var dao: TaskDao
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val addButton: Button = findViewById(R.id.addButton)
        addButton.setOnClickListener { view ->
            showEditPopup(view)
        }

        // Create database and get DAO
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tasktracker-db"
        ).build()
        dao = db.taskDao()

        // Grid that shows the tasks
        gridView = findViewById(R.id.taskGrid)
        adapter = TaskAdapter(this, ArrayList()) { task, isChecked ->
            lifecycleScope.launch {
                dao.update(task.copy(done = isChecked))
            }
        }
        gridView.adapter = adapter

        lifecycleScope.launch {
            dao.getAll().collect { list ->
                adapter.clear()
                adapter.addAll(list)
            }
        }

    }

    fun showEditPopup(view: View) {

        //inflate the layout of the popup window
        val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView = inflater.inflate(R.layout.add_task_layout, null)

        // create the popup window
        val width = LinearLayout.LayoutParams.MATCH_PARENT
        val height = LinearLayout.LayoutParams.MATCH_PARENT
        val focusable = true
        val popupWindow = PopupWindow(popupView, width, height, focusable)

        // register views from the popup
        val newTaskText: EditText = popupView.findViewById(R.id.newTaskText)
        val saveButton: Button = popupView.findViewById(R.id.saveButton)
        val cancelButton: Button = popupView.findViewById(R.id.cancelButton)

        //Saves the task and adds it to the list
        saveButton.setOnClickListener {
            val enteredData: String = newTaskText.text.toString()

            if (enteredData.isEmpty()) {
                Toast.makeText(applicationContext, "Please enter a task", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(applicationContext, enteredData, Toast.LENGTH_SHORT).show()
                lifecycleScope.launch {
                    dao.insert(TaskModel(title = enteredData))
                }
                popupWindow.dismiss()
            }
        }

        // show the popup window
        popupWindow.showAtLocation(findViewById(android.R.id.content),
            Gravity.CENTER, 0, 0)

        //dismiss the popup window when touched. Currently Tapping anywhere closes.
        cancelButton.setOnClickListener {
            popupWindow.dismiss()
        }

    }

}

