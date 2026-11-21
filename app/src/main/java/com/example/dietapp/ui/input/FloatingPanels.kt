package com.example.dietapp.ui.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.dietapp.data.food.Food
import com.example.dietapp.domain.Nutrition
import com.example.dietapp.ui.components.MacroInline
import com.example.dietapp.ui.components.NutritionFormat

/** 검색 결과 팝업의 최대 높이. 결과가 많으면 이 안에서 스크롤된다. */
internal val SUGGESTION_POPUP_MAX_HEIGHT = 264.dp

/** 섭취량 추정치 팝업의 대략적인 높이. 키보드에 가리지 않도록 화면을 올릴 때 쓴다. */
internal val PREVIEW_POPUP_HEIGHT = 80.dp

/** 기준 요소(입력 칸) 바로 아래에 붙는 팝업 사이 간격. */
internal val POPUP_GAP = 6.dp

/**
 * 기준 요소 바로 아래에 떠 있는 팝업.
 * 카드 안에 자리를 차지하지 않고 다른 내용 위에 겹쳐 보인다.
 * 포커스를 가져가지 않으므로, 팝업이 떠 있어도 입력 칸의 키보드 입력은 계속된다.
 *
 * 바깥을 눌러도 닫지 않는다. 키보드를 누르는 것도 팝업 바깥 터치로 잡혀서, 글자를 칠 때마다 닫히기 때문이다.
 * 대신 팝업을 띄운 쪽이 상태(입력 칸 포커스 등)에 따라 보이고 숨긴다.
 */
@Composable
internal fun BelowAnchorPopup(content: @Composable () -> Unit) {
    val gapPx = with(LocalDensity.current) { POPUP_GAP.roundToPx() }
    val positionProvider = remember(gapPx) { BelowAnchorPositionProvider(gapPx) }
    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(focusable = false, dismissOnClickOutside = false),
        content = content,
    )
}

private class BelowAnchorPositionProvider(private val gapPx: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset(anchorBounds.left, anchorBounds.bottom + gapPx)
}

/** 팝업 공통 모양: 그림자가 있는 카드. */
@Composable
private fun FloatingCard(
    width: Dp,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.width(width),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) { content() }
}

/**
 * 음식 검색 결과 팝업.
 * 자모 검색은 자음 하나만 쳐도 결과가 많을 수 있어서, 높이를 [SUGGESTION_POPUP_MAX_HEIGHT]로 제한하고
 * [LazyColumn]으로 화면에 보이는 줄만 그린다.
 */
@Composable
internal fun FoodSuggestionsPopup(
    suggestions: List<Food>,
    width: Dp,
    onSelectFood: (Food) -> Unit,
) {
    BelowAnchorPopup {
        FloatingCard(width = width, modifier = Modifier.testTag("food_suggestions")) {
            Column {
                Text(
                    "검색 결과 ${suggestions.size}개",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 4.dp),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = SUGGESTION_POPUP_MAX_HEIGHT)
                        .testTag("food_suggestions_list"),
                ) {
                    itemsIndexed(suggestions, key = { _, food -> food.id }) { i, food ->
                        if (i > 0) HorizontalDivider()
                        FoodSuggestionRow(food, onClick = { onSelectFood(food) })
                    }
                }
            }
        }
    }
}

/** 섭취량을 입력하면 섭취량 칸 아래에 떠서 보이는 영양소 추정치. */
@Composable
internal fun PendingPreviewPopup(
    food: Food,
    grams: Double,
    nutrition: Nutrition,
    width: Dp,
) {
    BelowAnchorPopup {
        FloatingCard(
            width = width,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.testTag("pending_preview"),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    "${food.displayName} ${NutritionFormat.grams(grams)} → ${NutritionFormat.kcal(nutrition.kcal)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                MacroInline(nutrition, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
