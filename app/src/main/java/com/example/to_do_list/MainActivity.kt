package com.example.to_do_list

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.to_do_list.data.model.Task
import com.example.to_do_list.ui.adapter.TaskAdapter
import com.example.to_do_list.ui.theme.To_do_listTheme
import com.example.to_do_list.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var taskAdapter: TaskAdapter

    private lateinit var textTaskCount: TextView
    private lateinit var progressBar: View
    private lateinit var emptyState: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        textTaskCount = findViewById(R.id.textTaskCount)
        progressBar   = findViewById(R.id.progressBar)
        emptyState    = findViewById(R.id.emptyState)

        setupRecyclerView()

        observeTasks()

        findViewById<ImageView>(R.id.fabAddTask).setOnClickListener {
            val timestamp = System.currentTimeMillis()

            viewModel.addTask(
                title = "Nova Tarefa $timestamp",
                description = "Descrição gerada automaticamente para teste."
            )
        }
    }

    private fun setupRecyclerView(){
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewTasks)

        taskAdapter = TaskAdapter(
            onTaskCheckedChange = { task ->
                viewModel.toggleTaskCompletion(task)
            },
            onDeleteClicked = { task ->
                viewModel.deleteTask(task.id)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)

        recyclerView.adapter = taskAdapter
    }

    private fun observeTasks(){
        lifecycleScope.launch {
            viewModel.tasks.collect { tasks ->
                taskAdapter.submitList(tasks)
                updateHeader(tasks)

                // Empty state
                emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun updateHeader(tasks: List<Task>) {
        val pending   = tasks.count { !it.isCompleted }
        val completed = tasks.count { it.isCompleted }
        val total     = tasks.size

        textTaskCount.text = "$pending pendentes · $completed concluídas"

        val fraction = if (total > 0) completed.toFloat() / total else 0f
        animateProgressBar(fraction)
    }

    private fun animateProgressBar(fraction: Float) {
        val parent = progressBar.parent as? View ?: return
        parent.post {
            val targetWidth = (parent.width * fraction).toInt()
            ValueAnimator.ofInt(progressBar.width, targetWidth).apply {
                duration = 600
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { anim ->
                    val lp = progressBar.layoutParams
                    lp.width = anim.animatedValue as Int
                    progressBar.layoutParams = lp
                }
                start()
            }
        }
    }
}
