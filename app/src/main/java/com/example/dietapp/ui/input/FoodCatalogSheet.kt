package com.example.dietapp.ui.input

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.example.dietapp.data.food.Food
import kotlinx.coroutines.launch

/**
 * 입력할 수 있는 전체 음식을 분류별로 보여주는 바텀 시트.
 * 위쪽 분류 칩으로 한 분류만 볼 수 있고, 음식을 누르면 [onSelectFood]를 부르고 닫힌다.
 * 목록 스크롤은 시트를 움직이지 않고, 시트는 핸들을 끌어내리거나 바깥을 눌러야 닫힌다.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FoodCatalogSheet(
    foodsByCategory: List<Pair<String, List<Food>>>,
    onSelectFood: (Food) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var category by rememberSaveable { mutableStateOf<String?>(null) } // null = 전체
    val shown = if (category == null) foodsByCategory else foodsByCategory.filter { it.first == category }
    val totalCount = foodsByCategory.sumOf { it.second.size }
    val listState = rememberLazyListState()
    LaunchedEffect(category) { listState.scrollToItem(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("food_catalog_sheet"),
    ) {
        // 분류마다 음식 수가 달라도 시트 높이가 바뀌지 않도록 화면의 60%로 고정하고, 목록은 그 안에서 스크롤한다.
        // 시트는 핸들을 끌어내리거나 시트 밖을 눌렀을 때만 닫히도록, 내용 영역의 드래그·스크롤이 시트로 넘어가지 않게 막는다.
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(CATALOG_HEIGHT_FRACTION)
                .nestedScroll(ConsumeRemainingScroll)
                .pointerInput(Unit) { detectVerticalDragGestures { change, _ -> change.consume() } },
        ) {
            Text(
                "입력할 수 있는 음식 ${totalCount}개",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Text(
                "음식을 누르면 선택돼요. 영양 정보는 100g 기준이에요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item {
                    FilterChip(selected = category == null, onClick = { category = null }, label = { Text("전체") })
                }
                items(foodsByCategory, key = { it.first }) { (name, foods) ->
                    FilterChip(
                        selected = category == name,
                        onClick = { category = name },
                        label = { Text("$name ${foods.size}") },
                        modifier = Modifier.testTag("catalog_category_$name"),
                    )
                }
            }
            HorizontalDivider()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f).navigationBarsPadding().testTag("food_catalog_list"),
            ) {
                shown.forEach { (name, foods) ->
                    stickyHeader(key = "header_$name") {
                        Text(
                            "$name · ${foods.size}개",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                    items(foods, key = { it.id }) { food ->
                        FoodSuggestionRow(
                            food = food,
                            onClick = {
                                onSelectFood(food)
                                scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                            },
                            modifier = Modifier.testTag("catalog_food_${food.id}"),
                            showCategory = false, // 분류 제목 아래에 있으므로 반복하지 않는다.
                        )
                    }
                }
            }
        }
    }
}

/** 전체 음식 보기 시트가 차지하는 화면 높이 비율 */
private const val CATALOG_HEIGHT_FRACTION = 0.6f

/** 목록이 끝까지 스크롤된 뒤 남은 스크롤·플링을 모두 소비해서, 바텀 시트가 따라 움직이지 않게 한다. */
private object ConsumeRemainingScroll : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = available
    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
}

