package com.example.dietapp.data.meal.db

import com.example.dietapp.domain.model.MealItemRecord
import com.example.dietapp.domain.model.MealRecord
import com.example.dietapp.domain.model.MealType
import com.example.dietapp.domain.model.NutritionBasis
import java.time.LocalDateTime
import java.time.ZoneOffset

/*
 * 화면에서 쓰는 MealRecord <-> DB에 저장하는 Entity 변환.
 * Android에 의존하지 않아 JVM 단위 테스트로 확인할 수 있다.
 */

/** 시간대 없이 입력한 시각을 그대로 초 단위 숫자로 바꾼다. (초 미만은 버림) */
internal fun LocalDateTime.toEpochSecondNaive(): Long = toEpochSecond(ZoneOffset.UTC)

internal fun localDateTimeOfEpochSecond(epochSecond: Long): LocalDateTime =
    LocalDateTime.ofEpochSecond(epochSecond, 0, ZoneOffset.UTC)

fun MealRecord.toEntity(): MealEntity = MealEntity(
    id = id,
    eatenAtEpochSecond = eatenAt.toEpochSecondNaive(),
    mealType = mealType.name,
    photoUri = photoUri,
)

fun MealRecord.toItemEntities(): List<MealItemEntity> = items.mapIndexed { index, item ->
    MealItemEntity(
        id = item.id,
        mealId = id,
        position = index,
        name = item.name,
        grams = item.grams,
        basis = item.basis.name,
        kcalPerBasis = item.kcalPerBasis,
        carbsPerBasis = item.carbsPerBasis,
        proteinPerBasis = item.proteinPerBasis,
        fatPerBasis = item.fatPerBasis,
    )
}

/**
 * DB에서 읽은 값을 MealRecord로 되돌린다.
 * 알 수 없는 끼니/기준 이름이 들어 있으면 각각 간식/음료, 100g당 기준으로 읽는다.
 */
fun MealWithItems.toRecord(): MealRecord = MealRecord(
    id = meal.id,
    eatenAt = localDateTimeOfEpochSecond(meal.eatenAtEpochSecond),
    mealType = MealType.entries.find { it.name == meal.mealType } ?: MealType.SNACK,
    photoUri = meal.photoUri,
    items = items.sortedBy { it.position }.map { item ->
        MealItemRecord(
            id = item.id,
            name = item.name,
            grams = item.grams,
            basis = NutritionBasis.entries.find { it.name == item.basis } ?: NutritionBasis.PER_100G,
            kcalPerBasis = item.kcalPerBasis,
            carbsPerBasis = item.carbsPerBasis,
            proteinPerBasis = item.proteinPerBasis,
            fatPerBasis = item.fatPerBasis,
        )
    },
)
