package com.example.dietapp.domain.model

import com.example.dietapp.ui.meals.MealListUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class MealRecordTest {

    @Test
    fun `100g당 기준인 항목의 영양소 계산 공식 검증`() {
        // 100g당 150 kcal, 탄 20g, 단 10g, 지 5g인 음식 200g 섭취
        val item = MealItemRecord(
            name = "테스트 음식",
            grams = 200.0,
            basis = NutritionBasis.PER_100G,
            kcalPerBasis = 150.0,
            carbsPerBasis = 20.0,
            proteinPerBasis = 10.0,
            fatPerBasis = 5.0,
        )

        assertEquals(300.0, item.calculatedKcal!!, 0.001)
        assertEquals(40.0, item.calculatedCarbs!!, 0.001)
        assertEquals(20.0, item.calculatedProtein!!, 0.001)
        assertEquals(10.0, item.calculatedFat!!, 0.001)
    }

    @Test
    fun `실제 섭취량 기준인 항목은 저장된 영양소 값 그대로 사용 검증`() {
        // 섭취량이 150g이더라도 실제 섭취량 기준이면 저장된 250 kcal 그대로 반환
        val item = MealItemRecord(
            name = "완제품 샐러드",
            grams = 150.0,
            basis = NutritionBasis.ACTUAL_INTAKE,
            kcalPerBasis = 250.0,
            carbsPerBasis = 15.0,
            proteinPerBasis = 8.0,
            fatPerBasis = 12.0,
        )

        assertEquals(250.0, item.calculatedKcal!!, 0.001)
        assertEquals(15.0, item.calculatedCarbs!!, 0.001)
        assertEquals(8.0, item.calculatedProtein!!, 0.001)
        assertEquals(12.0, item.calculatedFat!!, 0.001)
    }

    @Test
    fun `영양소가 누락된 항목은 0이 아닌 null(정보 없음) 반환 검증`() {
        val itemWithMissingCarbs = MealItemRecord(
            name = "특제 닭가슴살",
            grams = 100.0,
            basis = NutritionBasis.PER_100G,
            kcalPerBasis = 120.0,
            carbsPerBasis = null, // 영양 정보 누락
            proteinPerBasis = 22.0,
            fatPerBasis = null, // 영양 정보 누락
        )

        assertEquals(120.0, itemWithMissingCarbs.calculatedKcal!!, 0.001)
        assertNull(itemWithMissingCarbs.calculatedCarbs)
        assertEquals(22.0, itemWithMissingCarbs.calculatedProtein!!, 0.001)
        assertNull(itemWithMissingCarbs.calculatedFat)
    }

    @Test
    fun `식사 기록 날짜별 그룹화 및 최신순 정렬 검증`() {
        val today = LocalDate.of(2026, 11, 25)
        val yesterday = LocalDate.of(2026, 11, 24)

        val meal1 = MealRecord(
            id = "m1",
            eatenAt = LocalDateTime.of(today, LocalTime.of(8, 0)), // 오늘 아침
            mealType = MealType.BREAKFAST,
            items = emptyList(),
        )
        val meal2 = MealRecord(
            id = "m2",
            eatenAt = LocalDateTime.of(today, LocalTime.of(13, 0)), // 오늘 점심
            mealType = MealType.LUNCH,
            items = emptyList(),
        )
        val meal3 = MealRecord(
            id = "m3",
            eatenAt = LocalDateTime.of(yesterday, LocalTime.of(19, 0)), // 어제 저녁
            mealType = MealType.DINNER,
            items = emptyList(),
        )

        val state = MealListUiState(meals = listOf(meal1, meal3, meal2))
        val grouped = state.groupedMealsByDate

        // 1. 날짜 순서: 오늘(11/25) -> 어제(11/24)
        assertEquals(2, grouped.size)
        assertEquals(today, grouped[0].first)
        assertEquals(yesterday, grouped[1].first)

        // 2. 같은 날짜 안에서는 최신 식사가 먼저: 점심(13시) -> 아침(8시)
        val todayMeals = grouped[0].second
        assertEquals(2, todayMeals.size)
        assertEquals("m2", todayMeals[0].id)
        assertEquals("m1", todayMeals[1].id)
    }
}
