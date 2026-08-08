package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.LipRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface LipRecordDao {
    @Query("SELECT * FROM lip_records ORDER BY id DESC")
    fun getAllLipRecords(): Flow<List<LipRecord>>

    @Query("SELECT * FROM lip_records WHERE studentId = :studentId")
    fun getLipRecordsByStudent(studentId: Long): Flow<List<LipRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLipRecord(record: LipRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLipRecords(records: List<LipRecord>)

    @Update
    suspend fun updateLipRecord(record: LipRecord)

    @Delete
    suspend fun deleteLipRecord(record: LipRecord)
}
