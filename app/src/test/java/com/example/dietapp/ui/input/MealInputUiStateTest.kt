package com.example.dietapp.ui.input

import com.example.dietapp.data.food.Food
import com.example.dietapp.data.food.Serving
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.ui.components.NutritionFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class MealInputUiStateTest {

    private val rice = Food(1, "쌀밥", "밥", 166.0, 37.33, 3.36, 0.32, "", "")
    private val stew = Food(34, "김치찌개_돼지고기", "찌개", 45.0, 1.04, 4.25, 2.71, "", "")
    private val lunchTime = LocalDateTime.of(2026, 11, 20, 12, 30, 45)
    private val initial = MealInputUiState.initial(lunchTime)

    @Test
    fun `처음 상태는 현재 날짜·시각(초 제외)과 추천 끼니로 시작한다`() {
        assertEquals(lunchTime.toLocalDate(), initial.date)
        assertEquals(LocalTime.of(12, 30), initial.time)
        assertEquals(MealType.LUNCH, initial.mealType)
        assertFalse(initial.canSave)
    }

    @Test
    fun `끼니를 직접 고르기 전에는 시간에 따라 끼니가 바뀌고, 고른 뒤에는 유지된다`() {
        assertEquals(MealType.DINNER, initial.withTime(LocalTime.of(18, 0)).mealType)

        val chosen = initial.withMealType(MealType.SNACK).withTime(LocalTime.of(8, 0))
        assertEquals(MealType.SNACK, chosen.mealType)
    }

    @Test
    fun `음식을 고르고 섭취량을 입력하면 미리보기 영양소가 계산된다`() {
        val s = initial.selectFood(rice).withGramsText("210")

        assertEquals("쌀밥", s.query)
        assertTrue(s.canAddItem)
        assertEquals(348.6, s.pendingNutrition!!.kcal, 1e-9)
        assertNull(s.gramsError)
    }

    @Test
    fun `섭취량이 잘못되면 미리보기 없이 오류를 보여준다`() {
        val s = initial.selectFood(rice).withGramsText("0")
        assertNull(s.pendingNutrition)
        assertFalse(s.canAddItem)
        assertNotNull(s.gramsError)
    }

    @Test
    fun `검색어를 바꾸면 고른 음식이 해제된다`() {
        val s = initial.selectFood(rice).withQuery("쌀")
        assertNull(s.selectedFood)
        assertEquals("쌀", s.query)
    }

    @Test
    fun `음식을 추가하면 입력칸이 비고, 같은 음식은 섭취량이 합쳐진다`() {
        val s = initial
            .selectFood(rice).withGramsText("200").addPendingItem()
            .selectFood(stew).withGramsText("300").addPendingItem()
            .selectFood(rice).withGramsText("50").addPendingItem()

        assertEquals(listOf("쌀밥" to 250.0, "김치찌개_돼지고기" to 300.0), s.items.map { it.food.name to it.grams })
        assertEquals("", s.query)
        assertEquals("", s.gramsText)
        assertNull(s.selectedFood)
        assertEquals(166.0 * 2.5 + 45.0 * 3, s.totalNutrition.kcal, 1e-9)
    }

    @Test
    fun `추가한 음식을 삭제할 수 있다`() {
        val added = initial.selectFood(rice).withGramsText("200").addPendingItem()
            .selectFood(stew).withGramsText("300").addPendingItem()
        val s = added.removeItem(added.items.first().key)
        assertEquals(listOf("김치찌개_돼지고기"), s.items.map { it.food.name })
    }

    @Test
    fun `저장할 때 입력 중인 음식도 함께 넣고, 음식이 없으면 저장하지 않는다`() {
        assertNull(initial.toDraft())

        val draft = initial
            .selectFood(rice).withGramsText("200").addPendingItem()
            .selectFood(stew).withGramsText("300") // 추가 버튼을 누르지 않음
            .withPhoto("content://photo/1")
            .toDraft()!!

        assertEquals(LocalDateTime.of(2026, 11, 20, 12, 30), draft.eatenAt)
        assertEquals(MealType.LUNCH, draft.mealType)
        assertEquals("content://photo/1", draft.photoUri)
        assertEquals(2, draft.items.size)
        assertEquals(332.0 + 135.0, draft.totalNutrition.kcal, 1e-9)
    }

    @Test
    fun `전체 음식은 분류별로 묶이고, 분류는 처음 나온 순서, 음식은 id 순이다`() {
        val soup = Food(21, "미역국_소고기", "국", 13.0, 0.82, 1.86, 0.26, "", "")
        val brown = Food(2, "현미밥", "밥", 172.0, 38.9, 3.1, 0.47, "", "")
        val s = initial.withAllFoods(listOf(soup, rice, stew, brown))

        assertEquals(
            listOf("밥" to listOf(1, 2), "국" to listOf(21), "찌개" to listOf(34)),
            s.foodsByCategory.map { (category, foods) -> category to foods.map { it.id } },
        )
        assertTrue(initial.foodsByCategory.isEmpty())
    }

    @Test
    fun `섭취량 제안을 고르면 칸이 채워지고, 같은 제안을 다시 고르면 비워진다`() {
        val bowl = Serving("한 공기", 210.0)
        val s = initial.selectFood(rice).toggleServing(bowl)
        assertEquals("210", s.gramsText)
        assertEquals(348.6, s.pendingNutrition!!.kcal, 1e-9)
        assertEquals("52.5", initial.toggleServing(Serving("반", 52.5)).gramsText)

        // 같은 칩을 다시 누르면 선택 해제
        assertEquals("", s.toggleServing(bowl).gramsText)
        assertNull(s.toggleServing(bowl).pendingNutrition)
        // 다른 칩을 누르면 그 양으로 바뀜
        assertEquals("105", s.toggleServing(Serving("반 공기", 105.0)).gramsText)
    }

    @Test
    fun `영양 값은 표시할 때만 반올림한다`() {
        assertEquals("1,235 kcal", NutritionFormat.kcal(1234.6))
        assertEquals("12.3g", NutritionFormat.grams(12.345))
        assertEquals("12g", NutritionFormat.grams(12.0))
        assertEquals("0.8g", NutritionFormat.grams(0.8))
    }
}
