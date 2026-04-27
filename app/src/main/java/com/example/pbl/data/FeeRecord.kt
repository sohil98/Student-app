package com.example.pbl.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fee_records")
data class FeeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val tuitionFee: Double,
    val developmentFee: Double,
    val libraryFee: Double,
    val sportsFee: Double,
    val totalAmount: Double,
    val paymentMethod: String, // "UPI", "Credit Card", etc.
    val paymentDetails: String, // Masked details or ID
    val paymentDate: String,
    val isPaid: Boolean = false
)
