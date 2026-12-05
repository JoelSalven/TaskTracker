package com.example.tasktrack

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

class MainActivity : AppCompatActivity() {

    private lateinit var gridView: GridView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val editButton: Button = findViewById(R.id.editButton)

        editButton.setOnClickListener { view ->
            showEditPopup(view)
        }

        // Grid that shows the items (tasks) Input text. Later needs to be able to add and remove
        // certain items from the list. Also cloud sync mby? list.add example at the moment
        gridView = findViewById(R.id.taskGrid)
        val list = ArrayList<TaskModel>()

        list.add(TaskModel("Tiskaus"))
        list.add(TaskModel("Pyykkaus"))
        list.add(TaskModel("Palaveri"))
        list.add(TaskModel("Treeni"))
        list.add(TaskModel("Treffit"))
        //list.add(taskModel(findViewByID(R.id.newTaskText)))

        val adapter = TaskAdapter(this,list)
        gridView.adapter = adapter



    }

    fun showEditPopup(view: View) {

        //inflate the layout of the popup window
        val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val popupView = inflater.inflate(R.layout.add_task_layout, null)

        // create the popup window
        val width = LinearLayout.LayoutParams.MATCH_PARENT
        val height = LinearLayout.LayoutParams.MATCH_PARENT
        val focusable = true // lets taps outside the popup also dismiss it
        val popupWindow = PopupWindow(popupView, width, height, focusable)

        // register with instance
        val newTaskText: EditText = popupView.findViewById(R.id.newTaskText)

        //also register the submit button
        val saveButton: Button = popupView.findViewById(R.id.saveButton)


        saveButton.setOnClickListener {
            val enteredData: String = newTaskText.text.toString()

            if (enteredData.isEmpty()) {
                Toast.makeText(applicationContext, "Please enter a task", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(applicationContext, enteredData, Toast.LENGTH_SHORT).show()
                addTask(enteredData) // KESKEN

            }
        }

        // show the popup window
        //which view you pass in doesn't matter, it is only used for the window token
        popupWindow.showAtLocation(findViewById(android.R.id.content),
            Gravity.CENTER, 0, 0)

        //dismiss the popup window when touched. Currently Tapping anywhere closes.
        popupView.setOnTouchListener { _, _ ->
            popupWindow.dismiss()
            true
        }




    }

    private fun addTask(text: String) {
        tasks.add(text)
        TaskAdapter.notifyDataSetChanged() // refresh grid  KESKEN
    }

}

