package com.example.pbl.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getExamRecordsForStudent(studentId: String): Flow<List<ExamRecord>>

    @Query("SELECT * FROM exam_records ORDER BY date DESC")
    fun getAllExamRecords(): Flow<List<ExamRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ExamRecord)

    @Delete
    suspend fun delete(record: ExamRecord)
}
