package com.example.fixpc.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixpc.model.DiagnosisSession

@Entity(tableName = "diagnosis_sessions")
data class DiagnosisSessionEntity(
    @PrimaryKey
    val id: String,
    val problemId: String?,
    val problemTitle: String,
    val userDescription: String?,
    val result: String,
    val recommendations: String, // Stored as comma-separated string or JSON string
    val createdAt: Long
) {
    fun toModel(): DiagnosisSession {
        return DiagnosisSession(
            id = id,
            problemId = problemId,
            problemTitle = problemTitle,
            userDescription = userDescription,
            result = result,
            recommendations = recommendations.split("||").filter { it.isNotBlank() },
            createdAt = createdAt
        )
    }

    companion object {
        fun fromModel(model: DiagnosisSession): DiagnosisSessionEntity {
            return DiagnosisSessionEntity(
                id = model.id,
                problemId = model.problemId,
                problemTitle = model.problemTitle,
                userDescription = model.userDescription,
                result = model.result,
                recommendations = model.recommendations.joinToString("||"),
                createdAt = model.createdAt
            )
        }
    }
}
