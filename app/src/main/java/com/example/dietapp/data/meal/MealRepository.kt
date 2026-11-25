package com.example.dietapp.data.meal

import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import com.example.dietapp.domain.model.toMealRecord
import com.example.dietapp.ui.input.MealDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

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
 * 식사 기록 메모리 저장소.
 * 데모 및 초기 테스트를 위한 샘플 식사 데이터(다양한 날짜, 100g당 기준, 실제 섭취량 기준, 누락 영양소 등)를 포함한다.
 */
class InMemoryMealRepository(
    initialMeals: List<MealRecord> = createSampleMeals(),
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

    companion object {
        private fun createSampleMeals(): List<MealRecord> {
            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            val twoDaysAgo = today.minusDays(2)

            return listOf(
                // 오늘 점심 (100g당 기준 음식들)
                MealRecord(
                    id = "sample_meal_1",
                    eatenAt = LocalDateTime.of(today, LocalTime.of(12, 30)),
                    mealType = MealType.LUNCH,
                    photoUri = null,
                    items = listOf(
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "쌀밥",
                            grams = 210.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 152.0,
                            carbsPerBasis = 33.4,
                            proteinPerBasis = 2.7,
                            fatPerBasis = 0.3,
                        ),
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "김치찌개 (돼지고기)",
                            grams = 250.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 68.0,
                            carbsPerBasis = 3.2,
                            proteinPerBasis = 5.6,
                            fatPerBasis = 3.8,
                        ),
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "계란말이",
                            grams = 80.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 160.0,
                            carbsPerBasis = 1.5,
                            proteinPerBasis = 11.2,
                            fatPerBasis = 12.0,
                        ),
                    ),
                ),
                // 오늘 아침 (100g당 기준 음식)
                MealRecord(
                    id = "sample_meal_2",
                    eatenAt = LocalDateTime.of(today, LocalTime.of(8, 15)),
                    mealType = MealType.BREAKFAST,
                    photoUri = null,
                    items = listOf(
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "식빵",
                            grams = 70.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 266.0,
                            carbsPerBasis = 49.0,
                            proteinPerBasis = 8.8,
                            fatPerBasis = 3.7,
                        ),
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "우유",
                            grams = 200.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 65.0,
                            carbsPerBasis = 4.8,
                            proteinPerBasis = 3.2,
                            fatPerBasis = 3.6,
                        ),
                    ),
                ),
                // 어제 저녁 (실제 섭취량 기준 + 영양소 누락/정보 없음 샘플 포함)
                MealRecord(
                    id = "sample_meal_3",
                    eatenAt = LocalDateTime.of(yesterday, LocalTime.of(19, 0)),
                    mealType = MealType.DINNER,
                    photoUri = null,
                    items = listOf(
                        // 실제 섭취량 기준 샘플 (저장된 240.0 kcal 그대로 사용)
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "수제 샐러드 팩",
                            grams = 180.0,
                            basis = NutritionBasis.ACTUAL_INTAKE,
                            kcalPerBasis = 240.0,
                            carbsPerBasis = 15.0,
                            proteinPerBasis = 8.0,
                            fatPerBasis = 16.0,
                        ),
                        // 영양소 누락 샘플 (지방과 탄수화물 정보 없음)
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "특제 소스 닭가슴살",
                            grams = 120.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 130.0,
                            carbsPerBasis = null, // 정보 없음
                            proteinPerBasis = 23.0,
                            fatPerBasis = null, // 정보 없음
                        ),
                    ),
                ),
                // 2일 전 간식
                MealRecord(
                    id = "sample_meal_4",
                    eatenAt = LocalDateTime.of(twoDaysAgo, LocalTime.of(15, 30)),
                    mealType = MealType.SNACK,
                    photoUri = null,
                    items = listOf(
                        MealItemRecord(
                            id = UUID.randomUUID().toString(),
                            name = "아메리카노",
                            grams = 355.0,
                            basis = NutritionBasis.PER_100G,
                            kcalPerBasis = 3.0,
                            carbsPerBasis = 0.5,
                            proteinPerBasis = 0.3,
                            fatPerBasis = 0.0,
                        ),
                    ),
                ),
            )
        }
    }
}
