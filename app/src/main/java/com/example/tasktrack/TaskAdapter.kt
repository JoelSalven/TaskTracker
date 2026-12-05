package com.example.tasktrack

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView


class Adapter(
    context: Context,
    list: ArrayList<TaskModel>
) : ArrayAdapter<TaskModel?>(context, 0, list as List<TaskModel?>) {

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {

        var itemView = view
        if (itemView == null) {
            itemView = LayoutInflater.from(context).inflate(R.layout.task_layout, parent, false)
        }

        val model: TaskModel? = getItem(position)
        val textView = itemView!!.findViewById<TextView>(R.id.taskLayText)
        //val booleanView = itemView.findViewById<BooleanView>(R.id.taskCB)

        textView.text = model!!.taskName
       // booleanView.boolean = model.check
        return itemView
    }
}