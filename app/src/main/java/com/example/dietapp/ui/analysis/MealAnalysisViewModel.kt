package com.example.dietapp.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietapp.data.meal.MealRepository
import com.example.dietapp.domain.analysis.MealAnalysisCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class MealAnalysisViewModel(
    mealRepository: MealRepository,
    todayProvider: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    /**
     * [MealRepository.getAllMeals] Flow를 비동기로 받아
     * 코루틴 [viewModelScope] 안에서 계산 결과를 실시간 변환([map])하고 [stateIn]으로 UI 상태를 갱신한다.
     */
    val state: StateFlow<MealAnalysisUiState> = mealRepository.getAllMeals()
        .map { meals ->
            val result = MealAnalysisCalculator.calculate(meals, todayProvider())
            MealAnalysisUiState(isLoading = false, result = result)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MealAnalysisUiState(isLoading = true),
        )

    companion object {
        fun factory(mealRepository: MealRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MealAnalysisViewModel(mealRepository) }
        }
    }
}
