package com.example.dietapp.domain.model

import java.time.LocalTime

/** 끼니 종류. 식사 분석(최근 1달 종류별 영양소)의 기준이 된다. */
enum class MealType(val label: String) {
    BREAKFAST("조식"),
    LUNCH("중식"),
    DINNER("석식"),
    SNACK("간식/음료");

    companion object {
        /**
         * 식사 시각으로 끼니 종류 기본값을 추천한다. 사용자가 입력 화면에서 바꿀 수 있다.
         * - 05:00 ~ 09:59 조식
         * - 10:00 ~ 14:59 중식
         * - 17:00 ~ 20:59 석식
         * - 그 외 간식/음료
         */
        fun suggestFor(time: LocalTime): MealType = when (time.hour) {
            in 5..9 -> BREAKFAST
            in 10..14 -> LUNCH
            in 17..20 -> DINNER
            else -> SNACK
        }
    }
}
