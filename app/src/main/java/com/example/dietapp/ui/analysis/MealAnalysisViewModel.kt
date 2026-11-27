package com.example.dietapp.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietapp.data.meal.MealRepository
import com.example.dietapp.domain.analysis.MealAnalysisCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class MealAnalysisViewModel(
    private val mealRepository: MealRepository,
    private val todayProvider: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private val _state = MutableStateFlow(MealAnalysisUiState())
    val state: StateFlow<MealAnalysisUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            mealRepository.getAllMeals().collect { meals ->
                val result = MealAnalysisCalculator.calculate(meals, todayProvider())
                _state.update { it.copy(isLoading = false, result = result) }
            }
        }
    }

    companion object {
        fun factory(mealRepository: MealRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MealAnalysisViewModel(mealRepository) }
        }
    }
}
