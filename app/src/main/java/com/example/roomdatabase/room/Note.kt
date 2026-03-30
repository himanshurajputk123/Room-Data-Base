package com.example.roomdatabase.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notesTable")
data class Note (
    val title: String,
    val description: String,
    val priority: Int,
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
)