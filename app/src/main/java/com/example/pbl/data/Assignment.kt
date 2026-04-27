package com.example.pbl.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val studentId: String,
    val subject: String,
    val fileName: String,
    val fileUri: String,
    val uploadDate: String,
    val section: String = "",
    val targetStudentId: String? = null,
    val isTeacherAssigned: Boolean = false,
    val deadline: String? = null,
    val password: String? = null
)
