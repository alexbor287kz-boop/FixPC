package com.example.fixpc.repository

import com.example.fixpc.data.local.DiagnosisSessionDao
import com.example.fixpc.data.local.DiagnosisSessionEntity
import com.example.fixpc.model.DiagnosisSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(private val dao: DiagnosisSessionDao) {

    fun getAllSessions(): Flow<List<DiagnosisSession>> {
        return dao.getAllSessions().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun saveSession(session: DiagnosisSession) {
        dao.insertSession(DiagnosisSessionEntity.fromModel(session))
    }

    suspend fun deleteSession(sessionId: String) {
        dao.deleteSession(sessionId)
    }

    suspend fun clearAll() {
        dao.deleteAllSessions()
    }
}
