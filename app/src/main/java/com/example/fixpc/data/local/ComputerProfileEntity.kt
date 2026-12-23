package com.example.fixpc.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixpc.model.ComputerProfile

@Entity(tableName = "computer_profile")
data class ComputerProfileEntity(
    @PrimaryKey
    val id: String = "my_pc",
    val cpu: String,
    val gpu: String,
    val ram: String,
    val windowsVersion: String,
    val storageType: String,
    val storageCapacity: String
) {
    fun toModel(): ComputerProfile {
        return ComputerProfile(
            id = id,
            cpu = cpu,
            gpu = gpu,
            ram = ram,
            windowsVersion = windowsVersion,
            storageType = storageType,
            storageCapacity = storageCapacity
        )
    }

    companion object {
        fun fromModel(model: ComputerProfile): ComputerProfileEntity {
            return ComputerProfileEntity(
                id = model.id,
                cpu = model.cpu,
                gpu = model.gpu,
                ram = model.ram,
                windowsVersion = model.windowsVersion,
                storageType = model.storageType,
                storageCapacity = model.storageCapacity
            )
        }
    }
}
