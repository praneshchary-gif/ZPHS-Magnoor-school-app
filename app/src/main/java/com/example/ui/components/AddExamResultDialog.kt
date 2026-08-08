package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Student

@Composable
fun AddExamResultDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onConfirm: (
        studentId: Long,
        subjectName: String,
        assessmentType: String,
        slipTestMarks: Double,
        notesMarks: Double,
        projectMarks: Double,
        responseMarks: Double,
        saScore: Double,
        term: String,
        teacherRemark: String
    ) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var studentExpanded by remember { mutableStateOf(false) }

    var assessmentType by remember { mutableStateOf("FA1") } // "FA1", "FA2", "FA3", "SA1", "SA2"
    
    // FA Component Marks (Max 5 each = 20 Total)
    var slipTestText by remember { mutableStateOf("4.0") }
    var notesText by remember { mutableStateOf("4.5") }
    var projectText by remember { mutableStateOf("4.0") }
    var responseText by remember { mutableStateOf("4.5") }
    
    // SA Score (Max 80)
    var saScoreText by remember { mutableStateOf("68.0") }

    var subjectName by remember { mutableStateOf("Telugu") }
    var subjectExpanded by remember { mutableStateOf(false) }

    var teacherRemark by remember { mutableStateOf("") }

    val isClass6Or7 = selectedStudent?.gradeLevel?.startsWith("6th") == true || selectedStudent?.gradeLevel?.startsWith("7th") == true

    val subjects = if (isClass6Or7) {
        listOf("Telugu", "Hindi", "English", "Maths", "Science", "Social Studies")
    } else {
        listOf("Telugu", "Hindi", "English", "Maths", "Physical Science", "Bio Science", "Social Studies")
    }

    val isFa = assessmentType.startsWith("FA")

    val slipVal = slipTestText.toDoubleOrNull() ?: 0.0
    val notesVal = notesText.toDoubleOrNull() ?: 0.0
    val projVal = projectText.toDoubleOrNull() ?: 0.0
    val respVal = responseText.toDoubleOrNull() ?: 0.0
    val faTotal = slipVal + notesVal + projVal + respVal

    val saVal = saScoreText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Enter Assessment Marks (FA / SA)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("ZPHS MAGANOOR Academic Pattern", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Student selector dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.name} (${it.gradeLevel})" } ?: "Select Student",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Student *") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { studentExpanded = true }
                    )
                    DropdownMenu(
                        expanded = studentExpanded,
                        onDismissRequest = { studentExpanded = false }
                    ) {
                        students.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.name} • ${s.gradeLevel} (PEN: ${s.penNo})") },
                                onClick = {
                                    selectedStudent = s
                                    studentExpanded = false
                                }
                            )
                        }
                    }
                }

                // Assessment Type Selector
                Text("Assessment Type", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("FA1", "FA2", "FA3", "SA1", "SA2").forEach { type ->
                        val selected = assessmentType == type
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { assessmentType = type },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = type,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Subject dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Subject *") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { subjectExpanded = true }
                    )
                    DropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false }
                    ) {
                        subjects.forEach { subj ->
                            DropdownMenuItem(
                                text = { Text(subj) },
                                onClick = {
                                    subjectName = subj
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }

                if (isFa) {
                    // Formative Assessment 20-Marks Component Breakdown
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$assessmentType Breakdown (Max 20 Marks)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Total: $faTotal / 20.0",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = slipTestText,
                                    onValueChange = { slipTestText = it },
                                    label = { Text("Slip Test (5m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = notesText,
                                    onValueChange = { notesText = it },
                                    label = { Text("Notes (5m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = projectText,
                                    onValueChange = { projectText = it },
                                    label = { Text("Project (5m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = responseText,
                                    onValueChange = { responseText = it },
                                    label = { Text("Response (5m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    // Summative Assessment (80 Marks)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "$assessmentType Summative Assessment (Max 80 Marks)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = saScoreText,
                                onValueChange = { saScoreText = it },
                                label = { Text("Marks Obtained (out of 80)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("exam_score_input")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = teacherRemark,
                    onValueChange = { teacherRemark = it },
                    label = { Text("Teacher Remarks") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sId = selectedStudent?.id
                    if (sId != null && subjectName.isNotBlank()) {
                        val term = if (assessmentType == "FA1" || assessmentType == "FA2" || assessmentType == "SA1") "Term 1" else "Term 2"
                        onConfirm(
                            sId,
                            subjectName,
                            assessmentType,
                            slipVal,
                            notesVal,
                            projVal,
                            respVal,
                            saVal,
                            term,
                            teacherRemark.trim()
                        )
                        onDismiss()
                    }
                },
                enabled = selectedStudent != null && subjectName.isNotBlank(),
                modifier = Modifier.testTag("save_exam_result_button")
            ) {
                Text("Save Marks")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

