package com.example.to_do_list.data.model

import com.google.firebase.firestore.PropertyName

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",

    @get:PropertyName("completed")
    @set:PropertyName("completed")
    var isCompleted: Boolean = false
)
