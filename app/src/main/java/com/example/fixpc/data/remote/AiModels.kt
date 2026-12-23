package com.example.fixpc.data.remote

data class AiAnalysisRequest(
    val prompt: String,
    val context: String? = "PC Troubleshooting"
)

data class AiAnalysisResponse(
    val answer: String,
    val confidence: Double? = 1.0
)
