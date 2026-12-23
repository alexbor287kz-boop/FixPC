package com.example.fixpc.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteSolutionDao {

    @Query("SELECT * FROM favorite_solutions ORDER BY dateAdded DESC")
    fun getAllFavorites(): Flow<List<FavoriteSolutionEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_solutions WHERE id = :id OR sourceId = :id LIMIT 1)")
    fun isFavoriteFlow(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_solutions WHERE id = :id OR sourceId = :id LIMIT 1)")
    suspend fun isFavorite(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteSolutionEntity)

    @Query("DELETE FROM favorite_solutions WHERE id = :id OR sourceId = :id")
    suspend fun deleteFavorite(id: String)

    @Query("DELETE FROM favorite_solutions")
    suspend fun clearAllFavorites()
}
