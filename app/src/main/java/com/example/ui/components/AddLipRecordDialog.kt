package com.example.ui.components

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Student

@Composable
fun AddLipRecordDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onConfirm: (
        studentId: Long,
        subject: String,
        competencyNumber: Int,
        competencyName: String,
        programType: String,
        currentLevel: String,
        targetLevel: String,
        targetedSkill: String,
        interventionPlan: String,
        weeklyProgress: Int,
        status: String,
        tutorNotes: String
    ) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var studentExpanded by remember { mutableStateOf(false) }

    var subject by remember { mutableStateOf("Telugu") }
    var subjectExpanded by remember { mutableStateOf(false) }

    val isClass6Or7 = selectedStudent?.gradeLevel?.startsWith("6th") == true || selectedStudent?.gradeLevel?.startsWith("7th") == true

    val subjects = if (isClass6Or7) {
        listOf("Telugu", "Hindi", "English", "Maths", "Science", "Social")
    } else {
        listOf("Telugu", "Hindi", "English", "Maths", "Physical Science", "Bio Science", "Social")
    }

    // Map competency options per subject according to prompt specification
    val competenciesMap = mapOf(
        "Telugu" to listOf("C1: Listening & Speaking (వినికిడి, మాట్లాడటం)", "C2: Reading & Comprehension (చదవడం, అవగాహన)", "C3: Expression & Writing (స్వీయ వ్యక్తపరచడం, రాయడం)"),
        "English" to listOf("C1: Listening & Reading Comprehension", "C2: Vocabulary & Grammar Usage", "C3: Creative Writing & Expression"),
        "Social" to listOf("C1: Conceptual Understanding", "C2: Reading the Text & Interpretation", "C3: Map Skills & Time Line Analysis"),
        "Science" to listOf("C1: Conceptual Understanding", "C2: Asking Questions & Hypothesis", "C3: Experiments & Field Observations"),
        "Physical Science" to listOf("C1: Conceptual Understanding & Physics Laws", "C2: Experiments & Apparatus Handling", "C3: Scientific Diagrams & Graph Analysis"),
        "Bio Science" to listOf("C1: Conceptual Understanding of Life Systems", "C2: Microscopic Observation & Experiments", "C3: Biological Diagrams & Bio-Ethics"),
        "Hindi" to listOf("C1: Listening & Responding (सुनना और प्रतिक्रिया)", "C2: Reading & Comprehension (पढ़ना और समझना)", "C3: Writing Skills (लिखना)", "C4: Vocabulary & Functional Grammar (शब्दावली और व्याकरण)"),
        "Maths" to listOf("C1: Problem Solving (సమస్య సాధన)", "C2: Reasoning & Proof (కారణాలు చెప్పడం, నిరూపణ)", "C3: Mathematical Communication (వ్యక్తీకరించడం)", "C4: Connection to Daily Life (అనుసంధానం)", "C5: Representation & Visualization (దృశ్యీకరణ)", "C6: Numerical Precision & Calculations")
    )

    val currentCompetencies = competenciesMap[subject] ?: listOf("C1: Basic Literacy", "C2: Advanced Literacy", "C3: Mastery")

    var selectedCompetencyIndex by remember { mutableStateOf(0) }
    var competencyExpanded by remember { mutableStateOf(false) }

    var currentLevel by remember { mutableStateOf("L1: Beginning / Needs Support") }
    var currentLevelExpanded by remember { mutableStateOf(false) }
    val levelOptions = listOf("L0: Not Evaluated", "L1: Beginning / Needs Support", "L2: Developing / Progressing", "L3: Competent / Achieved")

    var interventionPlan by remember { mutableStateOf("Daily 20-min remedial practice worksheets") }
    var tutorNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Update LIP Competency Tracker", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("ZPHS MAGANOOR LIP Program", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Student selector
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

                // Subject Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Subject *") },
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
                                text = {
                                    val count = competenciesMap[subj]?.size ?: 3
                                    Text("$subj ($count Competencies)")
                                },
                                onClick = {
                                    subject = subj
                                    selectedCompetencyIndex = 0
                                    subjectExpanded = false
                                }
                            )
                        }
                    }
                }

                // Competency Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentCompetencies.getOrElse(selectedCompetencyIndex) { "" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tested Competency (${currentCompetencies.size} Available) *") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { competencyExpanded = true }
                    )
                    DropdownMenu(
                        expanded = competencyExpanded,
                        onDismissRequest = { competencyExpanded = false }
                    ) {
                        currentCompetencies.forEachIndexed { idx, comp ->
                            DropdownMenuItem(
                                text = { Text(comp, fontSize = 12.sp) },
                                onClick = {
                                    selectedCompetencyIndex = idx
                                    competencyExpanded = false
                                }
                            )
                        }
                    }
                }

                // Level Achieved Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentLevel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Achieved Competency Level") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currentLevelExpanded = true }
                    )
                    DropdownMenu(
                        expanded = currentLevelExpanded,
                        onDismissRequest = { currentLevelExpanded = false }
                    ) {
                        levelOptions.forEach { lvl ->
                            DropdownMenuItem(
                                text = { Text(lvl) },
                                onClick = {
                                    currentLevel = lvl
                                    currentLevelExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = interventionPlan,
                    onValueChange = { interventionPlan = it },
                    label = { Text("Intervention / Remedial Plan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lip_skill_input")
                )

                OutlinedTextField(
                    value = tutorNotes,
                    onValueChange = { tutorNotes = it },
                    label = { Text("Teacher Remarks / Progress Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sId = selectedStudent?.id
                    if (sId != null) {
                        val compName = currentCompetencies.getOrElse(selectedCompetencyIndex) { "Competency ${selectedCompetencyIndex + 1}" }
                        val progress = when {
                            currentLevel.contains("Achieved") -> 100
                            currentLevel.contains("Developing") -> 65
                            currentLevel.contains("Beginning") -> 30
                            else -> 10
                        }
                        val status = if (progress >= 80) "Achieved" else "Needs Support"
                        onConfirm(
                            sId,
                            subject,
                            selectedCompetencyIndex + 1,
                            compName,
                            "LIP Competency Tracker",
                            currentLevel,
                            "L3: Competent / Achieved",
                            compName,
                            interventionPlan.trim(),
                            progress,
                            status,
                            tutorNotes.trim()
                        )
                        onDismiss()
                    }
                },
                enabled = selectedStudent != null,
                modifier = Modifier.testTag("save_lip_record_button")
            ) {
                Text("Record Competency")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

