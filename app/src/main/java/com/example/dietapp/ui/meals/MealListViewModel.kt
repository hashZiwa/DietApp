package com.example.dietapp.ui.meals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietapp.data.meal.MealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MealListViewModel(
    private val mealRepository: MealRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MealListUiState())
    val state: StateFlow<MealListUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            mealRepository.getAllMeals().collect { meals ->
                _state.update { it.copy(isLoading = false, meals = meals) }
            }
        }
    }

    /** 식사 카드 클릭 시 상세 화면으로 이동 */
    fun onSelectMeal(mealId: String) {
        _state.update { it.copy(selectedMealId = mealId) }
    }

    /** 상세 화면 닫기 (목록 화면으로 돌아가기) */
    fun onDismissDetail() {
        _state.update { it.copy(selectedMealId = null) }
    }

    companion object {
        fun factory(mealRepository: MealRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MealListViewModel(mealRepository) }
        }
    }
}
