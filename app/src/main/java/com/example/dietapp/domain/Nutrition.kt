package com.example.dietapp.domain

import com.example.dietapp.data.food.Food

/** 열량과 3대 영양소 섭취량. 계산 중에는 반올림하지 않고, 화면에 보여줄 때만 반올림한다. */
data class Nutrition(
    val kcal: Double = 0.0,
    val carbs: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0,
) {
    operator fun plus(other: Nutrition) = Nutrition(
        kcal = kcal + other.kcal,
        carbs = carbs + other.carbs,
        protein = protein + other.protein,
        fat = fat + other.fat,
    )

    /**
     * 탄수화물·단백질·지방이 각각 3대 영양소 열량(4·4·9 kcal/g)에서 차지하는 비율.
     * 세 값의 합은 1이고, 섭취량이 모두 0이면 모두 0이다.
     */
    val macroEnergyRatio: Triple<Double, Double, Double>
        get() {
            val c = carbs * 4; val p = protein * 4; val f = fat * 9
            val total = c + p + f
            return if (total <= 0.0) Triple(0.0, 0.0, 0.0) else Triple(c / total, p / total, f / total)
        }

    companion object {
        val ZERO = Nutrition()
    }
}

/** 음식 데이터(100g당)와 섭취량(g)으로 실제 섭취한 영양소를 계산한다. */
object NutritionCalculator {

    /** 한 번에 입력할 수 있는 최대 섭취량(g). 오타(예: 2000 대신 20000)를 막기 위한 상한이다. */
    const val MAX_GRAMS = 5000.0

    /** `100g당 영양소 × 섭취량(g) / 100` */
    fun forIntake(food: Food, grams: Double): Nutrition {
        require(grams > 0.0 && grams <= MAX_GRAMS) { "섭취량은 0g 초과 ${MAX_GRAMS.toInt()}g 이하여야 합니다: $grams" }
        val ratio = grams / 100.0
        return Nutrition(
            kcal = food.kcal * ratio,
            carbs = food.carbs * ratio,
            protein = food.protein * ratio,
            fat = food.fat * ratio,
        )
    }

    /** 여러 음식(음식, 섭취량)의 합계 */
    fun total(intakes: List<Pair<Food, Double>>): Nutrition =
        intakes.fold(Nutrition.ZERO) { sum, (food, grams) -> sum + forIntake(food, grams) }

    /**
     * 사용자가 입력한 섭취량 문자열을 g 값으로 바꾼다. 쉼표·공백·끝의 "g"는 허용한다.
     * 숫자가 아니거나 범위(0 초과 [MAX_GRAMS] 이하)를 벗어나면 null.
     */
    fun parseGrams(text: String): Double? {
        val cleaned = text.trim().removeSuffix("g").removeSuffix("G").replace(",", "").trim()
        val value = cleaned.toDoubleOrNull() ?: return null
        return value.takeIf { it > 0.0 && it <= MAX_GRAMS }
    }
}
