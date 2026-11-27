package com.example.dietapp.ui.meals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietapp.data.meal.MealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MealListViewModel(
    mealRepository: MealRepository,
) : ViewModel() {

    private val _selectedMealId = MutableStateFlow<String?>(null)

    /**
     * [MealRepository.getAllMeals] Flow와 선택된 식사 ID 상태를 [combine]하여
     * 코루틴 [viewModelScope] 기반으로 UI 상태를 실시간 갱신한다.
     */
    val state: StateFlow<MealListUiState> = combine(
        mealRepository.getAllMeals(),
        _selectedMealId,
    ) { meals, selectedId ->
        MealListUiState(
            isLoading = false,
            meals = meals,
            selectedMealId = selectedId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MealListUiState(isLoading = true),
    )

    /** 식사 카드 클릭 시 상세 화면으로 이동 */
    fun onSelectMeal(mealId: String) {
        _selectedMealId.update { mealId }
    }

    /** 상세 화면 닫기 (목록 화면으로 돌아가기) */
    fun onDismissDetail() {
        _selectedMealId.update { null }
    }

    companion object {
        fun factory(mealRepository: MealRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MealListViewModel(mealRepository) }
        }
    }
}
