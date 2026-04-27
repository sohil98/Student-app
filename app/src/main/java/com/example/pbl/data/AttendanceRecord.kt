package com.example.pbl.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val studentName: String,
    val studentId: String,
    val section: String,
    val date: String,    // e.g., "2023-10-27"
    val lecture: String, // e.g., "Lecture 1: Mobile App Dev"
    val status: String   // "Present" or "Absent"
)
