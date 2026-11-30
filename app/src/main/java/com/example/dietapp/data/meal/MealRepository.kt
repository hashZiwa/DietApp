package com.example.dietapp.data.meal

import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.toMealRecord
import com.example.dietapp.ui.input.MealDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** 식사 기록 저장소 인터페이스 */
interface MealRepository {
    /** 저장된 모든 식사 목록을 가져온다 */
    fun getAllMeals(): Flow<List<MealRecord>>

    /** 식사 ID로 단일 식사 기록 조회 */
    fun getMealById(id: String): Flow<MealRecord?>

    /** 식사 기록 저장 */
    suspend fun saveMeal(meal: MealRecord)

    /** 입력 화면의 MealDraft를 식사 기록으로 저장 */
    suspend fun addMealDraft(draft: MealDraft): MealRecord
}

/**
 * 식사 기록 메모리 저장소. 앱을 끄면 기록이 사라지므로 테스트·미리보기용으로만 쓴다.
 * 실제 앱은 [RoomMealRepository]를 쓴다.
 */
class InMemoryMealRepository(
    initialMeals: List<MealRecord> = emptyList(),
) : MealRepository {

    private val _meals = MutableStateFlow(initialMeals)

    override fun getAllMeals(): Flow<List<MealRecord>> = _meals.asStateFlow()

    override fun getMealById(id: String): Flow<MealRecord?> =
        _meals.map { meals -> meals.find { it.id == id } }

    override suspend fun saveMeal(meal: MealRecord) {
        _meals.update { current ->
            val index = current.indexOfFirst { it.id == meal.id }
            if (index >= 0) {
                current.toMutableList().apply { set(index, meal) }
            } else {
                listOf(meal) + current
            }
        }
    }

    override suspend fun addMealDraft(draft: MealDraft): MealRecord {
        val record = draft.toMealRecord()
        saveMeal(record)
        return record
    }
}
