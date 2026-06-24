package com.babyfood.data.repository

import com.babyfood.data.database.dao.KnowledgeCardDao
import com.babyfood.data.database.entity.KnowledgeCardEntity
import com.babyfood.data.model.KnowledgeCard
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KnowledgeCardRepository @Inject constructor(
    private val knowledgeCardDao: KnowledgeCardDao,
    private val gson: Gson
) {
    fun getAllCards(): Flow<List<KnowledgeCard>> {
        return knowledgeCardDao.getAllCards().map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getCardsByCategory(category: String): Flow<List<KnowledgeCard>> {
        return knowledgeCardDao.getCardsByCategory(category).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getCardById(id: String): KnowledgeCard? {
        return knowledgeCardDao.getCardById(id)?.toModel()
    }

    fun getTopCards(limit: Int): Flow<List<KnowledgeCard>> {
        return knowledgeCardDao.getTopCards(limit).map { entities ->
            entities.map { it.toModel() }
        }
    }

    private fun KnowledgeCardEntity.toModel(): KnowledgeCard {
        val listType = object : TypeToken<List<String>>() {}.type
        return KnowledgeCard(
            cardId = cardId,
            title = title,
            category = category,
            priority = priority,
            contentSummary = contentSummary,
            keyPoints = gson.fromJson(keyPoints, listType),
            recommendedFoods = gson.fromJson(recommendedFoods, listType),
            sourceRating = sourceRating
        )
    }
}
