package com.example.data

data class ClassTeacher(
    val gradeLevel: String,
    val teacherName: String,
    val designation: String,
    val handlingSubject: String,
    val contactPhone: String
)

object ClassTeacherData {
    val classTeachers = mapOf(
        "6th - A" to ClassTeacher("6th - A", "Sri M. Narasimlu", "School Assistant (Languages)", "Telugu", "+91 98480 11223"),
        "6th - B" to ClassTeacher("6th - B", "Smt. P. Laxmi", "School Assistant (English)", "English", "+91 99490 22334"),
        "7th - A" to ClassTeacher("7th - A", "Sri B. Srinivas", "School Assistant (Mathematics)", "Mathematics", "+91 94400 33445"),
        "7th - B" to ClassTeacher("7th - B", "Smt. G. Saritha", "School Assistant (BS)", "General Science", "+91 98499 44556"),
        "8th - A" to ClassTeacher("8th - A", "Smt. K. Ratnamala", "School Assistant (Mathematics)", "Mathematics", "+91 97000 55667"),
        "8th - B" to ClassTeacher("8th - B", "Sri T. Ramchander", "School Assistant (PS)", "Physical Science", "+91 98660 66778"),
        "8th - C" to ClassTeacher("8th - C", "Sri D. Vijay Kumar", "School Assistant (Social)", "Social Studies", "+91 99890 77889"),
        "9th - A" to ClassTeacher("9th - A", "Smt. R. Anusuya", "School Assistant (English)", "English", "+91 94900 88990"),
        "9th - B" to ClassTeacher("9th - B", "Sri M. Lingaiah", "School Assistant (BS)", "Biological Science", "+91 98481 99001"),
        "9th - C" to ClassTeacher("9th - C", "Smt. S. Kavitha", "School Assistant (Hindi)", "Hindi", "+91 97010 00112"),
        "10th - A" to ClassTeacher("10th - A", "Sri V. Ramana", "School Assistant (PS)", "Physical Science", "+91 98491 11223"),
        "10th - B" to ClassTeacher("10th - B", "Smt. E. Sujatha", "School Assistant (Mathematics)", "Mathematics", "+91 99482 22334"),
        "10th - C" to ClassTeacher("10th - C", "Sri A. Venkatesham", "School Assistant (Telugu)", "Telugu", "+91 94411 33445")
    )

    fun getTeacherForGrade(gradeLevel: String): ClassTeacher {
        return classTeachers[gradeLevel] ?: ClassTeacher(
            gradeLevel = gradeLevel,
            teacherName = "Sri K. Venkataramana",
            designation = "Senior School Assistant",
            handlingSubject = "Mathematics & Science",
            contactPhone = "+91 98480 00000"
        )
    }
}
