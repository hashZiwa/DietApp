package com.example.dietapp.domain.analysis

import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import java.time.LocalDate

/**
 * 식사 기록 목록과 기준일(today)을 받아 기간별 총 열량 및 끼니 종류별 영양소를 집계하는 도메인 계산기.
 */
object MealAnalysisCalculator {

    fun calculate(
        meals: List<MealRecord>,
        today: LocalDate = LocalDate.now(),
    ): MealAnalysisResult {
        val day1Start = today
        val days7Start = today.minusDays(6)
        val days30Start = today.minusDays(29)

        val day1Meals = meals.filter { !it.eatenAt.toLocalDate().isBefore(day1Start) && !it.eatenAt.toLocalDate().isAfter(today) }
        val days7Meals = meals.filter { !it.eatenAt.toLocalDate().isBefore(days7Start) && !it.eatenAt.toLocalDate().isAfter(today) }
        val days30Meals = meals.filter { !it.eatenAt.toLocalDate().isBefore(days30Start) && !it.eatenAt.toLocalDate().isAfter(today) }

        val day1Kcal = day1Meals.mapNotNull { it.totalKcal }.sum()
        val days7Kcal = days7Meals.mapNotNull { it.totalKcal }.sum()
        val days30Kcal = days30Meals.mapNotNull { it.totalKcal }.sum()

        val day1Summary = PeriodSummary(AnalysisPeriod.DAY_1, day1Start, today, day1Kcal, day1Meals.size)
        val days7Summary = PeriodSummary(AnalysisPeriod.DAYS_7, days7Start, today, days7Kcal, days7Meals.size)
        val days30Summary = PeriodSummary(AnalysisPeriod.DAYS_30, days30Start, today, days30Kcal, days30Meals.size)

        // 최근 30일 끼니 종류별 집계 (조식, 중식, 석식, 간식/음료 순서)
        val mealTypeAnalyses = MealType.entries.map { type ->
            val typeMeals = days30Meals.filter { it.mealType == type }
            val kcal = typeMeals.mapNotNull { it.totalKcal }.sum()
            val carbs = typeMeals.mapNotNull { it.totalCarbs }.sum()
            val protein = typeMeals.mapNotNull { it.totalProtein }.sum()
            val fat = typeMeals.mapNotNull { it.totalFat }.sum()
            val ratio = if (days30Kcal > 0.0) kcal / days30Kcal else 0.0

            MealTypeAnalysis(
                mealType = type,
                mealCount = typeMeals.size,
                totalKcal = kcal,
                totalCarbs = carbs,
                totalProtein = protein,
                totalFat = fat,
                kcalRatio = ratio,
            )
        }

        return MealAnalysisResult(
            day1Summary = day1Summary,
            days7Summary = days7Summary,
            days30Summary = days30Summary,
            mealTypeAnalyses = mealTypeAnalyses,
            hasDataIn30Days = days30Meals.isNotEmpty(),
        )
    }
}
