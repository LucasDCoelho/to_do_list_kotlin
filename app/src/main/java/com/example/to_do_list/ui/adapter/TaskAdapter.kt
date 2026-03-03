package com.example.to_do_list.ui.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.CheckBox
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.to_do_list.R
import com.example.to_do_list.data.model.Task

class TaskAdapter (
    private val onTaskCheckedChange: (Task) -> Unit,
    private val onDeleteClicked: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {
    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textTitle: TextView = itemView.findViewById(R.id.textTaskTitle)
        val textDescription: TextView = itemView.findViewById(R.id.textTaskDescription)
        val checkboxContainer: View = itemView.findViewById(R.id.checkboxCompleted)
        val iconCheck: ImageView = itemView.findViewById(R.id.iconCheck)
        val buttonDelete: View = itemView.findViewById(R.id.buttonDeleteTask)


        fun bind(task: Task) {
            textTitle.text = task.title
            if (task.description.isBlank()) {
                textDescription.visibility = View.GONE
            } else {
                textDescription.text = task.description
                textDescription.visibility = View.VISIBLE
            }

            applyCompletedState(task.isCompleted)

            checkboxContainer.setOnClickListener {
                onTaskCheckedChange(task)
            }
            buttonDelete.setOnClickListener {
                onDeleteClicked(task)
            }
        }
        private fun applyCompletedState(completed: Boolean) {
            if (completed) {
                itemView.setBackgroundResource(R.drawable.bg_card_task_completed)
                checkboxContainer.setBackgroundResource(R.drawable.bg_checkbox_checked)
                iconCheck.visibility = View.VISIBLE
                textTitle.paintFlags = textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                textTitle.setTextColor(itemView.context.getColor(R.color.on_surface_mid))
            } else {
                itemView.setBackgroundResource(R.drawable.bg_card_task)
                checkboxContainer.setBackgroundResource(R.drawable.bg_checkbox)
                iconCheck.visibility = View.GONE
                textTitle.paintFlags = textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                textTitle.setTextColor(itemView.context.getColor(R.color.on_surface))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class TaskDiffCallback : DiffUtil.ItemCallback<Task> (){
    override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
        return oldItem == newItem
    }
}