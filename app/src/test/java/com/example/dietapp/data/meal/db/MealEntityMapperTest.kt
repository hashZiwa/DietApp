package com.example.dietapp.data.meal.db

import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

/** 식사 기록을 DB 형태로 바꿨다가 되돌려도 값이 그대로인지 확인한다. */
class MealEntityMapperTest {

    private val meal = MealRecord(
        id = "meal_1",
        eatenAt = LocalDateTime.of(2026, 11, 28, 12, 30),
        mealType = MealType.LUNCH,
        photoUri = "file:///data/meal_photos/a.jpg",
        items = listOf(
            MealItemRecord(id = "i1", name = "쌀밥", grams = 210.0, kcalPerBasis = 152.0, carbsPerBasis = 33.4, proteinPerBasis = 2.7, fatPerBasis = 0.3),
            MealItemRecord(id = "i2", name = "샐러드", grams = 180.0, basis = NutritionBasis.ACTUAL_INTAKE, kcalPerBasis = 240.0),
        ),
    )

    private fun roundTrip(record: MealRecord): MealRecord =
        MealWithItems(record.toEntity(), record.toItemEntities()).toRecord()

    @Test
    fun roundTrip_keepsAllValues() {
        assertEquals(meal, roundTrip(meal))
    }

    @Test
    fun roundTrip_keepsMissingNutrientsAsNull() {
        val item = roundTrip(meal).items[1]
        assertNull(item.carbsPerBasis)
        assertNull(item.proteinPerBasis)
        assertNull(item.fatPerBasis)
        assertEquals(NutritionBasis.ACTUAL_INTAKE, item.basis)
    }

    @Test
    fun toRecord_restoresItemOrderByPosition() {
        // DB가 음식 순서를 뒤섞어 돌려줘도 입력한 순서로 되돌린다.
        val shuffled = MealWithItems(meal.toEntity(), meal.toItemEntities().reversed())
        assertEquals(listOf("쌀밥", "샐러드"), shuffled.toRecord().items.map { it.name })
    }

    @Test
    fun toEntity_laterMealHasLargerSortKey() {
        val later = meal.copy(eatenAt = meal.eatenAt.plusMinutes(1))
        assertEquals(60L, later.toEntity().eatenAtEpochSecond - meal.toEntity().eatenAtEpochSecond)
    }

    @Test
    fun toRecord_unknownEnumNames_fallBackToDefaults() {
        val row = MealWithItems(
            meal.toEntity().copy(mealType = "BRUNCH"),
            meal.toItemEntities().map { it.copy(basis = "PER_SERVING") },
        )
        val record = row.toRecord()
        assertEquals(MealType.SNACK, record.mealType)
        assertEquals(NutritionBasis.PER_100G, record.items.first().basis)
    }
}
