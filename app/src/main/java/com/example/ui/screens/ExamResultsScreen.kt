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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Student
import com.example.ui.components.ClassTeacherHeaderCard
import com.example.ui.viewmodel.SchoolUiState

@Composable
fun ExamResultsScreen(
    state: SchoolUiState,
    onTermSelected: (String) -> Unit,
    onClassSelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenAddExam: () -> Unit,
    onSelectStudentReport: (Student) -> Unit,
    modifier: Modifier = Modifier
) {
    val stageStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
    val classes = listOf("All Classes") + stageStudents.map { it.gradeLevel }.distinct().sorted()
    val assessments = listOf("All Assessments", "FA1", "FA2", "FA3", "FA4", "SA1", "SA2")

    val stageResults = state.examResults.filter { result ->
        val student = state.students.find { it.id == result.studentId }
        val matchesStage = state.selectedStage == "ALL" || student?.schoolStage == state.selectedStage
        val matchesClass = state.selectedClass == "All Classes" || student?.gradeLevel == state.selectedClass
        val matchesAssessment = state.selectedTerm == "All Assessments" || state.selectedTerm == "All Terms" ||
                result.assessmentType == state.selectedTerm || result.term == state.selectedTerm
        val matchesSearch = state.searchQuery.isBlank() ||
                result.subjectName.contains(state.searchQuery, ignoreCase = true) ||
                (student?.name?.contains(state.searchQuery, ignoreCase = true) == true)
        matchesStage && matchesClass && matchesAssessment && matchesSearch
    }

    val distinctionCount = stageResults.count { it.gradeLetter == "A+" || it.gradeLetter == "A" }
    val creditCount = stageResults.count { it.gradeLetter == "B+" || it.gradeLetter == "B" || it.gradeLetter == "C" }
    val supportCount = stageResults.count { it.gradeLetter == "D" || it.gradeLetter == "E" || it.gradeLetter == "F" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header & Class Teacher Banner
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Examination Results (FA & SA Marks)",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onOpenAddExam,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("add_exam_mark_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.padding(end = 4.dp))
                        Text("Record Score")
                    }
                }

                // Class Teacher Banner
                if (state.selectedClass != "All Classes") {
                    ClassTeacherHeaderCard(gradeLevel = state.selectedClass)
                }

                // Filter Rows
                Text("Select Assessment (FA1-FA4 / SA1-SA2)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(assessments) { asm ->
                        FilterChip(
                            selected = state.selectedTerm == asm,
                            onClick = { onTermSelected(asm) },
                            label = { Text(asm) }
                        )
                    }
                }

                Text("Class Grade", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(classes) { className ->
                        FilterChip(
                            selected = state.selectedClass == className,
                            onClick = { onClassSelected(className) },
                            label = { Text(className) }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                    placeholder = { Text("Search subject or student name...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Grade Distribution Summary Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "FA & SA Grade Breakdown Summary",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GradeDistributionBadge(label = "Distinctions (A/A+)", count = distinctionCount, color = Color(0xFF2E7D32))
                        GradeDistributionBadge(label = "Credits (B/C)", count = creditCount, color = Color(0xFF00838F))
                        GradeDistributionBadge(label = "Needs Support (D-F)", count = supportCount, color = Color(0xFFC62828))
                    }
                }
            }
        }

        // 3. Results List
        item {
            Text(
                text = "Recorded Assessment Scores (${stageResults.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (stageResults.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No exam scores found for selected assessment/class.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onOpenAddExam) {
                            Text("Record Score Now")
                        }
                    }
                }
            }
        } else {
            items(stageResults, key = { it.id }) { result ->
                val student = state.students.find { it.id == result.studentId }
                if (student != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = student.gradeLevel,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "Subject: ${result.subjectName} • ${result.assessmentType} (${result.examType})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (result.teacherRemark.isNotBlank()) {
                                        Text(
                                            text = "Remark: ${result.teacherRemark}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${result.score.toInt()} / ${result.maxScore.toInt()}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (result.gradeLetter) {
                                                    "A+", "A" -> Color(0xFFE8F5E9)
                                                    "B+", "B" -> Color(0xFFE0F7FA)
                                                    else -> Color(0xFFFFEBEE)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Grade ${result.gradeLetter}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (result.gradeLetter) {
                                                "A+", "A" -> Color(0xFF2E7D32)
                                                "B+", "B" -> Color(0xFF00838F)
                                                else -> Color(0xFFC62828)
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Report Card >",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable { onSelectStudentReport(student) }
                                            .testTag("open_report_card_${student.id}")
                                    )
                                }
                            }

                            // Work Done Sub-bar if FA
                            if (result.assessmentType.startsWith("FA")) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Notes: ${result.notesMarks.toInt()}/5", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Project: ${result.projectMarks.toInt()}/5", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Slip Test: ${result.slipTestMarks.toInt()}/5", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    Text(text = "Response: ${result.responseMarks.toInt()}/5", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GradeDistributionBadge(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
