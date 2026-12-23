package com.example.fixpc.model

data class FavoriteSolution(
    val id: String,
    val sourceId: String?,
    val title: String,
    val description: String,
    val content: String,
    val category: String,
    val dateAdded: Long = System.currentTimeMillis(),
    val sourceType: String // CATEGORY, DIAGNOSIS, AI
)
