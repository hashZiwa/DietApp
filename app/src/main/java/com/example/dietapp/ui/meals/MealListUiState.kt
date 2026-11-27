package com.example.dietapp.ui.meals

import com.example.dietapp.domain.model.MealRecord
import java.time.LocalDate

/**
 * 식사 목록 화면의 UI 상태.
 * 식사 기록들을 날짜별로 그룹화하고, 최신 날짜와 최신 식사가 먼저 보이도록 정렬한다.
 */
data class MealListUiState(
    /** 로딩 중 여부 */
    val isLoading: Boolean = true,
    /** 전체 식사 목록 */
    val meals: List<MealRecord> = emptyList(),
    /** 상세 화면을 보여줄 식사 ID (null이면 목록 화면 표시) */
    val selectedMealId: String? = null,
) {
    /**
     * 식사 기록을 날짜(LocalDate)별로 묶고:
     * 1. 날짜 내림차순(최신 날짜 먼저)
     * 2. 동일 날짜 내에서는 식사 시각 내림차순(최신 식사 먼저)
     * 정렬한 맵을 반환한다.
     */
    val groupedMealsByDate: List<Pair<LocalDate, List<MealRecord>>>
        get() {
            return meals
                .groupBy { it.eatenAt.toLocalDate() }
                .mapValues { (_, dayMeals) ->
                    dayMeals.sortedByDescending { it.eatenAt }
                }
                .toList()
                .sortedByDescending { (date, _) -> date }
        }

    /** 현재 선택된 상세 식사 정보 */
    val selectedMeal: MealRecord?
        get() = selectedMealId?.let { id -> meals.find { it.id == id } }
}
