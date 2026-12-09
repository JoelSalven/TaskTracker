package com.joelS.tasktrack


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView



class TaskAdapter(
    context: Context,
    list: ArrayList<TaskModel>,
    private val onCheckedChange: (TaskModel, Boolean) -> Unit,
    private val onDelete: (TaskModel) -> Unit
) : ArrayAdapter<TaskModel?>(context, 0, list as List<TaskModel?>) {

    var editMode = false
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {

        val itemView = view ?: LayoutInflater.from(context)
            .inflate(R.layout.task_layout, parent, false)

        val model: TaskModel = getItem(position)!!
        val textView = itemView.findViewById<TextView>(R.id.taskLayText)
        val checkBox = itemView.findViewById<CheckBox>(R.id.taskCB)
        val deleteButton = itemView.findViewById<ImageButton>(R.id.deleteButton)

        textView.text = model.title

        // remove the old listener first, so setting isChecked doesn't trigger a save
        checkBox.setOnCheckedChangeListener(null)
        checkBox.isChecked = model.done

        checkBox.setOnCheckedChangeListener { _, isChecked ->
            onCheckedChange(model, isChecked)
        }

        //deleteButton.visibility = if (editMode) View.VISIBLE else View.GONE
        deleteButton.setOnClickListener {
            onDelete(model)
        }
       // booleanView.boolean = model.check
        return itemView
    }
}