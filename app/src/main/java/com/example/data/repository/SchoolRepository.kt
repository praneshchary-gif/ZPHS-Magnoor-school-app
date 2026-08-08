package com.example.data.repository

import com.example.data.dao.AttendanceDao
import com.example.data.dao.ExamResultDao
import com.example.data.dao.LipRecordDao
import com.example.data.dao.StudentDao
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.ExamResult
import com.example.data.entity.LipRecord
import com.example.data.entity.Student
import kotlinx.coroutines.flow.Flow

class SchoolRepository(
    private val studentDao: StudentDao,
    private val examResultDao: ExamResultDao,
    private val lipRecordDao: LipRecordDao,
    private val attendanceDao: AttendanceDao
) {
    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val allExamResults: Flow<List<ExamResult>> = examResultDao.getAllExamResults()
    val allLipRecords: Flow<List<LipRecord>> = lipRecordDao.getAllLipRecords()
    val allAttendanceRecords: Flow<List<AttendanceRecord>> = attendanceDao.getAllAttendance()

    fun getStudentsByStage(stage: String): Flow<List<Student>> = studentDao.getStudentsByStage(stage)

    suspend fun addStudent(student: Student): Long = studentDao.insertStudent(student)
    suspend fun updateStudent(student: Student) = studentDao.updateStudent(student)
    suspend fun deleteStudent(student: Student) = studentDao.deleteStudent(student)

    suspend fun addExamResult(result: ExamResult): Long = examResultDao.insertExamResult(result)
    suspend fun updateExamResult(result: ExamResult) = examResultDao.updateExamResult(result)
    suspend fun deleteExamResult(result: ExamResult) = examResultDao.deleteExamResult(result)

    suspend fun addLipRecord(record: LipRecord): Long = lipRecordDao.insertLipRecord(record)
    suspend fun updateLipRecord(record: LipRecord) = lipRecordDao.updateLipRecord(record)
    suspend fun deleteLipRecord(record: LipRecord) = lipRecordDao.deleteLipRecord(record)

    suspend fun recordAttendance(record: AttendanceRecord): Long = attendanceDao.insertAttendance(record)
    suspend fun saveAttendanceList(records: List<AttendanceRecord>) = attendanceDao.insertOrUpdateAttendance(records)
}
