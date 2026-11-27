package com.example.dietapp.domain.analysis

import com.example.dietapp.domain.model.MealType
import java.time.LocalDate

/** 집계 기간 구분 */
enum class AnalysisPeriod(val label: String, val days: Int) {
    DAY_1("최근 하루", 1),
    DAYS_7("최근 1주일", 7),
    DAYS_30("최근 1달", 30),
}

/** 한 기간 동안의 총 열량 및 집계 날짜 범위 요약 */
data class PeriodSummary(
    val period: AnalysisPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalKcal: Double,
    val mealCount: Int,
)

/** 끼니 종류별(조식, 중식, 석식, 간식 및 음료) 열량 및 3대 영양소 분석 결과 */
data class MealTypeAnalysis(
    val mealType: MealType,
    val mealCount: Int,
    val totalKcal: Double,
    val totalCarbs: Double,
    val totalProtein: Double,
    val totalFat: Double,
    /** 30일 전체 열량 중 이 끼니 종류가 차지하는 비율 (0.0 ~ 1.0) */
    val kcalRatio: Double = 0.0,
)

/** 식사 분석 전체 결과 데이터 */
data class MealAnalysisResult(
    /** 최근 1일(오늘) 요약 */
    val day1Summary: PeriodSummary,
    /** 최근 1주일(7일) 요약 */
    val days7Summary: PeriodSummary,
    /** 최근 1달(30일) 요약 */
    val days30Summary: PeriodSummary,
    /** 최근 30일간 끼니 종류별 분석 목록 (조식, 중식, 석식, 간식/음료 순) */
    val mealTypeAnalyses: List<MealTypeAnalysis>,
    /** 최근 30일 동안 식사 기록이 있는지 여부 */
    val hasDataIn30Days: Boolean,
)
