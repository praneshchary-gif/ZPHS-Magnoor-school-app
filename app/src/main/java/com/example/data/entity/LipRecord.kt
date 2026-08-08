package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lip_records",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["studentId"])]
)
data class LipRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val subject: String = "Telugu",     // "Telugu", "Hindi", "English", "Maths", "Science", "Physical Science", "Bio Science", "Social Studies"
    val competencyNumber: Int = 1,      // Competency Index (1 to 3, 4, or 6)
    val competencyName: String = "",    // e.g., "Competency 1: Problem Solving"
    val programType: String = "LIP Competency", // "Literacy", "Numeracy", "Subject Competency"
    val currentLevel: String,           // "L1: Beginning", "L2: Developing", "L3: Competent / Achieved"
    val targetLevel: String = "L3: Competent / Achieved",
    val targetedSkill: String = "",     // e.g. "Long Division & Fractions", "Poetry Reading & Recitation"
    val interventionPlan: String = "",  // Remedial action plan
    val weeklyProgress: Int = 0,        // Percentage 0-100
    val status: String = "Achieved",     // "Needs Practice", "Developing", "Achieved"
    val tutorNotes: String = "",
    val lastUpdatedDate: String
)

