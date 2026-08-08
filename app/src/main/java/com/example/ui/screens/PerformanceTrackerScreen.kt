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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.utils.StudentPerformanceAnalyzer

@Composable
fun PerformanceTrackerScreen(
    state: SchoolUiState,
    onClassSelected: (String) -> Unit,
    onSelectStudentReport: (Student) -> Unit,
    modifier: Modifier = Modifier
) {
    val stageStudents = if (state.selectedStage == "ALL") state.students else state.students.filter { it.schoolStage == state.selectedStage }
    val classes = listOf("All Classes") + stageStudents.map { it.gradeLevel }.distinct().sorted()

    val filteredStudents = stageStudents.filter { student ->
        state.selectedClass == "All Classes" || student.gradeLevel == state.selectedClass
    }

    // Subject averages computation
    val subjects = listOf("Mathematics", "Science", "English", "Telugu", "Hindi", "Social Studies")
    val subjectAverages = subjects.map { subject ->
        val results = state.examResults.filter { res ->
            val s = state.students.find { it.id == res.studentId }
            (state.selectedStage == "ALL" || s?.schoolStage == state.selectedStage) &&
                    res.subjectName.contains(subject, ignoreCase = true)
        }
        val avg = if (results.isNotEmpty()) results.map { (it.score / it.maxScore) * 100 }.average() else 75.0
        subject to avg
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Screen Title & Class Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Students' Overall Performance & Work Analysis",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Class Teacher Banner
                if (state.selectedClass != "All Classes") {
                    ClassTeacherHeaderCard(gradeLevel = state.selectedClass)
                }

                Text("Filter Class", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

        // 2. Subject Mastery Analytics Visual Bar Chart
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Analytics, contentDescription = "Analytics", tint = MaterialTheme.colorScheme.primary)
                            Text("Subject Mastery Overview", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("${state.selectedStage} School", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    subjectAverages.forEach { (subject, avg) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(subject, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("${avg.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (avg >= 75) Color(0xFF2E7D32) else Color(0xFFE65100))
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { (avg / 100).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (avg >= 80) Color(0xFF2E7D32) else if (avg >= 65) Color(0xFF00838F) else Color(0xFFE65100),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Student Academic Growth & Behavior Profiles Header
        item {
            Text(
                text = "Student Detailed Work & Performance Analysis (${filteredStudents.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 4. Student Profiles with 2-3 Line Performance & Improvement Analysis
        items(filteredStudents, key = { it.id }) { student ->
            val studentResults = state.examResults.filter { it.studentId == student.id }
            val analysis = StudentPerformanceAnalyzer.analyzeStudent(student, studentResults, state.lipRecords)

            val statusTier = when {
                analysis.overallScorePercentage >= 80 -> "Top Distinction" to Color(0xFF2E7D32)
                analysis.overallScorePercentage >= 65 -> "Proficient" to Color(0xFF00838F)
                else -> "Needs Support" to Color(0xFFC62828)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectStudentReport(student) }
                    .testTag("performance_card_${student.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(student.avatarColorHex)))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = student.name.take(1),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Column {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${student.gradeLevel} • Guardian: ${student.guardianName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusTier.second.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = statusTier.first,
                                color = statusTier.second,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress & Work Done metrics row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricBox(label = "Overall Score", value = "${analysis.overallScorePercentage.toInt()}%", highlight = true)
                        MetricBox(label = "Fair Notes", value = "${analysis.workDone.fairNotesCompletionPercent}%", highlight = false)
                        MetricBox(label = "Project Work", value = analysis.workDone.projectWorkGrade.take(8), highlight = false)
                        MetricBox(label = "Slip Tests", value = "${String.format("%.1f", analysis.workDone.avgSlipTestScore)}/5", highlight = false)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2 to 3 Line Performance & Improvement Analysis Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF8E1))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = "Analysis",
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.height(14.dp)
                                )
                                Text(
                                    text = "2-3 Line Performance & Improvement Analysis:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "1. ${analysis.analysisLine1}",
                                fontSize = 11.sp,
                                color = Color(0xFF37474F)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "2. ${analysis.analysisLine2}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "3. ${analysis.analysisLine3}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1B5E20)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(label: String, value: String, highlight: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

