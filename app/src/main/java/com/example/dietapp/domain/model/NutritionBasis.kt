package com.example.dietapp.domain.model

/**
 * 영양성분 저장 기준.
 */
enum class NutritionBasis(val label: String) {
    /** 100g당 영양성분 기준. (실제 섭취 영양 = 100g당 값 × 섭취량(g) ÷ 100) */
    PER_100G("100g당 기준"),

    /** 이미 실제 섭취량 기준. (저장된 값 그대로 사용) */
    ACTUAL_INTAKE("실제 섭취량 기준"),
}
