package com.example.dietapp.ui.meals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.ui.components.NutritionFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DAY_HEADER_FORMATTER = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", Locale.KOREAN)
private val TIME_FORMATTER = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

@Composable
fun MealListRoute(
    viewModel: MealListViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()

    MealListScreen(
        state = state,
        onMealClick = viewModel::onSelectMeal,
        onDismissDetail = viewModel::onDismissDetail,
        modifier = modifier,
    )
}

@Composable
fun MealListScreen(
    state: MealListUiState,
    onMealClick: (String) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedMeal = state.selectedMeal
    // 상세 화면에서 기기 뒤로 가기를 누르면 메인 화면이 아니라 식사 목록으로 돌아간다.
    // (DietApp의 BackHandler보다 나중에 등록되어 먼저 처리된다)
    BackHandler(enabled = selectedMeal != null, onBack = onDismissDetail)
    if (selectedMeal != null) {
        MealDetailScreen(
            meal = selectedMeal,
            onBackClick = onDismissDetail,
            modifier = modifier,
        )
        return
    }

    Surface(
        modifier = modifier.fillMaxSize().testTag("meal_list_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.testTag("loading_indicator"))
                }
            }

            state.meals.isEmpty() -> {
                EmptyMealsView()
            }

            else -> {
                MealListContent(
                    groupedMeals = state.groupedMealsByDate,
                    onMealClick = onMealClick,
                )
            }
        }
    }
}

@Composable
private fun MealListContent(
    groupedMeals: List<Pair<LocalDate, List<MealRecord>>>,
    onMealClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        groupedMeals.forEach { (date, dayMeals) ->
            item(key = "header_$date") {
                DateGroupHeader(date = date, meals = dayMeals)
            }

            items(
                items = dayMeals,
                key = { it.id },
            ) { meal ->
                MealRecordCard(meal = meal, onClick = { onMealClick(meal.id) })
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun DateGroupHeader(date: LocalDate, meals: List<MealRecord>) {
    val totalDayKcal = meals.mapNotNull { it.totalKcal }.sum()
    val hasValidKcal = meals.any { it.totalKcal != null }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = date.format(DAY_HEADER_FORMATTER),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        val summaryText = if (hasValidKcal) {
            "${meals.size}끼 · ${NutritionFormat.kcal(totalDayKcal)}"
        } else {
            "${meals.size}끼 기록"
        }

        Text(
            text = summaryText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MealRecordCard(meal: MealRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("meal_card_${meal.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 식사 사진 (없거나 로드 실패 시 기본 이미지)
            MealPhoto(
                photoUri = meal.photoUri,
                modifier = Modifier.size(72.dp),
                shape = RoundedCornerShape(12.dp),
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = meal.mealType.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }

                    Text(
                        text = meal.eatenAt.format(TIME_FORMATTER),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(6.dp))

                // 음식 이름들 목록
                val foodNames = meal.items.joinToString(", ") { it.name }
                Text(
                    text = foodNames,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(4.dp))

                val kcalText = meal.totalKcal?.let { NutritionFormat.kcal(it) } ?: "정보 없음"
                Text(
                    text = kcalText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun EmptyMealsView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tab_meals),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "기록된 식사가 없습니다",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "'식사 입력' 탭에서 먹은 음식을 기록해보세요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
        )
    }
}
