package com.example.data.db

import com.example.data.entity.AttendanceRecord
import com.example.data.entity.ExamResult
import com.example.data.entity.LipRecord
import com.example.data.entity.Student

object DatabaseSeeder {

    suspend fun seedDatabase(db: SchoolDatabase) {
        val studentDao = db.studentDao()
        val examDao = db.examResultDao()
        val lipDao = db.lipRecordDao()
        val attendanceDao = db.attendanceDao()

        // 1. ZPHS Maganoor Students across 6th-10th Classes
        val studentsList = listOf(
            // 6th & 7th Classes (Sections A and B)
            Student(
                id = 1,
                studentCode = "MAG-6A-01",
                name = "K. Ananya",
                penNo = "21360100101",
                fatherName = "K. Venkatayya",
                motherName = "K. Laxmi",
                dob = "2013-05-14",
                caste = "BC-B",
                aadharNo = "4589-1234-9876",
                schoolStage = "CLASSES 6-7",
                gradeLevel = "6th - A",
                gender = "Female",
                guardianName = "K. Venkatayya",
                guardianPhone = "+91 98480 12345",
                avatarColorHex = "#3F51B5"
            ),
            Student(
                id = 2,
                studentCode = "MAG-6A-02",
                name = "M. Rahul",
                penNo = "21360100102",
                fatherName = "M. Srinivasulu",
                motherName = "M. Anitha",
                dob = "2013-08-22",
                caste = "SC",
                aadharNo = "5678-2345-8765",
                schoolStage = "CLASSES 6-7",
                gradeLevel = "6th - A",
                gender = "Male",
                guardianName = "M. Srinivasulu",
                guardianPhone = "+91 99490 23456",
                avatarColorHex = "#009688"
            ),
            Student(
                id = 3,
                studentCode = "MAG-6B-01",
                name = "P. Divya",
                penNo = "21360100103",
                fatherName = "P. Narsimlu",
                motherName = "P. Radhika",
                dob = "2013-02-10",
                caste = "ST",
                aadharNo = "6789-3456-7654",
                schoolStage = "CLASSES 6-7",
                gradeLevel = "6th - B",
                gender = "Female",
                guardianName = "P. Narsimlu",
                guardianPhone = "+91 94400 34567",
                avatarColorHex = "#E91E63"
            ),
            Student(
                id = 4,
                studentCode = "MAG-7A-01",
                name = "B. Shiva Kumar",
                penNo = "21360100104",
                fatherName = "B. Ramulu",
                motherName = "B. Chennamma",
                dob = "2012-11-05",
                caste = "BC-A",
                aadharNo = "7890-4567-6543",
                schoolStage = "CLASSES 6-7",
                gradeLevel = "7th - A",
                gender = "Male",
                guardianName = "B. Ramulu",
                guardianPhone = "+91 98499 45678",
                avatarColorHex = "#FF9800"
            ),
            Student(
                id = 5,
                studentCode = "MAG-7B-01",
                name = "G. Manasa",
                penNo = "21360100105",
                fatherName = "G. Krishna",
                motherName = "G. Saraswathi",
                dob = "2012-07-18",
                caste = "BC-D",
                aadharNo = "8901-5678-5432",
                schoolStage = "CLASSES 6-7",
                gradeLevel = "7th - B",
                gender = "Female",
                guardianName = "G. Krishna",
                guardianPhone = "+91 97000 56789",
                avatarColorHex = "#9C27B0"
            ),

            // 8th, 9th, 10th Classes (Sections A, B, and C)
            Student(
                id = 6,
                studentCode = "MAG-8A-01",
                name = "V. Mahesh",
                penNo = "21360100106",
                fatherName = "V. Chandraiah",
                motherName = "V. Jamuna",
                dob = "2011-04-12",
                caste = "BC-B",
                aadharNo = "9012-6789-4321",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "8th - A",
                gender = "Male",
                guardianName = "V. Chandraiah",
                guardianPhone = "+91 98660 67890",
                avatarColorHex = "#1E88E5"
            ),
            Student(
                id = 7,
                studentCode = "MAG-8B-01",
                name = "K. Bhavani",
                penNo = "21360100107",
                fatherName = "K. Govindappa",
                motherName = "K. Sharada",
                dob = "2011-09-30",
                caste = "SC",
                aadharNo = "1234-7890-3210",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "8th - B",
                gender = "Female",
                guardianName = "K. Govindappa",
                guardianPhone = "+91 99890 78901",
                avatarColorHex = "#D81B60"
            ),
            Student(
                id = 8,
                studentCode = "MAG-8C-01",
                name = "D. Sai Kiran",
                penNo = "21360100108",
                fatherName = "D. Hanumanthu",
                motherName = "D. Kamalamma",
                dob = "2011-01-25",
                caste = "BC-A",
                aadharNo = "2345-8901-2109",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "8th - C",
                gender = "Male",
                guardianName = "D. Hanumanthu",
                guardianPhone = "+91 94900 89012",
                avatarColorHex = "#43A047"
            ),
            Student(
                id = 9,
                studentCode = "MAG-9A-01",
                name = "T. Sneha",
                penNo = "21360100109",
                fatherName = "T. Narasimharaju",
                motherName = "T. Padmavathi",
                dob = "2010-06-15",
                caste = "OC",
                aadharNo = "3456-9012-1098",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "9th - A",
                gender = "Female",
                guardianName = "T. Narasimharaju",
                guardianPhone = "+91 98481 90123",
                avatarColorHex = "#FB8C00"
            ),
            Student(
                id = 10,
                studentCode = "MAG-9B-01",
                name = "M. Ajay Kumar",
                penNo = "21360100110",
                fatherName = "M. Gopal",
                motherName = "M. Sridevi",
                dob = "2010-10-08",
                caste = "ST",
                aadharNo = "4567-0123-0987",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "9th - B",
                gender = "Male",
                guardianName = "M. Gopal",
                guardianPhone = "+91 97010 01234",
                avatarColorHex = "#8E24AA"
            ),
            Student(
                id = 11,
                studentCode = "MAG-9C-01",
                name = "R. Archana",
                penNo = "21360100111",
                fatherName = "R. Mallesh",
                motherName = "R. Sunitha",
                dob = "2010-03-03",
                caste = "BC-D",
                aadharNo = "5678-1234-9870",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "9th - C",
                gender = "Female",
                guardianName = "R. Mallesh",
                guardianPhone = "+91 98491 12345",
                avatarColorHex = "#00ACC1"
            ),
            Student(
                id = 12,
                studentCode = "MAG-10A-01",
                name = "S. Ganesh",
                penNo = "21360100112",
                fatherName = "S. Bheemraya",
                motherName = "S. Rukmini",
                dob = "2009-08-19",
                caste = "BC-B",
                aadharNo = "6789-2345-8760",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "10th - A",
                gender = "Male",
                guardianName = "S. Bheemraya",
                guardianPhone = "+91 99482 23456",
                avatarColorHex = "#5C6BC0"
            ),
            Student(
                id = 13,
                studentCode = "MAG-10B-01",
                name = "N. Priyanka",
                penNo = "21360100113",
                fatherName = "N. Sanjeeva",
                motherName = "N. Bhagya",
                dob = "2009-12-01",
                caste = "SC",
                aadharNo = "7890-3456-7650",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "10th - B",
                gender = "Female",
                guardianName = "N. Sanjeeva",
                guardianPhone = "+91 94411 34567",
                avatarColorHex = "#EC407A"
            ),
            Student(
                id = 14,
                studentCode = "MAG-10C-01",
                name = "A. Vikram",
                penNo = "21360100114",
                fatherName = "A. Anjaneyulu",
                motherName = "A. Kousalya",
                dob = "2009-04-28",
                caste = "BC-A",
                aadharNo = "8901-4567-6540",
                schoolStage = "CLASSES 8-10",
                gradeLevel = "10th - C",
                gender = "Male",
                guardianName = "A. Anjaneyulu",
                guardianPhone = "+91 98662 45678",
                avatarColorHex = "#26A69A"
            )
        )

        studentDao.insertStudents(studentsList)

        // 2. Formative & Summative Assessments (FA1, FA2, FA3, SA1, SA2)
        val examResults = mutableListOf<ExamResult>()

        // FA Pattern Helper
        fun createFaResult(
            studentId: Long,
            subject: String,
            assessment: String, // "FA1", "FA2", "FA3"
            slip: Double,
            notes: Double,
            project: Double,
            response: Double,
            date: String,
            remark: String
        ): ExamResult {
            val total = slip + notes + project + response
            val grade = when {
                total >= 18 -> "A+"
                total >= 15 -> "A"
                total >= 12 -> "B+"
                total >= 10 -> "B"
                total >= 8 -> "C"
                else -> "D"
            }
            return ExamResult(
                studentId = studentId,
                subjectName = subject,
                assessmentType = assessment,
                slipTestMarks = slip,
                notesMarks = notes,
                projectMarks = project,
                responseMarks = response,
                score = total,
                maxScore = 20.0,
                gradeLetter = grade,
                term = if (assessment == "FA1" || assessment == "FA2") "Term 1" else "Term 2",
                examType = "Formative Assessment (FA)",
                dateRecorded = date,
                teacherRemark = remark
            )
        }

        fun createSaResult(
            studentId: Long,
            subject: String,
            assessment: String, // "SA1", "SA2"
            score: Double,
            date: String,
            remark: String
        ): ExamResult {
            val percentage = (score / 80.0) * 100
            val grade = when {
                percentage >= 90 -> "A+"
                percentage >= 80 -> "A"
                percentage >= 70 -> "B+"
                percentage >= 60 -> "B"
                percentage >= 50 -> "C"
                else -> "D"
            }
            return ExamResult(
                studentId = studentId,
                subjectName = subject,
                assessmentType = assessment,
                score = score,
                maxScore = 80.0,
                gradeLetter = grade,
                term = if (assessment == "SA1") "Term 1" else "Term 2",
                examType = "Summative Assessment (SA)",
                dateRecorded = date,
                teacherRemark = remark
            )
        }

        // Add FA1, FA2, FA3, FA4, SA1, SA2 for Class 6th A (K. Ananya - Student ID 1)
        examResults.add(createFaResult(1, "Telugu", "FA1", 4.5, 5.0, 4.5, 4.0, "2026-07-10", "Fair notes signed & complete."))
        examResults.add(createFaResult(1, "Telugu", "FA2", 5.0, 5.0, 5.0, 4.5, "2026-08-12", "Excellent story writing project."))
        examResults.add(createFaResult(1, "Telugu", "FA3", 4.5, 5.0, 4.5, 5.0, "2026-11-15", "Active poem recitation."))
        examResults.add(createFaResult(1, "English", "FA1", 4.0, 4.5, 4.0, 4.5, "2026-07-12", "Good vocabulary skills."))
        examResults.add(createFaResult(1, "Maths", "FA1", 5.0, 4.0, 4.5, 4.0, "2026-07-14", "Strong problem solving."))
        examResults.add(createFaResult(1, "Maths", "FA2", 5.0, 5.0, 4.5, 5.0, "2026-08-16", "Geometry fair notes complete."))
        examResults.add(createFaResult(1, "Science", "FA1", 4.0, 4.5, 5.0, 4.5, "2026-07-15", "Very active in experiment activities."))
        examResults.add(createFaResult(1, "Social Studies", "FA1", 4.5, 4.0, 4.0, 4.5, "2026-07-16", "Good map pointing."))
        examResults.add(createSaResult(1, "Telugu", "SA1", 72.0, "2026-10-20", "Distinction performance."))
        examResults.add(createSaResult(1, "Maths", "SA1", 68.0, "2026-10-22", "Good accuracy in geometry."))

        // Add FA1, FA2 for M. Rahul (Student ID 2 - 6th A)
        examResults.add(createFaResult(2, "Telugu", "FA1", 2.5, 3.0, 3.5, 3.0, "2026-07-10", "Fair notes incomplete in Unit 2."))
        examResults.add(createFaResult(2, "Telugu", "FA2", 3.0, 3.5, 4.0, 3.5, "2026-08-12", "LIP reading practice in progress."))
        examResults.add(createSaResult(2, "Telugu", "SA1", 48.0, "2026-10-20", "Needs practice in reading comprehension."))

        // Add FA1, FA2 for Class 8th A (V. Mahesh - Student ID 6)
        examResults.add(createFaResult(6, "Telugu", "FA1", 4.0, 4.0, 4.5, 4.0, "2026-07-10", "Active participation."))
        examResults.add(createFaResult(6, "Hindi", "FA1", 3.5, 4.0, 4.0, 3.5, "2026-07-11", "Needs practice in grammar."))
        examResults.add(createFaResult(6, "English", "FA1", 4.5, 4.5, 4.0, 4.0, "2026-07-12", "Good reading comprehension."))
        examResults.add(createFaResult(6, "Maths", "FA1", 5.0, 5.0, 4.5, 5.0, "2026-07-14", "Class topper in mental math."))
        examResults.add(createFaResult(6, "Maths", "FA2", 5.0, 5.0, 5.0, 5.0, "2026-08-16", "Perfect 20/20 in FA2."))
        examResults.add(createFaResult(6, "Physical Science", "FA1", 4.5, 4.0, 4.5, 4.0, "2026-07-15", "Strong conceptual understanding."))
        examResults.add(createFaResult(6, "Bio Science", "FA1", 4.0, 4.5, 4.5, 4.5, "2026-07-15", "Excellent lab records."))
        examResults.add(createFaResult(6, "Social Studies", "FA1", 4.0, 4.0, 4.0, 4.0, "2026-07-16", "Good project presentation."))
        examResults.add(createSaResult(6, "Maths", "SA1", 76.0, "2026-10-22", "High score in SA1 Maths."))

        // Add FA1, FA2, FA3, SA1 for Class 10th A (S. Ganesh - Student ID 12)
        examResults.add(createFaResult(12, "Maths", "FA1", 5.0, 5.0, 5.0, 5.0, "2026-07-14", "10/10 GPA potential in Maths."))
        examResults.add(createFaResult(12, "Maths", "FA2", 5.0, 5.0, 5.0, 5.0, "2026-08-16", "Trigonometry fair notes signed."))
        examResults.add(createFaResult(12, "Physical Science", "FA1", 4.5, 5.0, 4.5, 5.0, "2026-07-15", "Outstanding physics numericals."))
        examResults.add(createFaResult(12, "Bio Science", "FA1", 5.0, 4.5, 5.0, 4.5, "2026-07-15", "Neat diagram drawing skills."))
        examResults.add(createSaResult(12, "Maths", "SA1", 78.0, "2026-10-22", "Top score in 10th class SA1."))

        examDao.insertExamResults(examResults)

        // 3. LIP Competency Records (Telangana LIP Program Guidelines)
        val lipRecords = listOf(
            // K. Ananya (Student 1 - 6th A)
            LipRecord(
                studentId = 1,
                subject = "Telugu",
                competencyNumber = 1,
                competencyName = "Competency 1: Listening & Speaking (వినడం - ఆలోచించి చెప్పడం)",
                programType = "LIP Competency",
                currentLevel = "L3: Competent / Achieved",
                status = "Achieved",
                targetedSkill = "Story telling & poem recitation",
                interventionPlan = "Daily library book reading practice",
                weeklyProgress = 90,
                tutorNotes = "Speaks with clear pronunciation and confidence.",
                lastUpdatedDate = "2026-08-01"
            ),
            LipRecord(
                studentId = 1,
                subject = "Maths",
                competencyNumber = 1,
                competencyName = "Competency 1: Problem Solving (సమస్య సాధన)",
                programType = "LIP Competency",
                currentLevel = "L3: Competent / Achieved",
                status = "Achieved",
                targetedSkill = "Fractions & Decimals word problems",
                interventionPlan = "Advanced workbook exercises",
                weeklyProgress = 95,
                tutorNotes = "Solves multi-step arithmetic problems easily.",
                lastUpdatedDate = "2026-08-02"
            ),

            // M. Rahul (Student 2 - 6th A) - Needs LIP Support
            LipRecord(
                studentId = 2,
                subject = "Telugu",
                competencyNumber = 2,
                competencyName = "Competency 2: Reading & Understanding (చదవటం - అవగాహన)",
                programType = "LIP Competency",
                currentLevel = "L1: Beginning",
                status = "Needs Practice",
                targetedSkill = "Compound letters (వత్తులు - గుణింతాలు)",
                interventionPlan = "15-min daily Flashcard drills + Peer learning with Ananya",
                weeklyProgress = 45,
                tutorNotes = "Improving letter recognition. Requires guided reading.",
                lastUpdatedDate = "2026-08-03"
            ),
            LipRecord(
                studentId = 2,
                subject = "Maths",
                competencyNumber = 6,
                competencyName = "Competency 6: Basic Operations & Mental Math",
                programType = "LIP Competency",
                currentLevel = "L2: Developing",
                status = "Developing",
                targetedSkill = "2-digit multiplication & division",
                interventionPlan = "Aacus / Grid method practice sheets",
                weeklyProgress = 60,
                tutorNotes = "Grasps addition and subtraction well. Working on tables 6 to 9.",
                lastUpdatedDate = "2026-08-04"
            ),

            // V. Mahesh (Student 6 - 8th A)
            LipRecord(
                studentId = 6,
                subject = "Physical Science",
                competencyNumber = 2,
                competencyName = "Competency 2: Asking Questions & Hypothesis / Experiments",
                programType = "LIP Competency",
                currentLevel = "L3: Competent / Achieved",
                status = "Achieved",
                targetedSkill = "Force & Pressure experiment setup",
                interventionPlan = "Science Fair project lead",
                weeklyProgress = 92,
                tutorNotes = "Asks logical scientific questions during lab sessions.",
                lastUpdatedDate = "2026-08-05"
            ),
            LipRecord(
                studentId = 6,
                subject = "Hindi",
                competencyNumber = 4,
                competencyName = "Competency 4: Language Skills (भाषा की बात / व्याकरण)",
                programType = "LIP Competency",
                currentLevel = "L2: Developing",
                status = "Developing",
                targetedSkill = "Hindi Grammar - Kark (कारक) & Ling (लिंग)",
                interventionPlan = "Grammar worksheet practice twice a week",
                weeklyProgress = 70,
                tutorNotes = "Gaining accuracy in sentence framing.",
                lastUpdatedDate = "2026-08-05"
            ),

            // S. Ganesh (Student 12 - 10th A)
            LipRecord(
                studentId = 12,
                subject = "Bio Science",
                competencyNumber = 3,
                competencyName = "Competency 3: Diagrams & Daily Life Application",
                programType = "LIP Competency",
                currentLevel = "L3: Competent / Achieved",
                status = "Achieved",
                targetedSkill = "Human Heart & Internal Plant Structure diagrams",
                interventionPlan = "Board exam preparation charts",
                weeklyProgress = 98,
                tutorNotes = "Labeling and drawing precision is excellent.",
                lastUpdatedDate = "2026-08-06"
            )
        )
        lipDao.insertLipRecords(lipRecords)

        // 4. Attendance Records for ZPHS Maganoor
        val attendanceList = mutableListOf<AttendanceRecord>()
        val dates = listOf("2026-08-04", "2026-08-05", "2026-08-06")

        for (student in studentsList) {
            for (date in dates) {
                val status = when {
                    student.id == 2L && date == "2026-08-06" -> "Absent"
                    student.id == 3L && date == "2026-08-05" -> "Late"
                    student.id == 7L && date == "2026-08-04" -> "Absent"
                    else -> "Present"
                }
                val reason = if (status == "Absent") "Fever / Leave Note" else if (status == "Late") "Bus delay (15 min)" else ""
                attendanceList.add(
                    AttendanceRecord(
                        studentId = student.id,
                        dateString = date,
                        status = status,
                        reason = reason,
                        schoolStage = student.schoolStage
                    )
                )
            }
        }
        attendanceDao.insertOrUpdateAttendance(attendanceList)
    }
}

