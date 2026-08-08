package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.SchoolDatabase
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.ExamResult
import com.example.data.entity.LipRecord
import com.example.data.entity.Student
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SchoolUiState(
    val students: List<Student> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val lipRecords: List<LipRecord> = emptyList(),
    val attendanceRecords: List<AttendanceRecord> = emptyList(),
    val selectedStage: String = "ALL", // "ALL", "CLASSES 6-7", or "CLASSES 8-10"
    val selectedClass: String = "All Classes",
    val selectedTerm: String = "All Terms",
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val searchQuery: String = "",
    val activeTab: Int = 0,
    val selectedStudentForReport: Student? = null,
    val notificationStudent: Student? = null,
    val notificationMessage: String? = null
)

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SchoolRepository

    private val _selectedStage = MutableStateFlow("ALL")
    private val _selectedClass = MutableStateFlow("All Classes")
    private val _selectedTerm = MutableStateFlow("All Terms")
    private val _selectedDate = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    private val _searchQuery = MutableStateFlow("")
    private val _activeTab = MutableStateFlow(0)
    private val _selectedStudentForReport = MutableStateFlow<Student?>(null)
    private val _notificationStudent = MutableStateFlow<Student?>(null)
    private val _notificationMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SchoolUiState>

    init {
        val database = SchoolDatabase.getDatabase(application, viewModelScope)
        repository = SchoolRepository(
            studentDao = database.studentDao(),
            examResultDao = database.examResultDao(),
            lipRecordDao = database.lipRecordDao(),
            attendanceDao = database.attendanceDao()
        )

        uiState = combine(
            repository.allStudents,
            repository.allExamResults,
            repository.allLipRecords,
            repository.allAttendanceRecords,
            _selectedStage,
            _selectedClass,
            _selectedTerm,
            _selectedDate,
            _searchQuery,
            _activeTab,
            _selectedStudentForReport,
            _notificationStudent
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val students = args[0] as List<Student>
            @Suppress("UNCHECKED_CAST")
            val examResults = args[1] as List<ExamResult>
            @Suppress("UNCHECKED_CAST")
            val lipRecords = args[2] as List<LipRecord>
            @Suppress("UNCHECKED_CAST")
            val attendanceRecords = args[3] as List<AttendanceRecord>
            val stage = args[4] as String
            val gradeClass = args[5] as String
            val term = args[6] as String
            val date = args[7] as String
            val query = args[8] as String
            val tab = args[9] as Int
            val reportStudent = args[10] as Student?
            val notifyStudent = args[11] as Student?

            SchoolUiState(
                students = students,
                examResults = examResults,
                lipRecords = lipRecords,
                attendanceRecords = attendanceRecords,
                selectedStage = stage,
                selectedClass = gradeClass,
                selectedTerm = term,
                selectedDate = date,
                searchQuery = query,
                activeTab = tab,
                selectedStudentForReport = reportStudent,
                notificationStudent = notifyStudent,
                notificationMessage = _notificationMessage.value
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SchoolUiState()
        )
    }

    fun setSchoolStage(stage: String) {
        _selectedStage.value = stage
        _selectedClass.value = "All Classes"
    }

    fun setSelectedClass(className: String) {
        _selectedClass.value = className
    }

    fun setSelectedTerm(term: String) {
        _selectedTerm.value = term
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveTab(tab: Int) {
        _activeTab.value = tab
    }

    fun setSelectedStudentForReport(student: Student?) {
        _selectedStudentForReport.value = student
    }

    fun openParentNotification(student: Student, message: String) {
        _notificationStudent.value = student
        _notificationMessage.value = message
    }

    fun dismissParentNotification() {
        _notificationStudent.value = null
        _notificationMessage.value = null
    }

    // Mutating actions with full UDISE+ support
    fun addStudent(
        name: String,
        penNo: String = "",
        fatherName: String = "",
        motherName: String = "",
        dob: String = "",
        caste: String = "BC",
        aadharNo: String = "",
        studentCode: String = "",
        stage: String,
        gradeLevel: String,
        gender: String,
        guardianName: String = "",
        guardianPhone: String = ""
    ) {
        viewModelScope.launch {
            val colors = listOf("#3F51B5", "#E91E63", "#009688", "#FF9800", "#9C27B0", "#673AB7", "#1E88E5", "#43A047")
            val randomColor = colors.random()
            val student = Student(
                name = name,
                penNo = penNo,
                fatherName = fatherName,
                motherName = motherName,
                dob = dob,
                caste = caste,
                aadharNo = aadharNo,
                studentCode = if (studentCode.isNotBlank()) studentCode else "PEN-${penNo.takeLast(6).ifEmpty { (System.currentTimeMillis() % 100000).toString() }}",
                schoolStage = stage,
                gradeLevel = gradeLevel,
                gender = gender,
                guardianName = if (guardianName.isNotBlank()) guardianName else fatherName,
                guardianPhone = guardianPhone,
                avatarColorHex = randomColor
            )
            repository.addStudent(student)
        }
    }

    // UDISE+ Batch Import Action
    fun importUdiseStudents(studentsList: List<Student>) {
        viewModelScope.launch {
            studentsList.forEach { student ->
                repository.addStudent(student)
            }
        }
    }

    // FA / SA Assessment Entry
    fun addExamResult(
        studentId: Long,
        subjectName: String,
        assessmentType: String = "FA1", // "FA1", "FA2", "FA3", "SA1", "SA2"
        slipTestMarks: Double = 0.0,
        notesMarks: Double = 0.0,
        projectMarks: Double = 0.0,
        responseMarks: Double = 0.0,
        saScore: Double = 0.0,
        term: String = "Term 1",
        teacherRemark: String = ""
    ) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val isFa = assessmentType.startsWith("FA")
            
            val totalScore = if (isFa) {
                slipTestMarks + notesMarks + projectMarks + responseMarks
            } else {
                saScore
            }
            
            val maxScore = if (isFa) 20.0 else 80.0
            val percentage = (totalScore / maxScore) * 100
            
            val gradeLetter = when {
                percentage >= 90 -> "A+"
                percentage >= 80 -> "A"
                percentage >= 70 -> "B+"
                percentage >= 60 -> "B"
                percentage >= 50 -> "C"
                else -> "D"
            }
            
            val examType = if (isFa) "Formative Assessment (FA)" else "Summative Assessment (SA)"

            val result = ExamResult(
                studentId = studentId,
                subjectName = subjectName,
                assessmentType = assessmentType,
                slipTestMarks = slipTestMarks,
                notesMarks = notesMarks,
                projectMarks = projectMarks,
                responseMarks = responseMarks,
                score = totalScore,
                maxScore = maxScore,
                gradeLetter = gradeLetter,
                term = term,
                examType = examType,
                dateRecorded = date,
                teacherRemark = teacherRemark
            )
            repository.addExamResult(result)
        }
    }

    // LIP Subject Competency Entry
    fun addOrUpdateLipRecord(
        studentId: Long,
        subject: String,
        competencyNumber: Int,
        competencyName: String,
        programType: String = "LIP Competency",
        currentLevel: String,
        targetLevel: String = "L3: Competent / Achieved",
        targetedSkill: String = "",
        interventionPlan: String = "",
        weeklyProgress: Int = 0,
        status: String = "Achieved",
        tutorNotes: String = ""
    ) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val record = LipRecord(
                studentId = studentId,
                subject = subject,
                competencyNumber = competencyNumber,
                competencyName = competencyName,
                programType = programType,
                currentLevel = currentLevel,
                targetLevel = targetLevel,
                targetedSkill = targetedSkill,
                interventionPlan = interventionPlan,
                weeklyProgress = weeklyProgress,
                status = status,
                tutorNotes = tutorNotes,
                lastUpdatedDate = date
            )
            repository.addLipRecord(record)
        }
    }

    fun toggleLipAchievement(studentId: Long, subject: String, isAchieved: Boolean) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val existing = uiState.value.lipRecords.find { it.studentId == studentId && (it.subject == subject || it.programType == subject) }
            val record = LipRecord(
                id = existing?.id ?: 0,
                studentId = studentId,
                subject = subject,
                programType = subject,
                currentLevel = if (isAchieved) "L3: Competent / Achieved" else "L1: Beginning",
                weeklyProgress = if (isAchieved) 100 else 0,
                status = if (isAchieved) "Achieved" else "Needs Practice",
                lastUpdatedDate = date
            )
            repository.addLipRecord(record)
        }
    }

    fun bulkMarkLipAchievement(studentIds: List<Long>, subject: String, isAchieved: Boolean) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            studentIds.forEach { studentId ->
                val existing = uiState.value.lipRecords.find { it.studentId == studentId && (it.subject == subject || it.programType == subject) }
                val record = LipRecord(
                    id = existing?.id ?: 0,
                    studentId = studentId,
                    subject = subject,
                    programType = subject,
                    currentLevel = if (isAchieved) "L3: Competent / Achieved" else "L1: Beginning",
                    weeklyProgress = if (isAchieved) 100 else 0,
                    status = if (isAchieved) "Achieved" else "Needs Practice",
                    lastUpdatedDate = date
                )
                repository.addLipRecord(record)
            }
        }
    }

    fun markAttendance(studentId: Long, dateString: String, status: String, schoolStage: String, reason: String = "") {
        viewModelScope.launch {
            val record = AttendanceRecord(
                studentId = studentId,
                dateString = dateString,
                status = status,
                reason = reason,
                schoolStage = schoolStage
            )
            repository.recordAttendance(record)
        }
    }

    fun markMonthlyAttendance(
        studentId: Long,
        monthName: String,
        academicYear: String = "2026-27",
        attendedDays: Int,
        totalWorkingDays: Int,
        schoolStage: String
    ) {
        viewModelScope.launch {
            val dateKey = "MONTH-$monthName-$academicYear"
            val record = AttendanceRecord(
                studentId = studentId,
                dateString = dateKey,
                status = "$attendedDays",
                reason = "$totalWorkingDays",
                schoolStage = schoolStage
            )
            repository.recordAttendance(record)
        }
    }

    fun bulkMarkMonthlyAttendance(
        records: List<Triple<Long, Int, Int>>, // studentId, attendedDays, totalWorkingDays
        monthName: String,
        academicYear: String = "2026-27",
        schoolStage: String
    ) {
        viewModelScope.launch {
            val dateKey = "MONTH-$monthName-$academicYear"
            val list = records.map { (studentId, attended, total) ->
                AttendanceRecord(
                    studentId = studentId,
                    dateString = dateKey,
                    status = "$attended",
                    reason = "$total",
                    schoolStage = schoolStage
                )
            }
            repository.saveAttendanceList(list)
        }
    }

    fun bulkMarkAttendance(students: List<Student>, dateString: String, status: String, schoolStage: String) {
        viewModelScope.launch {
            val list = students.map {
                AttendanceRecord(
                    studentId = it.id,
                    dateString = dateString,
                    status = status,
                    schoolStage = schoolStage
                )
            }
            repository.saveAttendanceList(list)
        }
    }
}
