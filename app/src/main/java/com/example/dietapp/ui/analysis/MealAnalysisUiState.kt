package com.example.dietapp.ui.analysis

import com.example.dietapp.domain.analysis.MealAnalysisResult

/**
 * 식사 분석 화면의 UI 상태.
 */
data class MealAnalysisUiState(
    val isLoading: Boolean = true,
    val result: MealAnalysisResult? = null,
) {
    val hasData: Boolean get() = result?.hasDataIn30Days == true
}
