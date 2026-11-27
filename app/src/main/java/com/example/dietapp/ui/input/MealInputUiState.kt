package com.example.dietapp.ui.input

import com.example.dietapp.data.food.Food
import com.example.dietapp.data.food.Serving
import com.example.dietapp.domain.Nutrition
import com.example.dietapp.domain.NutritionCalculator
import com.example.dietapp.domain.model.MealType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 음식을 분류별로 묶는다. 분류는 처음 나온 순서, 분류 안의 음식은 id 순이다.
 * 예: [쌀밥(밥), 미역국(국), 현미밥(밥)] → [밥: 쌀밥, 현미밥], [국: 미역국]
 */
fun groupFoodsByCategory(foods: List<Food>): List<Pair<String, List<Food>>> =
    foods.sortedBy { it.id }.groupBy { it.category }.toList()

/** 한 끼에 추가한 음식 한 줄 */
data class MealItemInput(
    /** 목록에서 줄을 구분하는 키 (삭제할 때 사용) */
    val key: Long,
    val food: Food,
    val grams: Double,
) {
    val nutrition: Nutrition get() = NutritionCalculator.forIntake(food, grams)
}

/** 저장 버튼을 눌렀을 때 만들어지는 식사 입력 결과. 식사 저장소에 넘길 값이다. */
data class MealDraft(
    val eatenAt: LocalDateTime,
    val mealType: MealType,
    /** 사진 선택기가 준 content URI. 저장할 때 앱 내부 저장소로 복사해야 한다. */
    val photoUri: String?,
    val items: List<MealItemInput>,
) {
    val totalNutrition: Nutrition get() = items.fold(Nutrition.ZERO) { sum, item -> sum + item.nutrition }
}

/**
 * 식사 입력 화면의 상태.
 *
 * 입력 요소 (과제 가이드 PDF "음식 입력하기"):
 * 1. 식사 날짜 및 시간 → [date], [time] (+ 분석에 쓰는 끼니 종류 [mealType])
 * 2. 음식 사진 → [photoUri]
 * 3. 음식과 반찬 이름 → [query]로 음식 DB를 검색해 [selectedFood]를 고른다
 * 4. 섭취량(g) → [gramsText]
 * 5. 영양소 미리보기 → [pendingNutrition](추가하려는 음식), [totalNutrition](이번 식사 합계)
 *
 * 상태를 바꾸는 함수는 모두 새 상태를 돌려주는 순수 함수라서 단위 테스트할 수 있다.
 */
data class MealInputUiState(
    val date: LocalDate,
    val time: LocalTime,
    val mealType: MealType,
    /** 사용자가 끼니 종류를 직접 골랐으면 true. 그 뒤로는 시간을 바꿔도 자동 추천하지 않는다. */
    val mealTypeChosenByUser: Boolean = false,
    val photoUri: String? = null,
    val query: String = "",
    val suggestions: List<Food> = emptyList(),
    val selectedFood: Food? = null,
    val gramsText: String = "",
    val items: List<MealItemInput> = emptyList(),
    val nextKey: Long = 1,
    /** 저장을 시도했는데 입력이 부족해서 오류를 보여줘야 하면 true */
    val showErrors: Boolean = false,
    /** 입력할 수 있는 전체 음식 (전체 음식 보기 목록용) */
    val allFoods: List<Food> = emptyList(),
) {
    /** 전체 음식을 분류별로 묶은 목록. 분류 순서는 음식 데이터(id 순)에 처음 나온 순서를 따른다. */
    val foodsByCategory: List<Pair<String, List<Food>>> get() = groupFoodsByCategory(allFoods)

    val pendingGrams: Double? get() = NutritionCalculator.parseGrams(gramsText)

    /** 고른 음식과 입력한 섭취량으로 계산한 영양소. 둘 중 하나라도 없으면 null. */
    val pendingNutrition: Nutrition?
        get() {
            val food = selectedFood ?: return null
            val grams = pendingGrams ?: return null
            return NutritionCalculator.forIntake(food, grams)
        }

    val gramsError: String?
        get() = when {
            gramsText.isBlank() -> if (showErrors && selectedFood != null) "섭취량을 입력하세요" else null
            pendingGrams == null -> "0보다 크고 ${NutritionCalculator.MAX_GRAMS.toInt()} 이하인 숫자를 입력하세요"
            else -> null
        }

    val canAddItem: Boolean get() = selectedFood != null && pendingGrams != null

    /** 추가한 음식들의 합계 */
    val totalNutrition: Nutrition get() = items.fold(Nutrition.ZERO) { sum, item -> sum + item.nutrition }

    /** 추가한 음식이 있거나, 지금 입력 중인 음식을 바로 추가할 수 있으면 저장할 수 있다. */
    val canSave: Boolean get() = items.isNotEmpty() || canAddItem

    val itemsError: String?
        get() = if (showErrors && !canSave) "음식을 하나 이상 추가하세요" else null

    fun withDate(date: LocalDate) = copy(date = date)

    fun withTime(time: LocalTime) = copy(
        time = time,
        mealType = if (mealTypeChosenByUser) mealType else MealType.suggestFor(time),
    )

    fun withMealType(type: MealType) = copy(mealType = type, mealTypeChosenByUser = true)

    fun withPhoto(uri: String?) = copy(photoUri = uri)

    /** 검색어가 바뀌면 고른 음식은 해제한다. 검색 결과는 [withSuggestions]로 따로 채운다. */
    fun withQuery(query: String) = copy(
        query = query,
        selectedFood = selectedFood?.takeIf { it.displayName == query },
        suggestions = if (query.isBlank()) emptyList() else suggestions,
    )

    fun withSuggestions(foods: List<Food>) = copy(suggestions = foods)

    fun selectFood(food: Food) = copy(selectedFood = food, query = food.displayName, suggestions = emptyList())

    fun withGramsText(text: String) = copy(gramsText = text)

    /**
     * 섭취량 제안 칩을 누르면 그 양을 섭취량 칸에 넣는다. 210.0 → "210", 52.5 → "52.5"
     * 이미 그 양이 들어 있으면(선택된 칩을 다시 누르면) 섭취량 칸을 비운다.
     */
    fun toggleServing(serving: Serving) = withGramsText(
        when {
            pendingGrams == serving.grams -> ""
            serving.grams % 1.0 == 0.0 -> serving.grams.toLong().toString()
            else -> serving.grams.toString()
        },
    )

    /**
     * 입력 중인 음식을 목록에 추가하고 입력칸을 비운다.
     * 이미 추가한 음식이면 새 줄을 만들지 않고 섭취량을 더한다.
     * 추가할 수 없는 상태면 오류 표시만 켠다.
     */
    fun addPendingItem(): MealInputUiState {
        val food = selectedFood
        val grams = pendingGrams
        if (food == null || grams == null) return copy(showErrors = true)

        val existing = items.find { it.food.id == food.id }
        val newItems = if (existing != null) {
            val merged = (existing.grams + grams).coerceAtMost(NutritionCalculator.MAX_GRAMS)
            items.map { if (it.key == existing.key) it.copy(grams = merged) else it }
        } else {
            items + MealItemInput(nextKey, food, grams)
        }
        return copy(
            items = newItems,
            nextKey = if (existing != null) nextKey else nextKey + 1,
            query = "",
            suggestions = emptyList(),
            selectedFood = null,
            gramsText = "",
        )
    }

    fun removeItem(key: Long) = copy(items = items.filterNot { it.key == key })

    /**
     * 저장할 식사를 만든다. 입력 중인 음식이 올바르면 함께 넣는다.
     * 저장할 음식이 없으면 null.
     */
    fun toDraft(): MealDraft? {
        val finalItems = if (canAddItem) addPendingItem().items else items
        if (finalItems.isEmpty()) return null
        return MealDraft(LocalDateTime.of(date, time), mealType, photoUri, finalItems)
    }

    fun withAllFoods(foods: List<Food>) = copy(allFoods = foods)

    companion object {
        fun initial(now: LocalDateTime): MealInputUiState {
            val time = now.toLocalTime().withSecond(0).withNano(0)
            return MealInputUiState(date = now.toLocalDate(), time = time, mealType = MealType.suggestFor(time))
        }
    }
}
