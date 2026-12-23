package com.example.fixpc.repository

import com.example.fixpc.data.local.ComputerProfileDao
import com.example.fixpc.data.local.ComputerProfileEntity
import com.example.fixpc.model.ComputerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ComputerProfileRepository(private val dao: ComputerProfileDao) {

    fun getProfileFlow(): Flow<ComputerProfile?> {
        return dao.getProfileFlow().map { it?.toModel() }
    }

    suspend fun getProfile(): ComputerProfile? {
        return dao.getProfile()?.toModel()
    }

    suspend fun saveProfile(profile: ComputerProfile) {
        dao.saveProfile(ComputerProfileEntity.fromModel(profile))
    }

    suspend fun clearProfile() {
        dao.clearProfile()
    }
}
