package com.example.fixpc.data.remote

interface AiApiService {
    
    suspend fun analyzeProblem(request: AiAnalysisRequest): AiAnalysisResponse
}
