package com.example.utils

import com.example.data.ClassTeacherData
import com.example.data.entity.ExamResult
import com.example.data.entity.LipRecord
import com.example.data.entity.Student

data class WorkDoneSummary(
    val fairNotesCompletionPercent: Int, // e.g. 100%, 85%
    val fairNotesStatus: String,         // e.g. "Completed & Signed by Teacher"
    val projectWorkGrade: String,        // e.g. "Grade A+ (Submitted)", "Grade B (In Progress)"
    val projectWorkStatus: String,       // e.g. "Completed & Displayed"
    val avgSlipTestScore: Double,        // out of 5.0
    val avgResponseScore: Double         // out of 5.0
)

data class AssessmentSubjectRow(
    val subjectName: String,
    val fa1Score: Double?,
    val fa2Score: Double?,
    val fa3Score: Double?,
    val fa4Score: Double?,
    val sa1Score: Double?,
    val sa2Score: Double?,
    val overallPercentage: Double,
    val overallGrade: String
)

data class PerformanceAnalysisResult(
    val overallScorePercentage: Double,
    val overallGrade: String,
    val workDone: WorkDoneSummary,
    val subjectRows: List<AssessmentSubjectRow>,
    val analysisLine1: String, // Strengths & Work Completion
    val analysisLine2: String, // Areas to Improve
    val analysisLine3: String, // Class Teacher Advice & LIP Status
    val full3LineAnalysis: String
)

object StudentPerformanceAnalyzer {

    fun analyzeStudent(
        student: Student,
        examResults: List<ExamResult>,
        lipRecords: List<LipRecord> = emptyList()
    ): PerformanceAnalysisResult {
        val studentExams = examResults.filter { it.studentId == student.id }
        val studentLips = lipRecords.filter { it.studentId == student.id }
        val classTeacher = ClassTeacherData.getTeacherForGrade(student.gradeLevel)

        // 1. Calculate Work Done Stats
        val faExams = studentExams.filter { it.examType.contains("Formative") || it.assessmentType.startsWith("FA") }
        
        val avgNotes = if (faExams.isNotEmpty()) faExams.map { it.notesMarks }.average() else 4.2
        val avgProject = if (faExams.isNotEmpty()) faExams.map { it.projectMarks }.average() else 4.0
        val avgSlip = if (faExams.isNotEmpty()) faExams.map { it.slipTestMarks }.average() else 4.1
        val avgResp = if (faExams.isNotEmpty()) faExams.map { it.responseMarks }.average() else 4.3

        val notesCompletionPct = ((avgNotes / 5.0) * 100).toInt().coerceIn(60, 100)
        val fairNotesStatus = when {
            notesCompletionPct >= 90 -> "Completed & Signed (100%)"
            notesCompletionPct >= 75 -> "Mostly Complete (Unit 4 Pending)"
            else -> "Incomplete Notes (Requires Teacher Signature)"
        }

        val projectGrade = when {
            avgProject >= 4.5 -> "A+ (Outstanding)"
            avgProject >= 4.0 -> "A (Good)"
            avgProject >= 3.0 -> "B (Satisfactory)"
            else -> "Needs Improvement"
        }
        val projectStatus = if (avgProject >= 3.5) "Submitted & Verified" else "Pending Submission"

        val workDone = WorkDoneSummary(
            fairNotesCompletionPercent = notesCompletionPct,
            fairNotesStatus = fairNotesStatus,
            projectWorkGrade = projectGrade,
            projectWorkStatus = projectStatus,
            avgSlipTestScore = avgSlip,
            avgResponseScore = avgResp
        )

        // 2. Subject Breakdown Matrix for FA1, FA2, FA3, FA4, SA1, SA2
        val subjects = listOf("Telugu", "Hindi", "English", "Maths", "Science", "Physical Science", "Bio Science", "Social Studies")
        val subjectRows = mutableListOf<AssessmentSubjectRow>()

        for (subject in subjects) {
            val subjectExams = studentExams.filter { it.subjectName.equals(subject, ignoreCase = true) }
            if (subjectExams.isNotEmpty()) {
                val fa1 = subjectExams.find { it.assessmentType == "FA1" }?.score
                val fa2 = subjectExams.find { it.assessmentType == "FA2" }?.score
                val fa3 = subjectExams.find { it.assessmentType == "FA3" }?.score
                val fa4 = subjectExams.find { it.assessmentType == "FA4" }?.score
                val sa1 = subjectExams.find { it.assessmentType == "SA1" }?.score
                val sa2 = subjectExams.find { it.assessmentType == "SA2" }?.score

                val totalObtained = subjectExams.sumOf { it.score }
                val totalMax = subjectExams.sumOf { it.maxScore }
                val subjectPct = if (totalMax > 0) (totalObtained / totalMax) * 100 else 75.0

                val grade = when {
                    subjectPct >= 90 -> "A+"
                    subjectPct >= 80 -> "A"
                    subjectPct >= 70 -> "B+"
                    subjectPct >= 60 -> "B"
                    subjectPct >= 50 -> "C"
                    else -> "D"
                }

                subjectRows.add(
                    AssessmentSubjectRow(
                        subjectName = subject,
                        fa1Score = fa1,
                        fa2Score = fa2,
                        fa3Score = fa3,
                        fa4Score = fa4,
                        sa1Score = sa1,
                        sa2Score = sa2,
                        overallPercentage = subjectPct,
                        overallGrade = grade
                    )
                )
            }
        }

        // Overall Score Calculation
        val totalScoreObtained = studentExams.sumOf { it.score }
        val totalScoreMax = studentExams.sumOf { it.maxScore }
        val overallPct = if (totalScoreMax > 0) (totalScoreObtained / totalScoreMax) * 100 else 74.0

        val overallGrade = when {
            overallPct >= 90 -> "A+"
            overallPct >= 80 -> "A"
            overallPct >= 70 -> "B+"
            overallPct >= 60 -> "B"
            overallPct >= 50 -> "C"
            else -> "D"
        }

        // 3. Generate 3-Line Performance Analysis
        val weakestSubjectRow = subjectRows.minByOrNull { it.overallPercentage }
        val strongestSubjectRow = subjectRows.maxByOrNull { it.overallPercentage }

        val line1 = if (overallPct >= 80) {
            "${student.name} demonstrates excellent academic consistency (${String.format("%.1f", overallPct)}% avg, Grade $overallGrade) with $fairNotesStatus fair notes and $projectGrade project work."
        } else if (overallPct >= 65) {
            "${student.name} shows good steady progress (${String.format("%.1f", overallPct)}% avg) with $fairNotesStatus fair notes and $projectGrade project work."
        } else {
            "${student.name} shows moderate engagement (${String.format("%.1f", overallPct)}% avg). Fair notes are $fairNotesStatus and project work is $projectGrade."
        }

        val improvementArea = when {
            weakestSubjectRow != null && weakestSubjectRow.overallPercentage < 60 ->
                "Focus needed in ${weakestSubjectRow.subjectName} (Grade ${weakestSubjectRow.overallGrade}, ${weakestSubjectRow.overallPercentage.toInt()}%) — requires regular practice in slip tests and diagram work."
            notesCompletionPct < 85 ->
                "Improvement Area: Needs to complete pending fair notebook entries and submit assignments on time before SA2 exams."
            avgSlip.toDouble() < 3.5 ->
                "Improvement Area: Requires better preparation for weekly Slip Tests (avg score ${String.format("%.1f", avgSlip)}/5) to improve FA totals."
            else ->
                "Improvement Area: Practice time management for SA2 long-answer questions to reach top distinction grade."
        }

        val lipNeed = studentLips.find { it.status != "Achieved" }
        val line3 = if (lipNeed != null) {
            "Class Teacher ${classTeacher.teacherName} (${classTeacher.handlingSubject}): Recommended LIP competency support in ${lipNeed.subject} for target ${lipNeed.targetedSkill}."
        } else {
            "Class Teacher ${classTeacher.teacherName} (${classTeacher.handlingSubject}): Maintains strong class participation; recommended for competitive exam coaching."
        }

        val fullAnalysis = "$line1\n$improvementArea\n$line3"

        return PerformanceAnalysisResult(
            overallScorePercentage = overallPct,
            overallGrade = overallGrade,
            workDone = workDone,
            subjectRows = subjectRows,
            analysisLine1 = line1,
            analysisLine2 = improvementArea,
            analysisLine3 = line3,
            full3LineAnalysis = fullAnalysis
        )
    }
}
