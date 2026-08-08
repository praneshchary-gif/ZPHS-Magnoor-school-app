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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.RemoveDone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LipRecord
import com.example.data.entity.Student
import com.example.ui.components.ClassTeacherHeaderCard
import com.example.ui.viewmodel.SchoolUiState

@Composable
fun LipProgramScreen(
    state: SchoolUiState,
    onClassSelected: (String) -> Unit = {},
    onToggleLipAchievement: (studentId: Long, subject: String, isAchieved: Boolean) -> Unit = { _, _, _ -> },
    onBulkMarkLipAchievement: (studentIds: List<Long>, subject: String, isAchieved: Boolean) -> Unit = { _, _, _ -> },
    onOpenAddLip: () -> Unit = {},
    onGraduateStudent: (LipRecord) -> Unit = {},
    onSelectStudentReport: (Student) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stageStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
    val classes = listOf("All Classes") + stageStudents.map { it.gradeLevel }.distinct().sorted()

    val filteredStudents = stageStudents.filter { student ->
        state.selectedClass == "All Classes" || student.gradeLevel == state.selectedClass
    }

    val lipSubjects = listOf("Literacy (Reading & Writing)", "Numeracy (Maths)", "Telugu", "English", "Hindi", "Science", "Social Studies")
    var selectedSubject by remember { mutableStateOf("Literacy (Reading & Writing)") }

    // Map studentId -> isAchieved
    val studentAchievedMap = filteredStudents.associate { student ->
        val record = state.lipRecords.find {
            it.studentId == student.id && (it.subject == selectedSubject || it.programType == selectedSubject)
        }
        val isAchieved = record?.status == "Achieved" || record?.currentLevel?.contains("Achieved") == true || record?.weeklyProgress == 100
        student.id to isAchieved
    }

    val achievedCount = studentAchievedMap.values.count { it }
    val totalStudentsCount = filteredStudents.size
    val achievementPercentage = if (totalStudentsCount > 0) (achievedCount.toFloat() / totalStudentsCount) * 100f else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header & Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIP Achievement Checklist",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tick box to mark whether student achieved LIP competency or not",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onOpenAddLip,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.testTag("add_lip_record_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Candidate", modifier = Modifier.padding(end = 4.dp))
                        Text("Add Candidate")
                    }
                }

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

                // LIP Subject / Competency Selector
                Text("Select LIP Target / Subject", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(lipSubjects) { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject) }
                        )
                    }
                }
            }
        }

        // 2. Summary & Bulk Action Card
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
                                text = "LIP Achievement Progress",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Target: $selectedSubject",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Bulk Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val allIds = filteredStudents.map { it.id }
                                    onBulkMarkLipAchievement(allIds, selectedSubject, true)
                                },
                                modifier = Modifier.testTag("tick_all_lip_btn")
                            ) {
                                Icon(Icons.Default.DoneAll, contentDescription = "Tick All", modifier = Modifier.height(14.dp), tint = Color(0xFF2E7D32))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Tick All", fontSize = 11.sp, color = Color(0xFF2E7D32))
                            }

                            OutlinedButton(
                                onClick = {
                                    val allIds = filteredStudents.map { it.id }
                                    onBulkMarkLipAchievement(allIds, selectedSubject, false)
                                },
                                modifier = Modifier.testTag("untick_all_lip_btn")
                            ) {
                                Icon(Icons.Default.RemoveDone, contentDescription = "Clear All", modifier = Modifier.height(14.dp), tint = Color(0xFFC62828))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Untick All", fontSize = 11.sp, color = Color(0xFFC62828))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { achievementPercentage / 100f },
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
                        LipMetricBadge("Achieved (Ticked)", achievedCount, Color(0xFF2E7D32))
                        LipMetricBadge("Needs Practice", totalStudentsCount - achievedCount, Color(0xFFE65100))
                        LipMetricBadge("Total Students", totalStudentsCount, MaterialTheme.colorScheme.primary)
                        LipMetricBadge("Pass Rate", "${achievementPercentage.toInt()}%", Color(0xFF0061A4))
                    }
                }
            }
        }

        // 3. Checklist Section Header
        item {
            Text(
                text = "Student LIP Checklist (${filteredStudents.size} Students)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 4. Student Checklist Items (Tick Mark Boxes)
        items(filteredStudents, key = { it.id }) { student ->
            val isChecked = studentAchievedMap[student.id] ?: false

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isChecked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onToggleLipAchievement(student.id, selectedSubject, !isChecked)
                    }
                    .testTag("student_lip_row_${student.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left Column: Student Details
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Status Indicator Icon Circle
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.Check else Icons.Default.AutoAwesome,
                                contentDescription = "Status",
                                tint = if (isChecked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.height(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Class: ${student.gradeLevel} • PEN: ${student.penNo.ifBlank { student.studentCode }}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isChecked) "Status: ACHIEVED ✓" else "Status: Needs Intervention / Practice",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isChecked) Color(0xFF2E7D32) else Color(0xFFE65100)
                            )
                        }
                    }

                    // Right Column: Tick Box (Checkbox) for Achieved / Not Achieved
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isChecked) "Achieved" else "Pending",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) Color(0xFF2E7D32) else Color.Gray
                        )

                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                onToggleLipAchievement(student.id, selectedSubject, checked)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF2E7D32),
                                uncheckedColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("lip_checkbox_${student.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LipMetricBadge(label: String, count: Any, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
