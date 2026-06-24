package com.babyfood.data.repository

import com.babyfood.data.database.dao.FeedingRecordDao
import com.babyfood.data.database.entity.FeedingRecordEntity
import com.babyfood.data.model.FeedingRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedingRecordRepository @Inject constructor(
    private val feedingRecordDao: FeedingRecordDao
) {
    fun getRecordsByBabyId(babyId: Long): Flow<List<FeedingRecord>> {
        return feedingRecordDao.getRecordsByBabyId(babyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getRecordsByDate(babyId: Long, date: String): Flow<List<FeedingRecord>> {
        return feedingRecordDao.getRecordsByDate(babyId, date).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getRecordById(id: Long): FeedingRecord? {
        return feedingRecordDao.getRecordById(id)?.toModel()
    }

    fun getReactionRecords(babyId: Long): Flow<List<FeedingRecord>> {
        return feedingRecordDao.getReactionRecords(babyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun insertRecord(record: FeedingRecord): Long {
        return feedingRecordDao.insert(record.toEntity())
    }

    suspend fun updateRecord(record: FeedingRecord) {
        feedingRecordDao.update(record.toEntity())
    }

    suspend fun deleteRecord(record: FeedingRecord) {
        feedingRecordDao.delete(record.toEntity())
    }

    private fun FeedingRecordEntity.toModel() = FeedingRecord(
        id = id,
        babyId = babyId,
        date = date,
        ingredientId = ingredientId,
        recipeId = recipeId,
        reaction = reaction,
        reactionDetail = reactionDetail,
        photoPath = photoPath,
        notes = notes,
        createdAt = createdAt
    )

    private fun FeedingRecord.toEntity() = FeedingRecordEntity(
        id = id,
        babyId = babyId,
        date = date,
        ingredientId = ingredientId,
        recipeId = recipeId,
        reaction = reaction,
        reactionDetail = reactionDetail,
        photoPath = photoPath,
        notes = notes,
        createdAt = createdAt
    )
}
