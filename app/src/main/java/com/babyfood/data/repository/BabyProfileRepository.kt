package com.babyfood.data.repository

import com.babyfood.data.database.dao.BabyProfileDao
import com.babyfood.data.database.entity.BabyProfileEntity
import com.babyfood.data.model.BabyProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BabyProfileRepository @Inject constructor(
    private val babyProfileDao: BabyProfileDao
) {
    fun getAllProfiles(): Flow<List<BabyProfile>> {
        return babyProfileDao.getAllProfiles().map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getProfileById(id: Long): BabyProfile? {
        return babyProfileDao.getProfileById(id)?.toModel()
    }

    suspend fun getFirstProfile(): BabyProfile? {
        return babyProfileDao.getFirstProfile()?.toModel()
    }

    fun getFirstProfileFlow(): Flow<BabyProfile?> {
        return babyProfileDao.getFirstProfileFlow().map { it?.toModel() }
    }

    suspend fun insertProfile(profile: BabyProfile): Long {
        return babyProfileDao.insert(profile.toEntity())
    }

    suspend fun updateProfile(profile: BabyProfile) {
        babyProfileDao.update(profile.toEntity())
    }

    suspend fun deleteProfile(id: Long) {
        babyProfileDao.deleteById(id)
    }

    private fun BabyProfileEntity.toModel() = BabyProfile(
        id = id,
        name = name,
        birthDate = birthDate,
        gender = gender,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun BabyProfile.toEntity() = BabyProfileEntity(
        id = id,
        name = name,
        birthDate = birthDate,
        gender = gender,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
