package com.example.pbl.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FeeDao {
    @Query("SELECT * FROM fee_records WHERE studentId = :studentId")
    fun getFeeRecordForStudent(studentId: String): Flow<FeeRecord?>

    @Query("SELECT * FROM fee_records ORDER BY paymentDate DESC")
    fun getAllFeeRecords(): Flow<List<FeeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FeeRecord)

    @Update
    suspend fun update(record: FeeRecord)
}
