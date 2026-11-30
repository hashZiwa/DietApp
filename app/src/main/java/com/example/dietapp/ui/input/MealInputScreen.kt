package com.example.dietapp.ui.input

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dietapp.data.food.Food
import com.example.dietapp.data.food.Serving
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.ui.components.MacroInline
import com.example.dietapp.ui.components.NutritionFormat
import com.example.dietapp.ui.components.NutritionSummaryCard
import com.example.dietapp.ui.components.rememberUriImage
import com.example.dietapp.ui.theme.DietAppTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 입력 화면에서 일어나는 사용자 동작. 테스트와 Preview에서는 필요한 것만 넘기면 된다. */
data class MealInputActions(
    val onDateChange: (LocalDate) -> Unit = {},
    val onTimeChange: (LocalTime) -> Unit = {},
    val onMealTypeChange: (MealType) -> Unit = {},
    val onPhotoChange: (String?) -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onSelectFood: (Food) -> Unit = {},
    val onGramsChange: (String) -> Unit = {},
    val onAddItem: () -> Unit = {},
    val onRemoveItem: (Long) -> Unit = {},
    val onSave: () -> Unit = {},
)

/** 상태를 받아 그리기만 하는 식사 입력 화면. ViewModel 연결은 [MealInputRoute]가 한다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealInputScreen(
    state: MealInputUiState,
    actions: MealInputActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                // 하단 탭 이름과 같은 문구를 쓴다.
                title = { Text("식사 입력", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = actions.onSave,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                        .testTag("save_button"),
                ) { Text("저장", style = MaterialTheme.typography.titleMedium) }
            }
        },
    ) { innerPadding ->
        val focusManager = LocalFocusManager.current
        Column(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                // 빈 곳을 누르면 입력 칸 포커스를 풀어서 키보드와 검색 결과 팝업을 닫는다.
                .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WhenSection(state, actions)
            PhotoSection(state.photoUri, actions.onPhotoChange)
            FoodEntrySection(state, actions)
            // 위는 입력 카드, 아래는 입력 결과 카드. 두 묶음이 구분되도록 간격을 더 띄운다.
            Spacer(Modifier.height(INPUT_RESULT_GAP))
            AddedItemsSection(state, actions.onRemoveItem)
            NutritionSummaryCard(
                title = "이번 식사 영양 합계",
                nutrition = state.totalNutrition,
                testTagPrefix = "total",
            )
            Text(
                "영양 정보 출처: 식품의약품안전처 식품영양성분 데이터베이스 (2026-08-28 기준)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ---------- 1. 날짜·시간·끼니 ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WhenSection(state: MealInputUiState, actions: MealInputActions) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    SectionCard(title = "식사한 때") {
        FieldLabel("언제 먹었나요?")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = DATE_TIME_BUTTON_SHAPE,
                modifier = Modifier.weight(1.4f).testTag("date_button"),
            ) { Text(state.date.format(DATE_FORMAT)) }
            OutlinedButton(
                onClick = { showTimePicker = true },
                shape = DATE_TIME_BUTTON_SHAPE,
                modifier = Modifier.weight(1f).testTag("time_button"),
            ) { Text(state.time.format(TIME_FORMAT)) }
        }
        Spacer(Modifier.height(16.dp))
        // 끼니는 식사 시간에 맞춰 자동으로 골라지고, 사용자가 칩을 직접 누르면 그 뒤로는 바뀌지 않는다.
        // (MealInputUiState.withTime / withMealType)
        FieldLabel("끼니 종류는 무엇이었나요?")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MealType.entries.forEach { type ->
                FilterChip(
                    selected = state.mealType == type,
                    onClick = { actions.onMealTypeChange(type) },
                    label = { Text(type.label) },
                    shape = CircleShape,
                    modifier = Modifier.testTag("meal_type_${type.name}"),
                )
            }
        }
    }

    if (showDatePicker) {
        val today = LocalDate.now()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date.toUtcMillis(),
            selectableDates = object : SelectableDates {
                // 미래 날짜의 식사는 기록할 수 없다.
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= today.toUtcMillis()
                override fun isSelectableYear(year: Int) = year <= today.year
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { actions.onDateChange(it.toLocalDateFromUtc()) }
                    showDatePicker = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("취소") } },
        ) { DatePicker(state = pickerState) }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.time.hour,
            initialMinute = state.time.minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("식사 시간") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    actions.onTimeChange(LocalTime.of(pickerState.hour, pickerState.minute))
                    showTimePicker = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("취소") } },
        )
    }
}

// ---------- 2. 사진 ----------

@Composable
private fun PhotoSection(photoUri: String?, onPhotoChange: (String?) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPhotoChange(uri.toString())
    }
    val pickPhoto = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val image = rememberUriImage(photoUri)

    SectionCard(title = "음식 사진") {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = pickPhoto)
                .testTag("photo_box"),
            contentAlignment = Alignment.Center,
        ) {
            if (image != null) {
                Image(image, contentDescription = "선택한 음식 사진", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(
                    if (photoUri == null) "눌러서 사진 선택" else "사진을 불러오는 중…",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (photoUri != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = pickPhoto) { Text("변경") }
                TextButton(onClick = { onPhotoChange(null) }) { Text("삭제") }
            }
        }
    }
}

// ---------- 3~5. 음식 이름, 섭취량, 미리보기 ----------

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FoodEntrySection(state: MealInputUiState, actions: MealInputActions) {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    // 음식을 고르거나, 섭취량 제안 칩·추가 버튼을 누르면 입력이 끝난 것이므로 포커스를 풀어 키보드를 닫는다.
    val hideKeyboard = { focusManager.clearFocus() }

    // 검색 결과와 추정치는 카드 안이 아니라 입력 칸 아래에 떠 있는 팝업으로 보여준다. (FloatingPanels.kt)
    // 팝업 너비를 입력 칸에 맞추기 위해 크기를 잰다.
    var searchFieldSize by remember { mutableStateOf(IntSize.Zero) }
    var gramsRowSize by remember { mutableStateOf(IntSize.Zero) }
    var searchFocused by remember { mutableStateOf(false) }

    // 팝업은 화면 레이아웃 밖에 떠 있어서 키보드에 가려질 수 있다.
    // 그래서 "입력 칸 + 팝업이 뜰 자리"만큼을 키보드 위로 보이게 스크롤한다. 키보드가 올라오는 중에도 다시 맞춘다.
    val searchInView = remember { BringIntoViewRequester() }
    val gramsInView = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(density)
    val showSuggestions = searchFocused && state.suggestions.isNotEmpty()
    LaunchedEffect(showSuggestions, imeBottom) {
        if (showSuggestions) {
            val extra = with(density) { (POPUP_GAP + SUGGESTION_POPUP_MAX_HEIGHT).toPx() }
            searchInView.bringIntoView(
                Rect(0f, 0f, searchFieldSize.width.toFloat(), searchFieldSize.height + extra),
            )
        }
    }
    LaunchedEffect(state.selectedFood, state.pendingNutrition != null, imeBottom) {
        if (state.selectedFood != null) {
            val extra = with(density) { (POPUP_GAP + PREVIEW_POPUP_HEIGHT).toPx() }
            gramsInView.bringIntoView(
                Rect(0f, 0f, gramsRowSize.width.toFloat(), gramsRowSize.height + extra),
            )
        }
    }

    SectionCard(title = "음식 추가") {
        Box(Modifier.bringIntoViewRequester(searchInView)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = actions.onQueryChange,
                label = { Text("음식·반찬 이름") },
                placeholder = { Text("예: 김치찌개, ㄱㅊ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { searchFieldSize = it }
                    .onFocusChanged { searchFocused = it.isFocused }
                    .testTag("food_search"),
            )
            if (showSuggestions) {
                FoodSuggestionsPopup(
                    suggestions = state.suggestions,
                    width = with(density) { searchFieldSize.width.toDp() },
                    onSelectFood = { food ->
                        actions.onSelectFood(food)
                        hideKeyboard()
                    },
                )
            }
        }
        var showCatalog by rememberSaveable { mutableStateOf(false) }
        TextButton(
            onClick = { showCatalog = true },
            enabled = state.allFoods.isNotEmpty(),
            modifier = Modifier.align(Alignment.End).testTag("show_all_foods"),
        ) { Text("전체 음식 보기 (${state.allFoods.size}개)") }
        if (showCatalog) {
            FoodCatalogSheet(
                foodsByCategory = state.foodsByCategory,
                onSelectFood = actions.onSelectFood,
                onDismiss = { showCatalog = false },
            )
        }

        if (state.suggestions.isEmpty() && state.query.isNotBlank() && state.selectedFood == null) {
            Text(
                "DB에 없는 음식이에요. 다른 이름으로 검색해 보세요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        val selected = state.selectedFood
        if (selected != null) Column {
            Spacer(Modifier.height(12.dp))
            Text(
                "${selected.category} · 100g당 ${NutritionFormat.kcal(selected.kcal)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (selected.servings.isNotEmpty()) {
                ServingSuggestions(
                    servings = selected.servings,
                    currentGrams = state.pendingGrams,
                    onPick = {
                        actions.onGramsChange(state.toggleServing(it).gramsText)
                        hideKeyboard()
                    },
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .bringIntoViewRequester(gramsInView)
                    .onSizeChanged { gramsRowSize = it },
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    OutlinedTextField(
                        value = state.gramsText,
                        onValueChange = actions.onGramsChange,
                        label = { Text("섭취량") },
                        suffix = { Text("g") },
                        singleLine = true,
                        isError = state.gramsError != null,
                        supportingText = state.gramsError?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (state.canAddItem) actions.onAddItem()
                            hideKeyboard()
                        }),
                        modifier = Modifier.weight(1f).testTag("grams_input"),
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = {
                            actions.onAddItem()
                            hideKeyboard()
                        },
                        enabled = state.canAddItem,
                        modifier = Modifier.padding(top = 8.dp).height(48.dp).testTag("add_item_button"),
                    ) { Text("추가") }
                }
                val pending = state.pendingNutrition
                val grams = state.pendingGrams
                if (pending != null && grams != null) {
                    PendingPreviewPopup(
                        food = selected,
                        grams = grams,
                        nutrition = pending,
                        width = with(density) { gramsRowSize.width.toDp() },
                    )
                }
            }
        }
    }
}

/**
 * 한 끼 섭취량 제안 칩. 누르면 섭취량 칸이 채워지고, 지금 입력한 양과 같은 칩은 선택 표시된다.
 * 선택된 칩을 다시 누르면 섭취량 칸이 비워진다.
 */
@Composable
private fun ServingSuggestions(
    servings: List<Serving>,
    currentGrams: Double?,
    onPick: (Serving) -> Unit,
) {
    Spacer(Modifier.height(8.dp))
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("serving_suggestions"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        servings.forEachIndexed { i, serving ->
            FilterChip(
                selected = currentGrams == serving.grams,
                onClick = { onPick(serving) },
                label = { Text("${serving.label} ${NutritionFormat.grams(serving.grams)}") },
                modifier = Modifier.testTag("serving_chip_$i"),
            )
        }
    }
}

@Composable
internal fun FoodSuggestionRow(
    food: Food,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCategory: Boolean = true,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(food.displayName, style = MaterialTheme.typography.bodyLarge)
            if (showCategory) {
                Text(food.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            "100g ${NutritionFormat.kcal(food.kcal)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AddedItemsSection(state: MealInputUiState, onRemoveItem: (Long) -> Unit) {
    ResultSectionCard(title = "추가한 음식", count = state.items.size) {
        if (state.items.isEmpty()) {
            Text(
                state.itemsError ?: "위에서 음식을 검색해 섭취량과 함께 추가하세요.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.itemsError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.items.forEachIndexed { i, item ->
            if (i > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Row(Modifier.fillMaxWidth().testTag("item_${item.food.id}"), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.food.displayName, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "${NutritionFormat.grams(item.grams)} · ${NutritionFormat.kcal(item.nutrition.kcal)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MacroInline(item.nutrition)
                }
                TextButton(onClick = { onRemoveItem(item.key) }) { Text("삭제") }
            }
        }
    }
}

// ---------- 공용 ----------

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            SectionHeader(title)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** 카드 제목. 왼쪽 강조 막대와 굵은 글씨로 카드 내용과 확실히 구분되게 한다. */
@Composable
private fun SectionHeader(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(4.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * 입력 결과 카드. 입력 카드([SectionCard])와 구분되도록 결과 쪽 색(secondary)으로 테두리와 제목을 칠하고,
 * 강조 막대 대신 개수 배지를 붙인다. 아래의 영양 합계 카드(secondaryContainer)와 같은 색 계열이다.
 */
@Composable
private fun ResultSectionCard(title: String, count: Int, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        "${count}개",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp).testTag("added_count"),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** 카드 안에서 입력 요소 위에 붙는 작은 질문 문구. */
@Composable
private fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
}

/** 날짜·시간 선택 버튼 모양. 끼니 칩(둥근 알약 모양)과 구분되도록 모서리를 덜 둥글게 한다. */
private val DATE_TIME_BUTTON_SHAPE = RoundedCornerShape(8.dp)

/** 입력 카드 묶음과 입력 결과 카드 묶음 사이의 추가 간격 (카드 사이 기본 간격 16dp에 더해짐). */
private val INPUT_RESULT_GAP = 16.dp

private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", Locale.KOREAN)
private val TIME_FORMAT = DateTimeFormatter.ofPattern("a h:mm", Locale.KOREAN)

/** DatePicker는 UTC 자정 기준 millis를 쓴다. */
private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toLocalDateFromUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun MealInputScreenPreview() {
    val rice = Food(1, "쌀밥", "밥", 166.0, 37.33, 3.36, 0.32, "", "")
    val stew = Food(34, "김치찌개_돼지고기", "찌개", 45.0, 1.04, 4.25, 2.71, "", "")
    val state = MealInputUiState.initial(LocalDateTime.of(2026, 11, 20, 12, 30))
        .selectFood(rice).withGramsText("210").addPendingItem()
        .selectFood(stew).withGramsText("300")
    DietAppTheme { MealInputScreen(state, MealInputActions()) }
}
