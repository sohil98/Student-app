package com.example.pbl.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ERPViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AttendanceDatabase.getDatabase(application)
    private val assignmentDao = db.assignmentDao()
    private val attendanceDao = db.attendanceDao()
    private val examDao = db.examDao()
    private val feeDao = db.feeDao()
    private val feedbackDao = db.feedbackDao()

    val allAssignments: Flow<List<Assignment>> = assignmentDao.getAllAssignments()
    val allAttendance: Flow<List<AttendanceRecord>> = attendanceDao.getAllRecords()
    val allExamRecords: Flow<List<ExamRecord>> = examDao.getAllExamRecords()
    val allFeeRecords: Flow<List<FeeRecord>> = feeDao.getAllFeeRecords()
    val allFeedback: Flow<List<Feedback>> = feedbackDao.getAllFeedback()

    fun getRecordsForStudent(studentId: String): Flow<List<AttendanceRecord>> {
        return attendanceDao.getRecordsForStudent(studentId)
    }

    fun getExamRecordsForStudent(studentId: String): Flow<List<ExamRecord>> {
        return examDao.getExamRecordsForStudent(studentId)
    }

    fun getFeeRecordForStudent(studentId: String): Flow<FeeRecord?> {
        return feeDao.getFeeRecordForStudent(studentId)
    }

    fun submitFeedback(name: String, studentId: String, subject: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            feedbackDao.insertFeedback(
                Feedback(
                    studentName = name,
                    studentId = studentId,
                    subject = subject,
                    rating = rating,
                    comment = comment,
                    date = date
                )
            )
        }
    }

    fun uploadAssignment(name: String, studentId: String, subject: String, uri: Uri, fileName: String, section: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            assignmentDao.insertAssignment(
                Assignment(
                    studentName = name,
                    studentId = studentId,
                    subject = subject,
                    fileName = fileName,
                    fileUri = uri.toString(),
                    uploadDate = date,
                    section = section,
                    isTeacherAssigned = false
                )
            )
        }
    }

    fun assignAssignment(teacherName: String, subject: String, fileName: String, fileUri: String, deadline: String, section: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            assignmentDao.insertAssignment(
                Assignment(
                    studentName = teacherName,
                    studentId = "TEACHER",
                    subject = subject,
                    fileName = fileName,
                    fileUri = fileUri,
                    uploadDate = date,
                    section = section,
                    isTeacherAssigned = true,
                    deadline = deadline
                )
            )
        }
    }

    suspend fun isAttendanceAlreadyMarkedForSubject(subject: String, section: String): Boolean {
        val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDay = dayFormat.format(Date())
        val datePattern = "$currentDay%"
        val subjectPattern = "$subject%"
        return attendanceDao.isAttendanceMarkedForSubject(section, subjectPattern, datePattern)
    }

    fun markAttendance(name: String, studentId: String, section: String, lecture: String, status: String) {
        viewModelScope.launch {
            val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val currentDay = dayFormat.format(Date())
            val datePattern = "$currentDay%"
            
            val existingRecord = attendanceDao.getRecordForStudentSubjectDate(studentId, lecture, datePattern)
            
            if (existingRecord != null) {
                // Update existing record for this timeslot on this day
                attendanceDao.insert(existingRecord.copy(status = status))
            } else {
                // Create new record
                val fullDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                attendanceDao.insert(
                    AttendanceRecord(
                        studentName = name,
                        studentId = studentId,
                        section = section,
                        date = fullDate,
                        lecture = lecture,
                        status = status
                    )
                )
            }
        }
    }

    fun addExamRecord(studentId: String, studentName: String, subject: String, examName: String, marks: Int, total: Int, grade: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            examDao.insert(
                ExamRecord(
                    studentId = studentId,
                    studentName = studentName,
                    subject = subject,
                    examName = examName,
                    marksObtained = marks,
                    totalMarks = total,
                    date = date,
                    grade = grade
                )
            )
        }
    }

    fun payFees(studentId: String, studentName: String, method: String, details: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            feeDao.insert(
                FeeRecord(
                    studentId = studentId,
                    studentName = studentName,
                    tuitionFee = 15000.0,
                    developmentFee = 5000.0,
                    libraryFee = 3000.0,
                    sportsFee = 2000.0,
                    totalAmount = 25000.0,
                    paymentMethod = method,
                    paymentDetails = details,
                    paymentDate = date,
                    isPaid = true
                )
            )
        }
    }
}
