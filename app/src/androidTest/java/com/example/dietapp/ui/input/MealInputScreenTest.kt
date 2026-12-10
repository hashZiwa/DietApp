package com.example.dietapp.ui.input

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.dietapp.data.food.Food
import com.example.dietapp.data.food.Serving
import com.example.dietapp.domain.HangulSearch
import com.example.dietapp.ui.theme.DietAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

/** 식사 입력 화면 UI 테스트. 실제 ViewModel 대신 상태 함수로 화면을 움직인다. */
@RunWith(AndroidJUnit4::class)
class MealInputScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val rice = Food(1, "쌀밥", "밥", 166.0, 37.33, 3.36, 0.32, "", "")

    /** 화면의 동작을 [MealInputUiState] 함수에 연결해서, 실제 앱처럼 입력에 반응하게 한다. */
    private fun setStatefulContent() {
        composeRule.setContent {
            var state by remember { mutableStateOf(MealInputUiState.initial(LocalDateTime.of(2026, 11, 20, 12, 30))) }
            DietAppTheme {
                MealInputScreen(
                    state = state,
                    actions = MealInputActions(
                        onQueryChange = { q ->
                            val matched = HangulSearch.matchRank(rice.name, q) != null
                            state = state.withQuery(q).withSuggestions(if (matched) listOf(rice) else emptyList())
                        },
                        onSelectFood = { state = state.selectFood(it) },
                        onGramsChange = { state = state.withGramsText(it) },
                        onAddItem = { state = state.addPendingItem() },
                    ),
                )
            }
        }
    }

    private fun waitUntilDisplayed(tag: String) {
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching { composeRule.onNodeWithTag(tag).assertIsDisplayed() }.isSuccess
        }
    }

    @Test
    fun 음식을_고르고_섭취량을_입력하면_영양소_미리보기가_보인다() {
        setStatefulContent()

        // 자음 하나만 입력해도 자모 검색으로 "쌀밥"이 떠 있는 검색 결과 팝업에 나온다.
        composeRule.onNodeWithTag("food_search").performTextInput("ㅆ")
        // 키보드가 올라와 있어도 검색 결과가 화면에 보여야 누를 수 있다. (키보드 애니메이션을 기다림)
        waitUntilDisplayed("food_suggestions")
        composeRule.onNodeWithText("쌀밥").performClick()
        composeRule.onNodeWithTag("add_item_button").assertIsNotEnabled()

        composeRule.onNodeWithTag("grams_input").performTextInput("210")

        // 166kcal/100g × 210g = 348.6 → 349 kcal. 추정치는 섭취량 칸 아래 떠 있는 팝업으로 보인다.
        waitUntilDisplayed("pending_preview")
        composeRule.onNodeWithText("349 kcal", substring = true).assertExists()
        composeRule.onNodeWithTag("add_item_button").assertIsEnabled()
    }

    @Test
    fun 전체_음식_보기에서_분류별로_음식을_고를_수_있다() {
        val soup = Food(21, "미역국_소고기", "국", 13.0, 0.82, 1.86, 0.26, "", "")
        composeRule.setContent {
            var state by remember {
                mutableStateOf(MealInputUiState.initial(LocalDateTime.of(2026, 11, 20, 12, 30)).withAllFoods(listOf(rice, soup)))
            }
            DietAppTheme {
                MealInputScreen(state, MealInputActions(onSelectFood = { state = state.selectFood(it) }))
            }
        }

        composeRule.onNodeWithTag("show_all_foods").performScrollTo().assertTextContains("2개", substring = true).performClick()
        composeRule.onNodeWithTag("food_catalog_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("밥 · 1개").assertIsDisplayed()

        // "국" 분류만 보면 밥 분류는 사라진다.
        composeRule.onNodeWithTag("catalog_category_국").performClick()
        composeRule.onNodeWithText("밥 · 1개").assertDoesNotExist()
        composeRule.onNodeWithTag("catalog_food_21").assertTextContains("미역국 (소고기)", substring = true).performClick()

        // 고르면 시트가 닫히고 섭취량을 입력할 수 있다.
        composeRule.waitUntil(3_000) {
            runCatching { composeRule.onNodeWithTag("food_catalog_sheet").assertDoesNotExist() }.isSuccess
        }
        composeRule.onNodeWithTag("food_search").assertTextContains("미역국 (소고기)")
        composeRule.onNodeWithTag("grams_input").assertExists()
    }

    @Test
    fun 전체_음식_보기_목록을_끝까지_스크롤해도_시트는_움직이지_않는다() {
        composeRule.setContent {
            val state = remember { MealInputUiState.initial(LocalDateTime.of(2026, 11, 20, 12, 30)).withAllFoods(listOf(rice)) }
            DietAppTheme { MealInputScreen(state, MealInputActions()) }
        }
        composeRule.onNodeWithTag("show_all_foods").performScrollTo().performClick()
        composeRule.waitForIdle()
        val listTop = composeRule.onNodeWithTag("food_catalog_list").getUnclippedBoundsInRoot().top

        // 목록 맨 위에서 아래로 세게 끌어내려도(위로 넘치는 스크롤) 시트가 닫히거나 내려가지 않는다.
        composeRule.onNodeWithTag("food_catalog_list").performTouchInput { swipeDown(durationMillis = 100) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("food_catalog_sheet").assertIsDisplayed()
        assertEquals(listTop, composeRule.onNodeWithTag("food_catalog_list").getUnclippedBoundsInRoot().top)
    }

    @Test
    fun 음식을_추가하면_목록과_합계에_반영된다() {
        setStatefulContent()

        composeRule.onNodeWithTag("food_search").performTextInput("쌀")
        waitUntilDisplayed("food_suggestions")
        composeRule.onNodeWithText("쌀밥").performClick()
        composeRule.onNodeWithTag("grams_input").performTextInput("200")
        composeRule.onNodeWithTag("add_item_button").performClick()

        composeRule.onNodeWithTag("item_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("added_count").performScrollTo().assertTextContains("1개")
        // 166 × 2 = 332 kcal
        composeRule.onNodeWithTag("total_kcal").performScrollTo().assertTextContains("332 kcal")
    }

    @Test
    fun 섭취량_제안을_누르면_채워지고_다시_누르면_비워진다() {
        val riceWithServings = rice.copy(
            servings = listOf(Serving("반 공기", 105.0), Serving("한 공기", 210.0)),
            servingNote = "추정: 밥 한 공기 210g",
        )
        composeRule.setContent {
            var state by remember {
                mutableStateOf(MealInputUiState.initial(LocalDateTime.of(2026, 11, 20, 12, 30)).selectFood(riceWithServings))
            }
            DietAppTheme {
                MealInputScreen(state, MealInputActions(onGramsChange = { state = state.withGramsText(it) }))
            }
        }

        // 칩 아래의 섭취량 칸까지 보이게 스크롤해서, 칩이 아래쪽 저장 버튼에 가리지 않게 한다.
        composeRule.onNodeWithTag("grams_input").performScrollTo()
        composeRule.onNodeWithTag("serving_chip_1").assertTextContains("한 공기 210g").performClick()

        composeRule.onNodeWithTag("grams_input").assertTextContains("210")
        composeRule.onNodeWithTag("serving_chip_1").assertIsSelected()
        composeRule.onNodeWithTag("serving_chip_0").assertIsNotSelected()
        // 166kcal/100g × 210g = 348.6 → 349 kcal
        composeRule.onNodeWithText("349 kcal", substring = true).assertExists()

        // 선택된 칩을 다시 누르면 선택이 풀리고 섭취량 칸이 비워진다.
        composeRule.onNodeWithTag("serving_chip_1").performClick().assertIsNotSelected()
        composeRule.onNodeWithTag("grams_input").assert(hasText("210", substring = true).not())
        composeRule.onNodeWithTag("pending_preview").assertDoesNotExist()
    }
}
