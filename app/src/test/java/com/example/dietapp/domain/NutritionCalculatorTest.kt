package com.example.dietapp.domain

import com.example.dietapp.data.food.Food
import com.example.dietapp.domain.model.MealType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalTime

class NutritionCalculatorTest {

    private val rice = Food(1, "쌀밥", "밥", 166.0, 37.33, 3.36, 0.32, "", "")
    private val stew = Food(34, "김치찌개_돼지고기", "찌개", 45.0, 1.04, 4.25, 2.71, "", "")
    private val eps = 1e-9

    @Test
    fun `100g을 먹으면 DB의 100g당 값과 같다`() {
        assertEquals(Nutrition(166.0, 37.33, 3.36, 0.32), NutritionCalculator.forIntake(rice, 100.0))
    }

    @Test
    fun `섭취량에 비례해서 계산한다`() {
        val n = NutritionCalculator.forIntake(rice, 250.0)
        assertEquals(415.0, n.kcal, eps)
        assertEquals(93.325, n.carbs, eps)
        assertEquals(8.4, n.protein, eps)
        assertEquals(0.8, n.fat, eps)
    }

    @Test
    fun `여러 음식의 합계를 구한다`() {
        val total = NutritionCalculator.total(listOf(rice to 210.0, stew to 300.0))
        assertEquals(166.0 * 2.1 + 45.0 * 3, total.kcal, eps)
        assertEquals(37.33 * 2.1 + 1.04 * 3, total.carbs, eps)
        assertEquals(3.36 * 2.1 + 4.25 * 3, total.protein, eps)
        assertEquals(0.32 * 2.1 + 2.71 * 3, total.fat, eps)
        assertEquals(Nutrition.ZERO, NutritionCalculator.total(emptyList()))
    }

    @Test
    fun `섭취량이 0 이하이거나 상한을 넘으면 계산하지 않는다`() {
        assertThrows(IllegalArgumentException::class.java) { NutritionCalculator.forIntake(rice, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { NutritionCalculator.forIntake(rice, -10.0) }
        assertThrows(IllegalArgumentException::class.java) { NutritionCalculator.forIntake(rice, 5000.1) }
    }

    @Test
    fun `섭취량 입력 문자열을 해석한다`() {
        assertEquals(210.0, NutritionCalculator.parseGrams("210")!!, eps)
        assertEquals(1500.5, NutritionCalculator.parseGrams(" 1,500.5 g ")!!, eps)
        assertNull(NutritionCalculator.parseGrams(""))
        assertNull(NutritionCalculator.parseGrams("abc"))
        assertNull(NutritionCalculator.parseGrams("0"))
        assertNull(NutritionCalculator.parseGrams("6000"))
    }

    @Test
    fun `3대 영양소 열량 비율의 합은 1이다`() {
        val (c, p, f) = Nutrition(carbs = 10.0, protein = 10.0, fat = 10.0).macroEnergyRatio
        assertEquals(40.0 / 170, c, eps)
        assertEquals(40.0 / 170, p, eps)
        assertEquals(90.0 / 170, f, eps)
        assertEquals(Triple(0.0, 0.0, 0.0), Nutrition.ZERO.macroEnergyRatio)
    }

    @Test
    fun `식사 시각으로 끼니 종류를 추천한다 (경계값)`() {
        fun at(h: Int, m: Int) = MealType.suggestFor(LocalTime.of(h, m))
        assertEquals(MealType.SNACK, at(4, 59))
        assertEquals(MealType.BREAKFAST, at(5, 0))
        assertEquals(MealType.BREAKFAST, at(9, 59))
        assertEquals(MealType.LUNCH, at(10, 0))
        assertEquals(MealType.LUNCH, at(14, 59))
        assertEquals(MealType.SNACK, at(15, 0))
        assertEquals(MealType.DINNER, at(17, 0))
        assertEquals(MealType.DINNER, at(20, 59))
        assertEquals(MealType.SNACK, at(21, 0))
    }
}
