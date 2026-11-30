package com.example.dietapp.ui.input

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietapp.data.food.Food
import com.example.dietapp.data.food.FoodRepository
import com.example.dietapp.domain.model.MealType
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

sealed interface MealInputEvent {
    data class Saved(val draft: MealDraft) : MealInputEvent
}

class MealInputViewModel(
    private val foodRepository: FoodRepository,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) : ViewModel() {

    private val _state = MutableStateFlow(MealInputUiState.initial(now()))
    val state: StateFlow<MealInputUiState> = _state.asStateFlow()

    private val _events = Channel<MealInputEvent>(Channel.BUFFERED)
    val events: Flow<MealInputEvent> = _events.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        // 전체 음식 보기 목록용
        viewModelScope.launch {
            val foods = foodRepository.getAll()
            _state.update { it.withAllFoods(foods) }
        }
    }

    fun onDateChange(date: LocalDate) = _state.update { it.withDate(date) }
    fun onTimeChange(time: LocalTime) = _state.update { it.withTime(time) }
    fun onMealTypeChange(type: MealType) = _state.update { it.withMealType(type) }
    fun onPhotoChange(uri: String?) = _state.update { it.withPhoto(uri) }
    fun onGramsChange(text: String) = _state.update { it.withGramsText(text) }
    fun onRemoveItem(key: Long) = _state.update { it.removeItem(key) }
    fun onAddItem() = _state.update { it.addPendingItem() }

    fun onQueryChange(query: String) {
        _state.update { it.withQuery(query) }
        searchJob?.cancel()
        if (query.isBlank() || _state.value.selectedFood != null) return
        searchJob = viewModelScope.launch {
            val results = foodRepository.search(query, limit = SUGGESTION_LIMIT)
            // 검색하는 동안 검색어가 바뀌었으면 오래된 결과는 버린다.
            _state.update { if (it.query == query && it.selectedFood == null) it.withSuggestions(results) else it }
        }
    }

    fun onSelectFood(food: Food) {
        searchJob?.cancel()
        _state.update { it.selectFood(food) }
    }

    fun onSave() {
        val draft = _state.value.toDraft()
        if (draft == null) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        _events.trySend(MealInputEvent.Saved(draft))
        _state.update { MealInputUiState.initial(now()).withAllFoods(it.allFoods) }
    }

    companion object {
        /**
         * 검색 결과 최대 개수. 자모 검색은 자음 하나만 쳐도 결과가 많지만,
         * 결과 목록이 높이 제한 + LazyColumn이라 화면에 보이는 줄만 그리므로 넉넉하게 둔다. (음식 DB 전체가 125개)
         */
        const val SUGGESTION_LIMIT = 200

        fun factory(foodRepository: FoodRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MealInputViewModel(foodRepository) }
        }
    }
}
