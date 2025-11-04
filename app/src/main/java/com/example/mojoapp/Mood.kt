package com.example.mojoapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_table")
data class Mood(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mood: String, // added this line ✅
    val emoji: String,
    val timestamp: Long = System.currentTimeMillis()
)
