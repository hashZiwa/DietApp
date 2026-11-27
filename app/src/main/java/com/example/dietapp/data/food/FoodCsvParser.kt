package com.example.dietapp.data.food

import java.io.Reader

/**
 * `assets/foods.csv`를 [Food] 목록으로 바꾼다. Android에 의존하지 않아 단위 테스트할 수 있다.
 *
 * 파일 형식은 docs/data-source.md를 따른다.
 * 앱에 함께 배포되는 데이터라서, 잘못된 행이 있으면 건너뛰지 않고 줄 번호와 함께 예외를 던진다.
 */
object FoodCsvParser {

    val REQUIRED_COLUMNS = listOf(
        "id", "name", "category", "kcal", "carbs", "protein", "fat", "source_code", "source_origin",
    )

    /** 없어도 되는 열. 섭취량 제안(`라벨:g|라벨:g`)과 그 근거. */
    val OPTIONAL_COLUMNS = listOf("servings", "serving_note")

    fun parse(reader: Reader): List<Food> =
        reader.useLines { parse(it.toList()) }

    fun parse(text: String): List<Food> = parse(text.lines())

    private fun parse(lines: List<String>): List<Food> {
        // 빈 줄은 무시하되, 오류 메시지에는 원래 줄 번호(1부터)를 쓴다.
        val numbered = lines.withIndex()
            .map { (i, line) -> (i + 1) to line.removePrefix(BOM).trimEnd('\r') }
            .filter { (_, line) -> line.isNotBlank() }
        require(numbered.isNotEmpty()) { "CSV가 비어 있습니다." }

        val (headerLineNo, headerLine) = numbered.first()
        val header = splitLine(headerLine).map { it.trim() }
        val missing = REQUIRED_COLUMNS.filter { it !in header }
        require(missing.isEmpty()) { "${headerLineNo}행 헤더에 필요한 열이 없습니다: $missing" }
        val col = (REQUIRED_COLUMNS + OPTIONAL_COLUMNS).associateWith { header.indexOf(it) }.filterValues { it >= 0 }

        val foods = numbered.drop(1).map { (lineNo, line) ->
            val cells = splitLine(line)
            require(cells.size == header.size) {
                "${lineNo}행: 열 개수가 ${header.size}개여야 하는데 ${cells.size}개입니다."
            }
            fun text(name: String): String = cells[col.getValue(name)].trim().also {
                require(it.isNotEmpty()) { "${lineNo}행: '$name' 값이 비어 있습니다." }
            }
            fun number(name: String): Double {
                val value = text(name).toDoubleOrNull()
                require(value != null && value >= 0.0) {
                    "${lineNo}행: '$name' 값이 0 이상의 숫자가 아닙니다: ${cells[col.getValue(name)]}"
                }
                return value
            }
            fun optional(name: String): String = col[name]?.let { cells[it].trim() }.orEmpty()
            Food(
                id = text("id").toIntOrNull() ?: throw IllegalArgumentException("${lineNo}행: id가 정수가 아닙니다."),
                name = text("name"),
                category = text("category"),
                kcal = number("kcal"),
                carbs = number("carbs"),
                protein = number("protein"),
                fat = number("fat"),
                sourceCode = text("source_code"),
                sourceOrigin = text("source_origin"),
                servings = parseServings(optional("servings"), lineNo),
                servingNote = optional("serving_note"),
            )
        }

        val duplicateIds = foods.groupBy { it.id }.filterValues { it.size > 1 }.keys
        require(duplicateIds.isEmpty()) { "중복된 id가 있습니다: $duplicateIds" }
        return foods
    }

    /** `반 공기:105|한 공기:210` → [Serving] 목록. 빈 값이면 빈 목록. */
    internal fun parseServings(text: String, lineNo: Int = 0): List<Serving> {
        if (text.isBlank()) return emptyList()
        val servings = text.split('|').map { part ->
            val label = part.substringBeforeLast(':', "").trim()
            val grams = part.substringAfterLast(':').trim().toDoubleOrNull()
            require(label.isNotEmpty() && grams != null && grams > 0.0 && grams <= 5000.0) {
                "${lineNo}행: 섭취량 제안 형식이 잘못되었습니다: '$part' (예: 한 공기:210)"
            }
            Serving(label, grams)
        }
        require(servings.zipWithNext().all { (a, b) -> a.grams < b.grams }) {
            "${lineNo}행: 섭취량 제안은 적은 양부터 순서대로 적어야 합니다: $text"
        }
        return servings
    }

    /** 쉼표로 나누되, 큰따옴표로 감싼 칸 안의 쉼표와 `""`(따옴표 이스케이프)는 값으로 취급한다. */
    internal fun splitLine(line: String): List<String> {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    cells += current.toString(); current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        cells += current.toString()
        return cells
    }

    private const val BOM = "﻿"
}
