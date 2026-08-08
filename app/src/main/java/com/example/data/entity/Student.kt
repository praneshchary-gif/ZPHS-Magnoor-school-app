package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentCode: String,
    val name: String,
    val penNo: String = "",        // UDISE+ Permanent Education Number
    val fatherName: String = "",   // UDISE+ Father Name
    val motherName: String = "",   // UDISE+ Mother Name
    val dob: String = "",          // UDISE+ Date of Birth (YYYY-MM-DD)
    val caste: String = "BC",       // UDISE+ Caste / Category (SC, ST, BC, OC, General)
    val aadharNo: String = "",     // UDISE+ Aadhaar Number
    val schoolStage: String,       // "CLASSES 6-7" or "CLASSES 8-10"
    val gradeLevel: String,        // e.g., "6th - A", "7th - B", "8th - C", "10th - A"
    val gender: String,            // "Male", "Female"
    val guardianName: String = "",
    val guardianPhone: String = "",
    val avatarColorHex: String = "#3F51B5"
)

