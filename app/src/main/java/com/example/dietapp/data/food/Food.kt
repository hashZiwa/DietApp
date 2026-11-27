package com.example.dietapp.data.food

/**
 * 음식 한 종류의 영양 정보. 모든 영양 값은 **100g당** 기준이다.
 *
 * 출처: 식품의약품안전처 식품영양성분 데이터베이스 (docs/data-source.md)
 */
data class Food(
    val id: Int,
    /** DB 원본 식품명. `_` 뒤는 세부 종류다. 예: `김치찌개_돼지고기` */
    val name: String,
    /** 앱 분류. 예: 밥, 국, 찌개, 면 */
    val category: String,
    val kcal: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double,
    /** 원본 DB의 식품코드 (출처 추적용) */
    val sourceCode: String,
    /** 원본 DB의 식품기원. 예: 가정식(분석 함량) */
    val sourceOrigin: String,
    /** 한 끼 섭취량 제안. 적은 양부터 순서대로. 예: 반 공기 105g, 한 공기 210g */
    val servings: List<Serving> = emptyList(),
    /** [servings]의 근거. 예: 식약처 DB 1인분 중량, 추정: 밥 한 공기 210g */
    val servingNote: String = "",
) {
    /**
     * 화면에 보여줄 이름. `_` 뒤의 세부 종류를 괄호로 묶는다.
     * - `김치찌개_돼지고기` → `김치찌개 (돼지고기)`
     * - `샌드위치_햄_달걀` → `샌드위치 (햄, 달걀)`
     * - `쌀밥` → `쌀밥`
     */
    val displayName: String
        get() {
            val parts = name.split('_')
            return if (parts.size == 1) name
            else "${parts.first()} (${parts.drop(1).joinToString(", ")})"
        }
}

/** 섭취량 제안 하나. 예: `Serving("한 공기", 210.0)` */
data class Serving(val label: String, val grams: Double)
