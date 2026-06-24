package com.babyfood.di

import android.content.Context
import androidx.room.Room
import com.babyfood.data.database.BabyFoodDatabase
import com.babyfood.data.database.dao.AllergenDao
import com.babyfood.data.database.dao.BabyProfileDao
import com.babyfood.data.database.dao.FeedingRecordDao
import com.babyfood.data.database.dao.IngredientDao
import com.babyfood.data.database.dao.KnowledgeCardDao
import com.babyfood.data.database.dao.RecipeDao
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder().create()
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BabyFoodDatabase {
        return Room.databaseBuilder(
            context,
            BabyFoodDatabase::class.java,
            "baby_food_database"
        )
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideIngredientDao(database: BabyFoodDatabase): IngredientDao {
        return database.ingredientDao()
    }

    @Provides
    fun provideRecipeDao(database: BabyFoodDatabase): RecipeDao {
        return database.recipeDao()
    }

    @Provides
    fun provideFeedingRecordDao(database: BabyFoodDatabase): FeedingRecordDao {
        return database.feedingRecordDao()
    }

    @Provides
    fun provideBabyProfileDao(database: BabyFoodDatabase): BabyProfileDao {
        return database.babyProfileDao()
    }

    @Provides
    fun provideKnowledgeCardDao(database: BabyFoodDatabase): KnowledgeCardDao {
        return database.knowledgeCardDao()
    }

    @Provides
    fun provideAllergenDao(database: BabyFoodDatabase): AllergenDao {
        return database.allergenDao()
    }
}
