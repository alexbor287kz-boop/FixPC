package com.example.fixpc.model

data class DiagnosisStep(
    val id: String,
    val question: String,
    val yesNextStepId: String?,
    val noNextStepId: String?,
    val unknownNextStepId: String?,
    val explanation: String?
)
