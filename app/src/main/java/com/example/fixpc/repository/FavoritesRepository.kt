package com.example.fixpc.repository

import com.example.fixpc.data.local.FavoriteSolutionDao
import com.example.fixpc.data.local.FavoriteSolutionEntity
import com.example.fixpc.model.FavoriteSolution
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(private val dao: FavoriteSolutionDao) {

    fun getAllFavorites(): Flow<List<FavoriteSolution>> {
        return dao.getAllFavorites().map { list ->
            list.map { it.toModel() }
        }
    }

    fun isFavoriteFlow(id: String): Flow<Boolean> {
        return dao.isFavoriteFlow(id)
    }

    suspend fun isFavorite(id: String): Boolean {
        return dao.isFavorite(id)
    }

    suspend fun toggleFavorite(favorite: FavoriteSolution): Boolean {
        val currentlyFav = dao.isFavorite(favorite.id) || (favorite.sourceId != null && dao.isFavorite(favorite.sourceId))
        return if (currentlyFav) {
            dao.deleteFavorite(favorite.id)
            if (favorite.sourceId != null) dao.deleteFavorite(favorite.sourceId)
            false
        } else {
            dao.insertFavorite(FavoriteSolutionEntity.fromModel(favorite))
            true
        }
    }

    suspend fun deleteFavorite(id: String) {
        dao.deleteFavorite(id)
    }

    suspend fun clearAll() {
        dao.clearAllFavorites()
    }
}
