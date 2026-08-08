package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entity.Student
import com.example.ui.components.AddExamResultDialog
import com.example.ui.components.AddLipRecordDialog
import com.example.ui.components.AddStudentDialog
import com.example.ui.components.ParentNotificationModal
import com.example.ui.components.SchoolBottomNavigation
import com.example.ui.components.SchoolTopBar
import com.example.ui.components.StudentReportCardDialog
import com.example.ui.components.UdiseImportModal
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ExamResultsScreen
import com.example.ui.screens.LipProgramScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PerformanceTrackerScreen
import com.example.ui.theme.EduTrackerTheme
import com.example.ui.viewmodel.SchoolViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduTrackerTheme {
                EduTrackerApp()
            }
        }
    }
}

@Composable
fun EduTrackerApp(viewModel: SchoolViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showUdiseImportModal by remember { mutableStateOf(false) }
    var showAddExamDialog by remember { mutableStateOf(false) }
    var showAddLipDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SchoolTopBar(
                selectedStage = state.selectedStage,
                onStageSelected = { viewModel.setSchoolStage(it) }
            )
        },
        bottomBar = {
            SchoolBottomNavigation(
                activeTab = state.activeTab,
                onTabSelected = { viewModel.setActiveTab(it) }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = state.activeTab, label = "TabCrossfade") { tab ->
                when (tab) {
                    0 -> OverviewScreen(
                        state = state,
                        onSelectClass = { viewModel.setSelectedClass(it) },
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onOpenAddStudent = { showAddStudentDialog = true },
                        onOpenUdiseImport = { showUdiseImportModal = true },
                        onOpenAddExam = { showAddExamDialog = true },
                        onOpenAddLip = { showAddLipDialog = true },
                        onSelectTab = { viewModel.setActiveTab(it) },
                        onSelectStudentReport = { viewModel.setSelectedStudentForReport(it) },
                        onNotifyParent = { student, msg -> viewModel.openParentNotification(student, msg) }
                    )
                    1 -> AttendanceScreen(
                        state = state,
                        onDateSelected = { viewModel.setSelectedDate(it) },
                        onClassSelected = { viewModel.setSelectedClass(it) },
                        onMarkAttendance = { studentId, date, status, stage ->
                            viewModel.markAttendance(studentId, date, status, stage)
                        },
                        onBulkMarkPresent = { students, date ->
                            viewModel.bulkMarkAttendance(students, date, "Present", state.selectedStage)
                        },
                        onMarkMonthlyAttendance = { studentId, month, attended, total, stage ->
                            viewModel.markMonthlyAttendance(studentId, month, "2026-27", attended, total, stage)
                        },
                        onBulkMarkMonthlyAttendance = { records, month, stage ->
                            viewModel.bulkMarkMonthlyAttendance(records, month, "2026-27", stage)
                        },
                        onNotifyParent = { student, msg -> viewModel.openParentNotification(student, msg) }
                    )
                    2 -> ExamResultsScreen(
                        state = state,
                        onTermSelected = { viewModel.setSelectedTerm(it) },
                        onClassSelected = { viewModel.setSelectedClass(it) },
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onOpenAddExam = { showAddExamDialog = true },
                        onSelectStudentReport = { viewModel.setSelectedStudentForReport(it) }
                    )
                    3 -> PerformanceTrackerScreen(
                        state = state,
                        onClassSelected = { viewModel.setSelectedClass(it) },
                        onSelectStudentReport = { viewModel.setSelectedStudentForReport(it) }
                    )
                    4 -> LipProgramScreen(
                        state = state,
                        onClassSelected = { viewModel.setSelectedClass(it) },
                        onToggleLipAchievement = { studentId, subject, isAchieved ->
                            viewModel.toggleLipAchievement(studentId, subject, isAchieved)
                        },
                        onBulkMarkLipAchievement = { studentIds, subject, isAchieved ->
                            viewModel.bulkMarkLipAchievement(studentIds, subject, isAchieved)
                        },
                        onOpenAddLip = { showAddLipDialog = true },
                        onGraduateStudent = { record ->
                            viewModel.addOrUpdateLipRecord(
                                studentId = record.studentId,
                                subject = record.subject,
                                competencyNumber = record.competencyNumber,
                                competencyName = record.competencyName,
                                programType = record.programType,
                                currentLevel = "L3: Competent / Achieved",
                                targetLevel = record.targetLevel,
                                targetedSkill = record.targetedSkill,
                                interventionPlan = record.interventionPlan,
                                weeklyProgress = 100,
                                status = "Achieved",
                                tutorNotes = "Target competency achieved! Successfully completed LIP assessment."
                            )
                        },
                        onSelectStudentReport = { viewModel.setSelectedStudentForReport(it) }
                    )
                }
            }
        }

        // Dialogs
        if (showAddStudentDialog) {
            AddStudentDialog(
                initialStage = state.selectedStage,
                onDismiss = { showAddStudentDialog = false },
                onConfirm = { name, penNo, father, mother, dob, caste, aadhar, code, stage, grade, gender, guardian, phone ->
                    viewModel.addStudent(
                        name = name,
                        penNo = penNo,
                        fatherName = father,
                        motherName = mother,
                        dob = dob,
                        caste = caste,
                        aadharNo = aadhar,
                        studentCode = code,
                        stage = stage,
                        gradeLevel = grade,
                        gender = gender,
                        guardianName = guardian,
                        guardianPhone = phone
                    )
                }
            )
        }

        if (showUdiseImportModal) {
            UdiseImportModal(
                onDismiss = { showUdiseImportModal = false },
                onImportStudents = { importedList ->
                    viewModel.importUdiseStudents(importedList)
                }
            )
        }

        if (showAddExamDialog) {
            val availableStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
            AddExamResultDialog(
                students = availableStudents,
                onDismiss = { showAddExamDialog = false },
                onConfirm = { studentId, subject, assessmentType, slipTest, notes, project, response, saScore, term, remark ->
                    viewModel.addExamResult(
                        studentId = studentId,
                        subjectName = subject,
                        assessmentType = assessmentType,
                        slipTestMarks = slipTest,
                        notesMarks = notes,
                        projectMarks = project,
                        responseMarks = response,
                        saScore = saScore,
                        term = term,
                        teacherRemark = remark
                    )
                }
            )
        }

        if (showAddLipDialog) {
            val availableStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
            AddLipRecordDialog(
                students = availableStudents,
                onDismiss = { showAddLipDialog = false },
                onConfirm = { studentId, subject, compNum, compName, pType, cLevel, tLevel, tSkill, plan, progress, status, notes ->
                    viewModel.addOrUpdateLipRecord(
                        studentId = studentId,
                        subject = subject,
                        competencyNumber = compNum,
                        competencyName = compName,
                        programType = pType,
                        currentLevel = cLevel,
                        targetLevel = tLevel,
                        targetedSkill = tSkill,
                        interventionPlan = plan,
                        weeklyProgress = progress,
                        status = status,
                        tutorNotes = notes
                    )
                }
            )
        }

        state.selectedStudentForReport?.let { student ->
            StudentReportCardDialog(
                student = student,
                results = state.examResults,
                onDismiss = { viewModel.setSelectedStudentForReport(null) }
            )
        }

        state.notificationStudent?.let { student ->
            ParentNotificationModal(
                student = student,
                defaultMessage = state.notificationMessage ?: "ZPHS Maganoor notice regarding ${student.name}.",
                onDismiss = { viewModel.dismissParentNotification() }
            )
        }
    }
}

