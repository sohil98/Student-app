package com.example.pbl.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_records")
data class ExamRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String = "",
    val subject: String,
    val examName: String, // e.g., "Mid-Term", "Final"
    val marksObtained: Int,
    val totalMarks: Int,
    val date: String,
    val grade: String
)
