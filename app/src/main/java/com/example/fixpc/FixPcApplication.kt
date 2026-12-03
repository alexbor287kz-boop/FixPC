package com.example.fixpc

import android.app.Application
import com.example.fixpc.data.local.AppDatabase
import com.example.fixpc.repository.AIRepository
import com.example.fixpc.repository.HistoryRepository
import com.example.fixpc.repository.KnowledgeRepository

class FixPcApplication : Application() {
    
    lateinit var database: AppDatabase
        private set
        
    lateinit var historyRepository: HistoryRepository
        private set
        
    lateinit var knowledgeRepository: KnowledgeRepository
        private set
        
    lateinit var aiRepository: AIRepository
        private set

    override fun onCreate() {
        super.onCreate()
        
        database = AppDatabase.getDatabase(this)
        historyRepository = HistoryRepository(database.diagnosisSessionDao())
        knowledgeRepository = KnowledgeRepository()
        aiRepository = AIRepository()
    }
}
