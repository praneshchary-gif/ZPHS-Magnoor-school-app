package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exam_results",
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
data class ExamResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val subjectName: String, // "Telugu", "Hindi", "English", "Maths", "Science", "Physical Science", "Bio Science", "Social Studies"
    val assessmentType: String = "FA1", // "FA1", "FA2", "FA3", "SA1", "SA2"
    val slipTestMarks: Double = 0.0,    // Max 5 marks (FA)
    val notesMarks: Double = 0.0,       // Max 5 marks (FA)
    val projectMarks: Double = 0.0,     // Max 5 marks (FA)
    val responseMarks: Double = 0.0,    // Max 5 marks (FA)
    val score: Double,                  // Total score (20 for FA, 80 for SA)
    val maxScore: Double = 20.0,        // 20.0 for FA, 80.0 for SA
    val gradeLetter: String,            // "A+", "A", "B+", "B", "C", "D"
    val term: String = "Term 1",        // "Term 1", "Term 2"
    val examType: String = "Formative Assessment", // "Formative Assessment (FA)" or "Summative Assessment (SA)"
    val dateRecorded: String,
    val teacherRemark: String = ""
)

