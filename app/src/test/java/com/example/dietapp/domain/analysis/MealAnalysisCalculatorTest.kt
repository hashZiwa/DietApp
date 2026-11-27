package com.example.dietapp.domain.analysis

import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class MealAnalysisCalculatorTest {

    private val today = LocalDate.of(2026, 11, 27)

    @Test
    fun `최근 1일 7일 30일 기간 계산 및 집계 시작일 종료일 검증`() {
        val result = MealAnalysisCalculator.calculate(meals = emptyList(), today = today)

        // 최근 1일: 11/27 ~ 11/27
        assertEquals(today, result.day1Summary.startDate)
        assertEquals(today, result.day1Summary.endDate)

        // 최근 7일: 11/22 ~ 11/27
        assertEquals(today.minusDays(6), result.days7Summary.startDate)
        assertEquals(today, result.days7Summary.endDate)

        // 최근 30일: 10/29 ~ 11/27
        assertEquals(today.minusDays(29), result.days30Summary.startDate)
        assertEquals(today, result.days30Summary.endDate)
    }

    @Test
    fun `기간별 식사 기록 총 열량 집계 검증`() {
        val todayMeal = MealRecord(
            eatenAt = LocalDateTime.of(today, LocalTime.of(12, 0)),
            mealType = MealType.LUNCH,
            items = listOf(createItem("점심밥", 500.0)),
        )
        val days5AgoMeal = MealRecord(
            eatenAt = LocalDateTime.of(today.minusDays(5), LocalTime.of(8, 0)),
            mealType = MealType.BREAKFAST,
            items = listOf(createItem("아침빵", 300.0)),
        )
        val days20AgoMeal = MealRecord(
            eatenAt = LocalDateTime.of(today.minusDays(20), LocalTime.of(19, 0)),
            mealType = MealType.DINNER,
            items = listOf(createItem("저녁고기", 700.0)),
        )
        val days40AgoMeal = MealRecord( // 30일 이전 식사는 제외되어야 함
            eatenAt = LocalDateTime.of(today.minusDays(40), LocalTime.of(12, 0)),
            mealType = MealType.LUNCH,
            items = listOf(createItem("오래된식사", 1000.0)),
        )

        val meals = listOf(todayMeal, days5AgoMeal, days20AgoMeal, days40AgoMeal)
        val result = MealAnalysisCalculator.calculate(meals = meals, today = today)

        // 1일: 오늘 식사만 (500 kcal)
        assertEquals(500.0, result.day1Summary.totalKcal, 0.001)
        assertEquals(1, result.day1Summary.mealCount)

        // 7일: 오늘 + 5일전 식사 (500 + 300 = 800 kcal)
        assertEquals(800.0, result.days7Summary.totalKcal, 0.001)
        assertEquals(2, result.days7Summary.mealCount)

        // 30일: 오늘 + 5일전 + 20일전 식사 (500 + 300 + 700 = 1500 kcal)
        assertEquals(1500.0, result.days30Summary.totalKcal, 0.001)
        assertEquals(3, result.days30Summary.mealCount)
        assertTrue(result.hasDataIn30Days)
    }

    @Test
    fun `끼니 종류별 열량 및 영양소 합계 비교 검증`() {
        val breakfast = MealRecord(
            eatenAt = LocalDateTime.of(today, LocalTime.of(8, 0)),
            mealType = MealType.BREAKFAST,
            items = listOf(createItem("토스트", 200.0, carbs = 30.0, protein = 5.0, fat = 4.0)),
        )
        val lunch = MealRecord(
            eatenAt = LocalDateTime.of(today, LocalTime.of(12, 30)),
            mealType = MealType.LUNCH,
            items = listOf(createItem("비빔밥", 600.0, carbs = 80.0, protein = 20.0, fat = 10.0)),
        )

        val result = MealAnalysisCalculator.calculate(meals = listOf(breakfast, lunch), today = today)
        val analyses = result.mealTypeAnalyses.associateBy { it.mealType }

        // 조식
        val breakfastAnalysis = analyses[MealType.BREAKFAST]!!
        assertEquals(1, breakfastAnalysis.mealCount)
        assertEquals(200.0, breakfastAnalysis.totalKcal, 0.001)
        assertEquals(30.0, breakfastAnalysis.totalCarbs, 0.001)
        assertEquals(5.0, breakfastAnalysis.totalProtein, 0.001)
        assertEquals(4.0, breakfastAnalysis.totalFat, 0.001)

        // 중식
        val lunchAnalysis = analyses[MealType.LUNCH]!!
        assertEquals(1, lunchAnalysis.mealCount)
        assertEquals(600.0, lunchAnalysis.totalKcal, 0.001)
        assertEquals(80.0, lunchAnalysis.totalCarbs, 0.001)

        // 석식, 간식/음료 (기록 없음 -> 0)
        assertEquals(0, analyses[MealType.DINNER]!!.mealCount)
        assertEquals(0.0, analyses[MealType.DINNER]!!.totalKcal, 0.001)
        assertEquals(0, analyses[MealType.SNACK]!!.mealCount)
    }

    @Test
    fun `기록이 없는 경우 빈 상태 검증`() {
        val result = MealAnalysisCalculator.calculate(meals = emptyList(), today = today)
        assertFalse(result.hasDataIn30Days)
        assertEquals(0.0, result.days30Summary.totalKcal, 0.001)
    }

    private fun createItem(
        name: String,
        kcal: Double,
        carbs: Double = 10.0,
        protein: Double = 10.0,
        fat: Double = 5.0,
    ): MealItemRecord = MealItemRecord(
        name = name,
        grams = 100.0,
        basis = NutritionBasis.PER_100G,
        kcalPerBasis = kcal,
        carbsPerBasis = carbs,
        proteinPerBasis = protein,
        fatPerBasis = fat,
    )
}
