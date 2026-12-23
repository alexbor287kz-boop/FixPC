package com.example.fixpc.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ComputerProfileDao {

    @Query("SELECT * FROM computer_profile WHERE id = 'my_pc' LIMIT 1")
    fun getProfileFlow(): Flow<ComputerProfileEntity?>

    @Query("SELECT * FROM computer_profile WHERE id = 'my_pc' LIMIT 1")
    suspend fun getProfile(): ComputerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ComputerProfileEntity)

    @Query("DELETE FROM computer_profile")
    suspend fun clearProfile()
}
