package com.example.to_do_list.data.repository

import com.example.to_do_list.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await


class TaskRepository {
    private val db = FirebaseFirestore.getInstance()
    private val tasksCollection = db.collection("tasks")
    
    fun getTask(): Flow<List<Task>> = callbackFlow { 
        val subscription = tasksCollection.addSnapshotListener { snapshots, exception ->
            if (exception != null){
                close(null)
                return@addSnapshotListener
            }
            if(snapshots != null) {
                val task = snapshots.toObjects(Task::class.java)
                trySend(task)
            }
        }

        awaitClose { subscription.remove() }
    }

    suspend fun addTask(task: Task): Boolean{
        return try{
            val documentRef = tasksCollection.document()
            val newTask = task.copy(id = documentRef.id)

            documentRef.set(newTask).await()
            true
        } catch (e: Exception){
            e.printStackTrace()
            false
        }
    }

    suspend fun updateTask(task: Task): Boolean{
        return try{
            tasksCollection.document(task.id).set(task).await()
            true
        } catch (e: Exception){
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteTask(taskId: String): Boolean {
        return try {
            tasksCollection.document(taskId).delete().await()
            true
        }  catch (e: Exception){
            e.printStackTrace()
            false
        }
    }
}