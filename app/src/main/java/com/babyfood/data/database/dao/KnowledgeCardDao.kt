package com.babyfood.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.babyfood.data.database.entity.KnowledgeCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeCardDao {
    @Query("SELECT * FROM knowledge_cards ORDER BY priority DESC, title ASC")
    fun getAllCards(): Flow<List<KnowledgeCardEntity>>

    @Query("SELECT * FROM knowledge_cards WHERE category = :category ORDER BY priority DESC, title ASC")
    fun getCardsByCategory(category: String): Flow<List<KnowledgeCardEntity>>

    @Query("SELECT * FROM knowledge_cards WHERE card_id = :id")
    suspend fun getCardById(id: String): KnowledgeCardEntity?

    @Query("SELECT * FROM knowledge_cards ORDER BY priority DESC, title ASC LIMIT :limit")
    fun getTopCards(limit: Int): Flow<List<KnowledgeCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<KnowledgeCardEntity>)

    @Query("SELECT COUNT(*) FROM knowledge_cards")
    suspend fun getCount(): Int
}
