package com.example.fixpc.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixpc.model.FavoriteSolution

@Entity(tableName = "favorite_solutions")
data class FavoriteSolutionEntity(
    @PrimaryKey
    val id: String,
    val sourceId: String?,
    val title: String,
    val description: String,
    val content: String,
    val category: String,
    val dateAdded: Long,
    val sourceType: String
) {
    fun toModel(): FavoriteSolution {
        return FavoriteSolution(
            id = id,
            sourceId = sourceId,
            title = title,
            description = description,
            content = content,
            category = category,
            dateAdded = dateAdded,
            sourceType = sourceType
        )
    }

    companion object {
        fun fromModel(model: FavoriteSolution): FavoriteSolutionEntity {
            return FavoriteSolutionEntity(
                id = model.id,
                sourceId = model.sourceId,
                title = model.title,
                description = model.description,
                content = model.content,
                category = model.category,
                dateAdded = model.dateAdded,
                sourceType = model.sourceType
            )
        }
    }
}
