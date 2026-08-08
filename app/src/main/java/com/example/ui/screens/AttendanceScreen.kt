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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Student
import com.example.ui.components.ClassTeacherHeaderCard
import com.example.ui.viewmodel.SchoolUiState

@Composable
fun AttendanceScreen(
    state: SchoolUiState,
    onDateSelected: (String) -> Unit,
    onClassSelected: (String) -> Unit,
    onMarkAttendance: (studentId: Long, dateString: String, status: String, schoolStage: String) -> Unit,
    onBulkMarkPresent: (students: List<Student>, dateString: String) -> Unit,
    onMarkMonthlyAttendance: (studentId: Long, monthName: String, attendedDays: Int, totalWorkingDays: Int, schoolStage: String) -> Unit = { _, _, _, _, _ -> },
    onBulkMarkMonthlyAttendance: (records: List<Triple<Long, Int, Int>>, monthName: String, schoolStage: String) -> Unit = { _, _, _ -> },
    onNotifyParent: (Student, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var registerTypeIndex by remember { mutableIntStateOf(0) } // 0: Daily Register, 1: Monthly Entry Form (June - April)

    val stageStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
    val classes = listOf("All Classes") + stageStudents.map { it.gradeLevel }.distinct().sorted()

    val filteredStudents = stageStudents.filter { student ->
        state.selectedClass == "All Classes" || student.gradeLevel == state.selectedClass
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Mode Selector Tab Row
        TabRow(
            selectedTabIndex = registerTypeIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = registerTypeIndex == 0,
                onClick = { registerTypeIndex = 0 },
                text = { Text("Daily Register", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.Schedule, contentDescription = "Daily") }
            )
            Tab(
                selected = registerTypeIndex == 1,
                onClick = { registerTypeIndex = 1 },
                text = { Text("Monthly Register (June - April)", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Monthly") }
            )
        }

        if (registerTypeIndex == 0) {
            DailyAttendanceView(
                state = state,
                classes = classes,
                filteredStudents = filteredStudents,
                onDateSelected = onDateSelected,
                onClassSelected = onClassSelected,
                onMarkAttendance = onMarkAttendance,
                onBulkMarkPresent = onBulkMarkPresent,
                onNotifyParent = onNotifyParent
            )
        } else {
            MonthlyAttendanceView(
                state = state,
                classes = classes,
                filteredStudents = filteredStudents,
                onClassSelected = onClassSelected,
                onMarkMonthlyAttendance = onMarkMonthlyAttendance,
                onBulkMarkMonthlyAttendance = onBulkMarkMonthlyAttendance,
                onNotifyParent = onNotifyParent
            )
        }
    }
}

@Composable
fun DailyAttendanceView(
    state: SchoolUiState,
    classes: List<String>,
    filteredStudents: List<Student>,
    onDateSelected: (String) -> Unit,
    onClassSelected: (String) -> Unit,
    onMarkAttendance: (studentId: Long, dateString: String, status: String, schoolStage: String) -> Unit,
    onBulkMarkPresent: (students: List<Student>, dateString: String) -> Unit,
    onNotifyParent: (Student, String) -> Unit
) {
    val dateOptions = listOf("2026-08-06", "2026-08-05", "2026-08-04")

    val attendanceForDate = state.attendanceRecords.filter {
        it.dateString == state.selectedDate && (state.selectedStage == "ALL" || it.schoolStage == state.selectedStage)
    }

    val presentCount = attendanceForDate.count { it.status == "Present" }
    val lateCount = attendanceForDate.count { it.status == "Late" }
    val absentCount = attendanceForDate.count { it.status == "Absent" }
    val totalCount = filteredStudents.size
    val presentRatio = if (totalCount > 0) (presentCount + lateCount).toFloat() / totalCount else 1.0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Daily Student Roll Call Register",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (state.selectedClass != "All Classes") {
                    ClassTeacherHeaderCard(gradeLevel = state.selectedClass)
                }

                // Date Filter Chips
                Text("Select Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateOptions) { date ->
                        val isSelected = state.selectedDate == date
                        FilterChip(
                            selected = isSelected,
                            onClick = { onDateSelected(date) },
                            label = { Text(if (date == "2026-08-06") "Today ($date)" else date) }
                        )
                    }
                }

                // Class Filter Chips
                Text("Select Class", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(classes) { className ->
                        FilterChip(
                            selected = state.selectedClass == className,
                            onClick = { onClassSelected(className) },
                            label = { Text(className) }
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Attendance Summary",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Date: ${state.selectedDate} • Stage: ${state.selectedStage}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { onBulkMarkPresent(filteredStudents, state.selectedDate) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.testTag("bulk_mark_present_btn")
                        ) {
                            Icon(imageVector = Icons.Default.DoneAll, contentDescription = "Bulk Mark", modifier = Modifier.padding(end = 4.dp))
                            Text("Mark All Present")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { presentRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Color(0xFF2E7D32),
                        trackColor = Color(0xFFFFEBEE)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        AttendanceStatBadge(label = "Present", count = presentCount, color = Color(0xFF2E7D32))
                        AttendanceStatBadge(label = "Late", count = lateCount, color = Color(0xFFE65100))
                        AttendanceStatBadge(label = "Absent", count = absentCount, color = Color(0xFFC62828))
                        AttendanceStatBadge(label = "Total", count = totalCount, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Text(
                text = "Student Roll Call (${filteredStudents.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(filteredStudents, key = { it.id }) { student ->
            val record = attendanceForDate.firstOrNull { it.studentId == student.id }
            val currentStatus = record?.status ?: "Present"

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when (currentStatus) {
                        "Absent" -> Color(0xFFFFEBEE)
                        "Late" -> Color(0xFFFFF3E0)
                        else -> MaterialTheme.colorScheme.surface
                    }
                ),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Class: ${student.gradeLevel} • ID: ${student.studentCode}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (currentStatus == "Absent" || currentStatus == "Late") {
                            OutlinedButton(
                                onClick = {
                                    onNotifyParent(
                                        student,
                                        "ATTENDANCE NOTICE: Dear ${student.guardianName}, your child ${student.name} (${student.gradeLevel}) is marked $currentStatus on ${state.selectedDate}. Please contact school office if expected."
                                    )
                                },
                                modifier = Modifier.testTag("notify_absent_parent_${student.id}")
                            ) {
                                Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = "Notify", modifier = Modifier.padding(end = 4.dp), tint = Color(0xFFC62828))
                                Text("Notify Parent", fontSize = 11.sp, color = Color(0xFFC62828))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Present", "Late", "Absent", "Excused").forEach { statusOption ->
                            val isSelected = currentStatus == statusOption
                            val chipBg = when {
                                isSelected && statusOption == "Present" -> Color(0xFF2E7D32)
                                isSelected && statusOption == "Late" -> Color(0xFFE65100)
                                isSelected && statusOption == "Absent" -> Color(0xFFC62828)
                                isSelected && statusOption == "Excused" -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                            val chipTextColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipBg)
                                    .clickable {
                                        onMarkAttendance(student.id, state.selectedDate, statusOption, state.selectedStage)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = statusOption,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = chipTextColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyAttendanceView(
    state: SchoolUiState,
    classes: List<String>,
    filteredStudents: List<Student>,
    onClassSelected: (String) -> Unit,
    onMarkMonthlyAttendance: (studentId: Long, monthName: String, attendedDays: Int, totalWorkingDays: Int, schoolStage: String) -> Unit,
    onBulkMarkMonthlyAttendance: (records: List<Triple<Long, Int, Int>>, monthName: String, schoolStage: String) -> Unit,
    onNotifyParent: (Student, String) -> Unit
) {
    // June to April Academic Months with Standard Defaults
    val academicMonths = listOf(
        "June" to 22,
        "July" to 25,
        "August" to 23,
        "September" to 22,
        "October" to 18,
        "November" to 24,
        "December" to 24,
        "January" to 20,
        "February" to 23,
        "March" to 24,
        "April" to 15
    )

    var selectedMonth by remember { mutableStateOf("June") }
    val defaultWorkingDays = academicMonths.find { it.first == selectedMonth }?.second ?: 22
    var totalWorkingDays by remember(selectedMonth) { mutableIntStateOf(defaultWorkingDays) }

    // Map studentId -> attendedDays for user adjustments
    val attendedDaysMap = remember { mutableStateMapOf<Long, Int>() }

    // Populate initial state from stored records
    val dateKey = "MONTH-$selectedMonth-2026-27"
    filteredStudents.forEach { student ->
        if (!attendedDaysMap.containsKey(student.id)) {
            val record = state.attendanceRecords.find { it.studentId == student.id && it.dateString == dateKey }
            val savedAttended = record?.status?.toIntOrNull() ?: totalWorkingDays
            attendedDaysMap[student.id] = savedAttended.coerceIn(0, totalWorkingDays)
        }
    }

    // Save notification banner state
    var saveStatusMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header & Class Teacher Info
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Monthly Attendance Entry Form (June - April)",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (state.selectedClass != "All Classes") {
                    ClassTeacherHeaderCard(gradeLevel = state.selectedClass)
                }

                // Class Filter Chips
                Text("Select Class", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(classes) { className ->
                        FilterChip(
                            selected = state.selectedClass == className,
                            onClick = { onClassSelected(className) },
                            label = { Text(className) }
                        )
                    }
                }

                // Month Selector (June to April)
                Text("Select Month (Academic Calendar)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(academicMonths) { (month, stdDays) ->
                        val isSelected = selectedMonth == month
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedMonth = month
                                totalWorkingDays = stdDays
                                saveStatusMessage = null
                            },
                            label = { Text("$month ($stdDays days)") }
                        )
                    }
                }
            }
        }

        // 2. Total Working Days Control Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$selectedMonth Month Working Days",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Adjust total working days for $selectedMonth for the whole class",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Stepper for Total Working Days
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { if (totalWorkingDays > 1) totalWorkingDays-- },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }

                            Text(
                                text = "$totalWorkingDays Days",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            IconButton(
                                onClick = { if (totalWorkingDays < 31) totalWorkingDays++ },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bulk Save All Monthly Attendance Button
                    Button(
                        onClick = {
                            val records = filteredStudents.map { student ->
                                val attended = attendedDaysMap[student.id] ?: totalWorkingDays
                                Triple(student.id, attended, totalWorkingDays)
                            }
                            onBulkMarkMonthlyAttendance(records, selectedMonth, state.selectedStage)
                            saveStatusMessage = "Successfully saved $selectedMonth attendance for ${filteredStudents.size} students!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_all_monthly_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save All", modifier = Modifier.padding(end = 6.dp))
                        Text("Save All Monthly Attendance for $selectedMonth ($totalWorkingDays Days)", fontWeight = FontWeight.Bold)
                    }

                    saveStatusMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF2E7D32), modifier = Modifier.height(16.dp))
                            Text(text = msg, fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 3. Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Student Monthly Attendance Register (${filteredStudents.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 4. Student Monthly Attendance Input Cards
        items(filteredStudents, key = { it.id }) { student ->
            val currentAttended = attendedDaysMap[student.id] ?: totalWorkingDays
            val percentage = if (totalWorkingDays > 0) (currentAttended.toDouble() / totalWorkingDays) * 100 else 100.0

            val statusColor = when {
                percentage >= 75.0 -> Color(0xFF2E7D32)
                percentage >= 60.0 -> Color(0xFFE65100)
                else -> Color(0xFFC62828)
            }

            val statusLabel = when {
                percentage >= 75.0 -> "Satisfactory (≥75%)"
                percentage >= 60.0 -> "Shortage Alert (<75%)"
                else -> "Critical Shortage (<60%)"
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Class: ${student.gradeLevel} • PEN/ID: ${student.studentCode}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Percentage Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${String.format("%.1f", percentage)}%",
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Attended Days Stepper + Input Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Days Attended", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Out of $totalWorkingDays Days", fontSize = 10.sp, color = Color.Gray)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val newVal = (currentAttended - 1).coerceAtLeast(0)
                                    attendedDaysMap[student.id] = newVal
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus Day", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$currentAttended",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            IconButton(
                                onClick = {
                                    val newVal = (currentAttended + 1).coerceAtMost(totalWorkingDays)
                                    attendedDaysMap[student.id] = newVal
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Day", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Preset Chips (100%, 90%, 80%, 75%, 50%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(100, 90, 80, 75, 50).forEach { pct ->
                            val daysForPct = ((totalWorkingDays * pct) / 100.0).toInt().coerceIn(0, totalWorkingDays)
                            val isSelected = currentAttended == daysForPct
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        attendedDaysMap[student.id] = daysForPct
                                    }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$pct%",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status and Individual Save / Notify Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (percentage < 75.0) {
                                OutlinedButton(
                                    onClick = {
                                        onNotifyParent(
                                            student,
                                            "ATTENDANCE NOTICE: Dear ${student.guardianName}, ${student.name}'s attendance for $selectedMonth is ${String.format("%.1f", percentage)}% ($currentAttended/$totalWorkingDays days). Minimum 75% is required."
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = "Notify", modifier = Modifier.height(14.dp), tint = Color(0xFFC62828))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Notify", fontSize = 11.sp, color = Color(0xFFC62828))
                                }
                            }

                            Button(
                                onClick = {
                                    onMarkMonthlyAttendance(
                                        student.id,
                                        selectedMonth,
                                        currentAttended,
                                        totalWorkingDays,
                                        state.selectedStage
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.height(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceStatBadge(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(color)
                .height(10.dp)
                .width(10.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "$label: $count", fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

