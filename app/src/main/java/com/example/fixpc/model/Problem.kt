package com.example.fixpc.model

data class Problem(
    val id: String,
    val title: String,
    val categoryId: String,
    val description: String,
    val causes: List<String>,
    val difficulty: String,
    val diagnosisSteps: List<DiagnosisStep>,
    val solutions: List<String>
)
