package com.example.pbl.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getRecordsForStudent(studentId: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId AND lecture = :lecture AND date LIKE :datePattern LIMIT 1")
    suspend fun getRecordForStudentSubjectDate(studentId: String, lecture: String, datePattern: String): AttendanceRecord?

    @Query("SELECT EXISTS(SELECT 1 FROM attendance_records WHERE section = :section AND lecture LIKE :subjectPattern AND date LIKE :datePattern)")
    suspend fun isAttendanceMarkedForSubject(section: String, subjectPattern: String, datePattern: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecord)

    @Update
    suspend fun update(record: AttendanceRecord)

    @Delete
    suspend fun delete(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()
}
