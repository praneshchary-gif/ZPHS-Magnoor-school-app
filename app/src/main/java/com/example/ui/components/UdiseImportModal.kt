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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import com.example.data.entity.Student

@Composable
fun UdiseImportModal(
    onDismiss: () -> Unit,
    onImportStudents: (List<Student>) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: CSV/Text Paste, 1: UDISE Presets
    var rawCsvText by remember { mutableStateOf("") }
    var parsedStudents by remember { mutableStateOf<List<Student>>(emptyList()) }
    var parseError by remember { mutableStateOf<String?>(null) }
    var selectedPresetClass by remember { mutableStateOf("6th - A") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.UploadFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column {
                    Text(
                        text = "UDISE+ Excel Student Import",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ZPHS MAGANOOR NARAYANPET DIST",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Paste UDISE+ CSV / Excel", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("ZPHS Maganoor Presets", fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == 0) {
                    // CSV Paste Tab
                    Text(
                        text = "Paste text copied from UDISE+ Excel (Columns: PEN, Name, Father, Mother, DOB, Caste, Aadhar, Gender, Class, Mobile)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = rawCsvText,
                        onValueChange = {
                            rawCsvText = it
                            val parsed = parseUdiseCsv(it)
                            parsedStudents = parsed.first
                            parseError = parsed.second
                        },
                        placeholder = {
                            Text(
                                "21360100120, K. Ramesh, K. Venkat, K. Anitha, 2012-04-10, BC-B, 458912349876, Male, 6th - A, 9848012345\n" +
                                "21360100121, M. Kavitha, M. Gopal, M. Sunitha, 2012-09-18, SC, 567823458765, Female, 6th - A, 9949023456",
                                fontSize = 10.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("udise_csv_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (parseError != null) {
                        Text(
                            text = parseError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }

                    if (parsedStudents.isNotEmpty()) {
                        Text(
                            text = "Preview (${parsedStudents.size} Students Found):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(6.dp)
                        ) {
                            items(parsedStudents) { s ->
                                UdisePreviewRow(student = s)
                            }
                        }
                    }
                } else {
                    // Presets Tab
                    Text(
                        text = "Select class to load UDISE+ batch format for ZPHS Maganoor:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val presetClasses = listOf(
                        "6th - A", "6th - B",
                        "7th - A", "7th - B",
                        "8th - A", "8th - B", "8th - C",
                        "9th - A", "9th - B", "9th - C",
                        "10th - A", "10th - B", "10th - C"
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(presetClasses) { cls ->
                            val isSelected = selectedPresetClass == cls
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        selectedPresetClass = cls
                                        parsedStudents = generateMaganoorPresetBatch(cls)
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "ZPHS Maganoor Class $cls Batch",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "UDISE+ Student Details (PEN, Aadhaar, Caste, DOB, Parents)",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (parsedStudents.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ready to insert ${parsedStudents.size} students for Class $selectedPresetClass",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedStudents.isNotEmpty()) {
                        onImportStudents(parsedStudents)
                        onDismiss()
                    }
                },
                enabled = parsedStudents.isNotEmpty(),
                modifier = Modifier.testTag("confirm_udise_import")
            ) {
                Icon(
                    Icons.Default.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text("Insert ${parsedStudents.size} Students")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun UdisePreviewRow(student: Student) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${student.name} (${student.gender})",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = student.gradeLevel,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "PEN: ${student.penNo} | Father: ${student.fatherName} | Caste: ${student.caste}",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "DOB: ${student.dob} | Aadhaar: ${student.aadharNo}",
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.outline
        )
        Divider(modifier = Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

// Parse UDISE+ CSV text
private fun parseUdiseCsv(csvText: String): Pair<List<Student>, String?> {
    if (csvText.isBlank()) return Pair(emptyList(), null)

    val lines = csvText.trim().split("\n")
    val students = mutableListOf<Student>()

    val colors = listOf("#3F51B5", "#E91E63", "#009688", "#FF9800", "#9C27B0", "#673AB7", "#1E88E5", "#43A047")

    for ((index, line) in lines.withIndex()) {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith("PEN") || trimmed.startsWith("Name")) continue

        // Split by comma or tab
        val parts = if (trimmed.contains("\t")) trimmed.split("\t") else trimmed.split(",")
        if (parts.size >= 2) {
            val penNo = parts.getOrNull(0)?.trim() ?: ""
            val name = parts.getOrNull(1)?.trim() ?: "Student ${index + 1}"
            val father = parts.getOrNull(2)?.trim() ?: ""
            val mother = parts.getOrNull(3)?.trim() ?: ""
            val dob = parts.getOrNull(4)?.trim() ?: "2013-06-01"
            val caste = parts.getOrNull(5)?.trim() ?: "BC"
            val aadhar = parts.getOrNull(6)?.trim() ?: ""
            val gender = parts.getOrNull(7)?.trim() ?: "Male"
            val gradeLevel = parts.getOrNull(8)?.trim() ?: "6th - A"
            val mobile = parts.getOrNull(9)?.trim() ?: "+91 98480 00000"

            val stage = if (gradeLevel.startsWith("6th") || gradeLevel.startsWith("7th")) "CLASSES 6-7" else "CLASSES 8-10"

            students.add(
                Student(
                    name = name,
                    penNo = penNo,
                    fatherName = father,
                    motherName = mother,
                    dob = dob,
                    caste = caste,
                    aadharNo = aadhar,
                    studentCode = if (penNo.isNotEmpty()) "PEN-$penNo" else "MAG-${System.currentTimeMillis() % 10000}",
                    schoolStage = stage,
                    gradeLevel = gradeLevel,
                    gender = if (gender.lowercase().startsWith("f")) "Female" else "Male",
                    guardianName = father,
                    guardianPhone = mobile,
                    avatarColorHex = colors[index % colors.size]
                )
            )
        }
    }

    return if (students.isEmpty()) {
        Pair(emptyList(), "Could not parse student records. Format: PEN, Name, Father, Mother, DOB, Caste, Aadhar, Gender, Class, Mobile")
    } else {
        Pair(students, null)
    }
}

// Generate sample UDISE batch for ZPHS Maganoor
private fun generateMaganoorPresetBatch(cls: String): List<Student> {
    val stage = if (cls.startsWith("6th") || cls.startsWith("7th")) "CLASSES 6-7" else "CLASSES 8-10"
    val classClean = cls.replace(" ", "")

    return listOf(
        Student(
            studentCode = "MAG-$classClean-01",
            name = "K. Venkatesh",
            penNo = "2136010${classClean.take(2)}101",
            fatherName = "K. Narsimlu",
            motherName = "K. Laxmi",
            dob = "2013-04-12",
            caste = "BC-B",
            aadharNo = "4589-1000-9876",
            schoolStage = stage,
            gradeLevel = cls,
            gender = "Male",
            guardianName = "K. Narsimlu",
            guardianPhone = "+91 98480 11223",
            avatarColorHex = "#3F51B5"
        ),
        Student(
            studentCode = "MAG-$classClean-02",
            name = "M. Sravanthi",
            penNo = "2136010${classClean.take(2)}102",
            fatherName = "M. Srinivas",
            motherName = "M. Anitha",
            dob = "2013-08-25",
            caste = "SC",
            aadharNo = "5678-2000-8765",
            schoolStage = stage,
            gradeLevel = cls,
            gender = "Female",
            guardianName = "M. Srinivas",
            guardianPhone = "+91 99490 22334",
            avatarColorHex = "#E91E63"
        ),
        Student(
            studentCode = "MAG-$classClean-03",
            name = "B. Tharun",
            penNo = "2136010${classClean.take(2)}103",
            fatherName = "B. Ramappa",
            motherName = "B. Radhika",
            dob = "2013-01-15",
            caste = "ST",
            aadharNo = "6789-3000-7654",
            schoolStage = stage,
            gradeLevel = cls,
            gender = "Male",
            guardianName = "B. Ramappa",
            guardianPhone = "+91 94400 33445",
            avatarColorHex = "#009688"
        ),
        Student(
            studentCode = "MAG-$classClean-04",
            name = "P. Archana",
            penNo = "2136010${classClean.take(2)}104",
            fatherName = "P. Gopal",
            motherName = "P. Sunitha",
            dob = "2013-11-02",
            caste = "BC-A",
            aadharNo = "7890-4000-6543",
            schoolStage = stage,
            gradeLevel = cls,
            gender = "Female",
            guardianName = "P. Gopal",
            guardianPhone = "+91 98499 44556",
            avatarColorHex = "#FF9800"
        ),
        Student(
            studentCode = "MAG-$classClean-05",
            name = "D. Shiva",
            penNo = "2136010${classClean.take(2)}105",
            fatherName = "D. Chandraiah",
            motherName = "D. Jamuna",
            dob = "2013-06-18",
            caste = "BC-D",
            aadharNo = "8901-5000-5432",
            schoolStage = stage,
            gradeLevel = cls,
            gender = "Male",
            guardianName = "D. Chandraiah",
            guardianPhone = "+91 97000 55667",
            avatarColorHex = "#9C27B0"
        )
    )
}
