package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.ExamResult
import com.example.data.entity.LipRecord
import com.example.data.entity.Student
import com.example.ui.components.ClassTeacherHeaderCard
import com.example.ui.viewmodel.SchoolUiState

@Composable
fun OverviewScreen(
    state: SchoolUiState,
    onSelectClass: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenAddStudent: () -> Unit,
    onOpenUdiseImport: () -> Unit,
    onOpenAddExam: () -> Unit,
    onOpenAddLip: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectStudentReport: (Student) -> Unit,
    onNotifyParent: (Student, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val stageStudents = if (state.selectedStage == "ALL") {
        state.students
    } else {
        state.students.filter { it.schoolStage == state.selectedStage }
    }
    val classes = listOf("All Classes") + stageStudents.map { it.gradeLevel }.distinct().sorted()

    val filteredStudents = stageStudents.filter { student ->
        val matchesClass = state.selectedClass == "All Classes" || student.gradeLevel == state.selectedClass
        val matchesQuery = state.searchQuery.isBlank() ||
                student.name.contains(state.searchQuery, ignoreCase = true) ||
                student.penNo.contains(state.searchQuery, ignoreCase = true) ||
                student.studentCode.contains(state.searchQuery, ignoreCase = true) ||
                student.gradeLevel.contains(state.searchQuery, ignoreCase = true)
        matchesClass && matchesQuery
    }

    val totalStudents = stageStudents.size
    val activeLipCount = state.lipRecords.count { record ->
        val student = state.students.find { it.id == record.studentId }
        (state.selectedStage == "ALL" || student?.schoolStage == state.selectedStage) && record.status != "Graduated"
    }

    val stageExamResults = state.examResults.filter { result ->
        val student = state.students.find { it.id == result.studentId }
        state.selectedStage == "ALL" || student?.schoolStage == state.selectedStage
    }

    val avgExamScore = if (stageExamResults.isNotEmpty()) {
        stageExamResults.map { (it.score / it.maxScore) * 100 }.average()
    } else 0.0

    val passRate = if (stageExamResults.isNotEmpty()) {
        (stageExamResults.count { (it.score / it.maxScore) >= 0.50 }.toDouble() / stageExamResults.size) * 100
    } else 100.0

    val todayAttendance = state.attendanceRecords.filter { record ->
        record.dateString == state.selectedDate && (state.selectedStage == "ALL" || record.schoolStage == state.selectedStage)
    }
    val todayPresentCount = todayAttendance.count { it.status == "Present" || it.status == "Late" }
    val attendanceRate = if (stageStudents.isNotEmpty()) {
        if (todayAttendance.isNotEmpty()) (todayPresentCount.toDouble() / stageStudents.size) * 100 else 96.0
    } else 100.0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. KPI Stats Summary Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ZPHS Maganoor • ${if (state.selectedStage == "ALL") "All Classes" else state.selectedStage} Overview",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Total Enrolled",
                        value = "$totalStudents",
                        subtitle = "UDISE+ Students",
                        icon = Icons.Default.Grade,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Avg Exam Score",
                        value = "${String.format("%.1f", avgExamScore)}%",
                        subtitle = "Pass Rate: ${passRate.toInt()}%",
                        icon = Icons.Default.TrendingUp,
                        accentColor = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "LIP Progress",
                        value = "$activeLipCount",
                        subtitle = "Competencies Tracked",
                        icon = Icons.Default.AutoAwesome,
                        accentColor = Color(0xFFE65100),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectTab(4) }
                    )
                    KpiStatCard(
                        title = "Today's Attendance",
                        value = "${attendanceRate.toInt()}%",
                        subtitle = if (todayAttendance.isEmpty()) "Register Pending" else "$todayPresentCount / $totalStudents Present",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = Color(0xFF00838F),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectTab(1) }
                    )
                }
            }
        }

        // 2. Quick Action Toolbar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Quick Management Actions",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Button(
                                onClick = onOpenUdiseImport,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier.testTag("udise_import_quick_btn")
                            ) {
                                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Import", modifier = Modifier.padding(end = 4.dp))
                                Text("UDISE+ Excel Insert")
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenAddStudent,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("add_student_quick_btn")
                            ) {
                                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add", modifier = Modifier.padding(end = 4.dp))
                                Text("Add Student")
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenAddExam,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.testTag("add_exam_quick_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Assignment, contentDescription = "Exam", modifier = Modifier.padding(end = 4.dp))
                                Text("FA/SA Marks")
                            }
                        }
                        item {
                            Button(
                                onClick = onOpenAddLip,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                modifier = Modifier.testTag("add_lip_quick_btn")
                            ) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "LIP", modifier = Modifier.padding(end = 4.dp))
                                Text("LIP Competency")
                            }
                        }
                    }
                }
            }
        }

        // 3. Class Filter & Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                    placeholder = { Text("Search student name, ID, or class...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_search_bar")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(classes) { className ->
                        FilterChip(
                            selected = state.selectedClass == className,
                            onClick = { onSelectClass(className) },
                            label = { Text(className) }
                        )
                    }
                }

                if (state.selectedClass != "All Classes") {
                    ClassTeacherHeaderCard(gradeLevel = state.selectedClass)
                }
            }
        }

        // 4. Student Roster Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Student Directory (${filteredStudents.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap student for report card",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 5. Student Roster Items
        if (filteredStudents.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No students found matching filters.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onOpenAddStudent) {
                            Text("Enroll First Student")
                        }
                    }
                }
            }
        } else {
            items(filteredStudents, key = { it.id }) { student ->
                val studentExams = state.examResults.filter { it.studentId == student.id }
                val studentLip = state.lipRecords.firstOrNull { it.studentId == student.id && it.status != "Graduated" }
                val studentAvg = if (studentExams.isNotEmpty()) studentExams.map { (it.score / it.maxScore) * 100 }.average() else null

                StudentCardItem(
                    student = student,
                    avgScore = studentAvg,
                    lipRecord = studentLip,
                    onCardClick = { onSelectStudentReport(student) },
                    onNotifyParentClick = {
                        onNotifyParent(student, "Dear ${student.guardianName}, this is EduTracker notice regarding ${student.name} (${student.gradeLevel}). Please check recent progress/attendance updates.")
                    }
                )
            }
        }
    }
}

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f))
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.height(18.dp).width(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun StudentCardItem(
    student: Student,
    avgScore: Double?,
    lipRecord: LipRecord?,
    onCardClick: () -> Unit,
    onNotifyParentClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Student Avatar Badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(android.graphics.Color.parseColor(student.avatarColorHex)))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = student.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            // Student Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = student.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = student.gradeLevel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ID: ${student.studentCode} • Guardian: ${student.guardianName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (avgScore != null) {
                        Text(
                            text = "Exam Avg: ${String.format("%.1f", avgScore)}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (avgScore >= 60) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }

                    if (lipRecord != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LIP ${lipRecord.programType}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            // Quick Notify Parent Action
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onNotifyParentClick() }
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Notify Parent",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.height(20.dp).width(20.dp)
                )
            }
        }
    }
}
