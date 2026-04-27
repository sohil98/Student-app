package com.example.pbl.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AttendanceDatabase.getDatabase(application).attendanceDao()
    
    val allRecords = dao.getAllRecords()

    fun getRecordsForStudent(studentId: String): Flow<List<AttendanceRecord>> {
        return dao.getRecordsForStudent(studentId)
    }

    fun addRecord(name: String, studentId: String, section: String, lecture: String, status: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
            dao.insert(
                AttendanceRecord(
                    studentName = name,
                    studentId = studentId,
                    section = section,
                    date = date,
                    lecture = lecture,
                    status = status
                )
            )
        }
    }
}
