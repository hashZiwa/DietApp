package com.example.dietapp.ui.components

import java.util.Locale
import kotlin.math.roundToLong

/** 화면 표시용 숫자 형식. 계산 값은 그대로 두고 보여줄 때만 반올림한다. */
object NutritionFormat {
    /** 1234.6 → "1,235 kcal" */
    fun kcal(value: Double): String = String.format(Locale.KOREA, "%,d kcal", value.roundToLong())

    /** 12.345 → "12.3g", 12.0 → "12g" */
    fun grams(value: Double): String = "${number(value)}g"

    /** 소수점 첫째 자리까지, 불필요한 0은 뺀다. 12.0 → "12", 12.34 → "12.3" */
    fun number(value: Double): String {
        val rounded = Math.round(value * 10) / 10.0
        return if (rounded % 1.0 == 0.0) String.format(Locale.KOREA, "%,d", rounded.toLong())
        else String.format(Locale.KOREA, "%,.1f", rounded)
    }
}
