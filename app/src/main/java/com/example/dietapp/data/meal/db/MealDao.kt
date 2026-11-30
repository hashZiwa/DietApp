package com.example.dietapp.data.meal.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    /** 모든 식사를 최근 것부터. DB가 바뀌면 Flow가 새 목록을 다시 보낸다. */
    @Transaction
    @Query("SELECT * FROM meals ORDER BY eatenAtEpochSecond DESC")
    fun observeAll(): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :id")
    fun observeById(id: String): Flow<MealWithItems?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(meal: MealEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<MealItemEntity>)

    @Query("DELETE FROM meal_items WHERE mealId = :mealId")
    suspend fun deleteItemsOf(mealId: String)

    /** 식사와 음식 목록을 한 번에 저장한다. 이미 있는 식사면 음식 목록을 통째로 바꾼다. */
    @Transaction
    suspend fun saveMealWithItems(meal: MealEntity, items: List<MealItemEntity>) {
        upsertMeal(meal)
        deleteItemsOf(meal.id)
        insertItems(items)
    }
}
