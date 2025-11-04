package com.example.mojoapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_table")
data class Journal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val entryText: String,
    val timestamp: Long = System.currentTimeMillis()
)
