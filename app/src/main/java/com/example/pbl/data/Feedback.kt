package com.example.pbl.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback_records")
data class Feedback(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val studentName: String,
    val studentId: String,
    val subject: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val date: String
)
