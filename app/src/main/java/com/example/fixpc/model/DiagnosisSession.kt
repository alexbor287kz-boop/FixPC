package com.example.fixpc.model

data class DiagnosisSession(
    val id: String,
    val problemId: String?,
    val problemTitle: String,
    val userDescription: String?,
    val result: String,
    val recommendations: List<String>,
    val createdAt: Long
)
