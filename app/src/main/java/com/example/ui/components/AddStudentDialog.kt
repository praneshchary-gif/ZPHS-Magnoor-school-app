package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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

@Composable
fun AddStudentDialog(
    initialStage: String,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        penNo: String,
        fatherName: String,
        motherName: String,
        dob: String,
        caste: String,
        aadharNo: String,
        studentCode: String,
        stage: String,
        gradeLevel: String,
        gender: String,
        guardianName: String,
        guardianPhone: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var penNo by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2012-05-15") }
    var caste by remember { mutableStateOf("BC-B") }
    var aadharNo by remember { mutableStateOf("") }
    var studentCode by remember { mutableStateOf("") }
    
    val classOptions = listOf(
        "6th - A", "6th - B",
        "7th - A", "7th - B",
        "8th - A", "8th - B", "8th - C",
        "9th - A", "9th - B", "9th - C",
        "10th - A", "10th - B", "10th - C"
    )
    
    var gradeLevel by remember { mutableStateOf("6th - A") }
    var classExpanded by remember { mutableStateOf(false) }
    
    var stage by remember {
        mutableStateOf(if (gradeLevel.startsWith("6th") || gradeLevel.startsWith("7th")) "CLASSES 6-7" else "CLASSES 8-10")
    }
    
    var gender by remember { mutableStateOf("Female") }
    var guardianPhone by remember { mutableStateOf("") }

    val casteOptions = listOf("BC-A", "BC-B", "BC-C", "BC-D", "BC-E", "SC", "ST", "OC")
    var casteExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Student (UDISE+ Format)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_name_input")
                )

                OutlinedTextField(
                    value = penNo,
                    onValueChange = { penNo = it },
                    label = { Text("UDISE+ PEN No (Permanent Ed Number)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("student_pen_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text("Father Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = motherName,
                        onValueChange = { motherName = it },
                        label = { Text("Mother Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Class & Section Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = gradeLevel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Class & Section (ZPHS Maganoor)") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { classExpanded = true }
                    )
                    DropdownMenu(
                        expanded = classExpanded,
                        onDismissRequest = { classExpanded = false }
                    ) {
                        classOptions.forEach { cls ->
                            DropdownMenuItem(
                                text = { Text(cls) },
                                onClick = {
                                    gradeLevel = cls
                                    stage = if (cls.startsWith("6th") || cls.startsWith("7th")) "CLASSES 6-7" else "CLASSES 8-10"
                                    classExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("Date of Birth (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    // Caste Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = caste,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Caste / Category") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Select") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { casteExpanded = true }
                        )
                        DropdownMenu(
                            expanded = casteExpanded,
                            onDismissRequest = { casteExpanded = false }
                        ) {
                            casteOptions.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = {
                                        caste = c
                                        casteExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = aadharNo,
                    onValueChange = { aadharNo = it },
                    label = { Text("Aadhaar Number (12 Digits)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = gender == "Female", onClick = { gender = "Female" })
                        Text("Female", fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = gender == "Male", onClick = { gender = "Male" })
                        Text("Male", fontSize = 13.sp)
                    }
                }

                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("Mobile / Guardian Contact Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name.trim(),
                            penNo.trim(),
                            fatherName.trim(),
                            motherName.trim(),
                            dob.trim(),
                            caste,
                            aadharNo.trim(),
                            studentCode.trim(),
                            stage,
                            gradeLevel.trim(),
                            gender,
                            fatherName.trim(),
                            guardianPhone.trim()
                        )
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_student_button")
            ) {
                Text("Add Student")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

