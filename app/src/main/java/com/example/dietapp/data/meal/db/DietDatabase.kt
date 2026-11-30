package com.example.dietapp.data.meal.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MealEntity::class, MealItemEntity::class], version = 1, exportSchema = false)
abstract class DietDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao

    companion object {
        private const val FILE_NAME = "diet.db"

        fun create(context: Context): DietDatabase =
            Room.databaseBuilder(context.applicationContext, DietDatabase::class.java, FILE_NAME).build()
    }
}
