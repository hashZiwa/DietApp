package com.example.dietapp.data.meal.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * 한 끼 식사 (DB 표 `meals`).
 * 식사 시각은 시간대 없이 입력한 그대로 보관하려고 "UTC 기준 초"로 바꿔 저장한다. (정렬하기 쉽게)
 * 끼니 종류는 enum 이름(예: "LUNCH")을 문자열로 저장한다.
 */
@Entity(tableName = "meals", indices = [Index("eatenAtEpochSecond")])
data class MealEntity(
    @PrimaryKey val id: String,
    val eatenAtEpochSecond: Long,
    val mealType: String,
    val photoUri: String?,
)

/** 식사에 들어간 음식 한 개 (DB 표 `meal_items`). 식사가 지워지면 함께 지워진다. */
@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mealId")],
)
data class MealItemEntity(
    @PrimaryKey val id: String,
    val mealId: String,
    /** 입력한 순서. 상세 화면에서 같은 순서로 보여 주려고 저장한다. */
    val position: Int,
    val name: String,
    val grams: Double,
    /** 영양 기준 enum 이름(예: "PER_100G") */
    val basis: String,
    val kcalPerBasis: Double?,
    val carbsPerBasis: Double?,
    val proteinPerBasis: Double?,
    val fatPerBasis: Double?,
)

/** 식사 한 끼와 그 음식 목록을 한 번에 읽어 오기 위한 묶음 */
data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val items: List<MealItemEntity>,
)
