package com.example.dietapp.domain.model

import com.example.dietapp.ui.input.MealDraft
import java.time.LocalDateTime
import java.util.UUID

/**
 * 한 개 음식/반찬 항목에 대한 영양 성분 기록.
 * 영양소 값이 null인 항목은 원본 DB나 입력값에 해당 영양 정보가 없는 경우('정보 없음')를 나타낸다.
 */
data class MealItemRecord(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val grams: Double,
    val basis: NutritionBasis = NutritionBasis.PER_100G,
    val kcalPerBasis: Double? = null,
    val carbsPerBasis: Double? = null,
    val proteinPerBasis: Double? = null,
    val fatPerBasis: Double? = null,
) {
    /**
     * 섭취량(g) 및 기준(basis)을 적용한 실제 계산 열량(kcal).
     * 100g당 기준이면 `100g당 값 × 섭취량(g) ÷ 100`.
     * 실제 섭취량 기준이면 저장된 값 그대로 사용.
     * 값이 null이면 '정보 없음'으로 처리(null 반환).
     */
    val calculatedKcal: Double? get() = computeNutrient(kcalPerBasis)

    /** 섭취량 및 기준을 적용한 실제 탄수화물(g) */
    val calculatedCarbs: Double? get() = computeNutrient(carbsPerBasis)

    /** 섭취량 및 기준을 적용한 실제 단백질(g) */
    val calculatedProtein: Double? get() = computeNutrient(proteinPerBasis)

    /** 섭취량 및 기준을 적용한 실제 지방(g) */
    val calculatedFat: Double? get() = computeNutrient(fatPerBasis)

    private fun computeNutrient(valuePerBasis: Double?): Double? {
        if (valuePerBasis == null) return null
        return when (basis) {
            NutritionBasis.PER_100G -> valuePerBasis * (grams / 100.0)
            NutritionBasis.ACTUAL_INTAKE -> valuePerBasis
        }
    }
}

/**
 * 저장된 한 끼 식사 기록.
 */
data class MealRecord(
    val id: String = UUID.randomUUID().toString(),
    val eatenAt: LocalDateTime,
    val mealType: MealType,
    val photoUri: String? = null,
    val items: List<MealItemRecord>,
) {
    /** 해당 식사 항목 중 값이 있는 열량(kcal)의 합계 */
    val totalKcal: Double? get() = sumNutrients { it.calculatedKcal }

    /** 해당 식사 항목 중 값이 있는 탄수화물(g)의 합계 */
    val totalCarbs: Double? get() = sumNutrients { it.calculatedCarbs }

    /** 해당 식사 항목 중 값이 있는 단백질(g)의 합계 */
    val totalProtein: Double? get() = sumNutrients { it.calculatedProtein }

    /** 해당 식사 항목 중 값이 있는 지방(g)의 합계 */
    val totalFat: Double? get() = sumNutrients { it.calculatedFat }

    private inline fun sumNutrients(selector: (MealItemRecord) -> Double?): Double? {
        val validValues = items.mapNotNull(selector)
        return if (validValues.isEmpty()) null else validValues.sum()
    }
}

/**
 * 입력 화면의 [MealDraft]를 [MealRecord]로 변환하는 확장 함수.
 */
fun MealDraft.toMealRecord(id: String = UUID.randomUUID().toString()): MealRecord = MealRecord(
    id = id,
    eatenAt = eatenAt,
    mealType = mealType,
    photoUri = photoUri,
    items = items.map { item ->
        MealItemRecord(
            id = UUID.randomUUID().toString(),
            name = item.food.displayName,
            grams = item.grams,
            basis = NutritionBasis.PER_100G,
            kcalPerBasis = item.food.kcal,
            carbsPerBasis = item.food.carbs,
            proteinPerBasis = item.food.protein,
            fatPerBasis = item.food.fat,
        )
    },
)
