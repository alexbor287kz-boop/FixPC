package com.example.fixpc.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosisSessionDao {

    @Query("SELECT * FROM diagnosis_sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<DiagnosisSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: DiagnosisSessionEntity)

    @Query("DELETE FROM diagnosis_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM diagnosis_sessions")
    suspend fun deleteAllSessions()
}
