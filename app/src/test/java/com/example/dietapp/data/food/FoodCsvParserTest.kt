package com.example.dietapp.data.food

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodCsvParserTest {

    private val header = "id,name,category,kcal,carbs,protein,fat,source_code,source_origin"

    @Test
    fun `정상 행을 Food로 변환한다`() {
        val csv = """
            $header
            1,쌀밥,밥,166,37.33,3.36,0.32,D301-022000000-0001,외식(분석함량)
            34,김치찌개_돼지고기,찌개,45,1.04,4.25,2.71,D106-266100000-0001,가정식(분석 함량)
        """.trimIndent()

        val foods = FoodCsvParser.parse(csv)

        assertEquals(2, foods.size)
        assertEquals(
            Food(1, "쌀밥", "밥", 166.0, 37.33, 3.36, 0.32, "D301-022000000-0001", "외식(분석함량)"),
            foods[0],
        )
        assertEquals(34, foods[1].id)
        assertEquals(2.71, foods[1].fat, 0.0)
    }

    @Test
    fun `BOM과 CRLF 줄바꿈, 빈 줄이 있어도 읽는다`() {
        val csv = "﻿$header\r\n1,쌀밥,밥,166,37.33,3.36,0.32,D1,가정식\r\n\r\n"

        val foods = FoodCsvParser.parse(csv)

        assertEquals(1, foods.size)
        assertEquals("가정식", foods[0].sourceOrigin)
    }

    @Test
    fun `열 순서가 바뀌어도 헤더 이름으로 읽는다`() {
        val csv = """
            name,id,kcal,carbs,protein,fat,category,source_code,source_origin
            쌀밥,1,166,37.33,3.36,0.32,밥,D1,가정식
        """.trimIndent()

        val food = FoodCsvParser.parse(csv).single()

        assertEquals(1, food.id)
        assertEquals("쌀밥", food.name)
        assertEquals(166.0, food.kcal, 0.0)
    }

    @Test
    fun `큰따옴표로 감싼 칸의 쉼표는 값으로 취급한다`() {
        assertEquals(listOf("1", "밥, 반찬", "x\"y"), FoodCsvParser.splitLine("1,\"밥, 반찬\",\"x\"\"y\""))
    }

    @Test
    fun `영양 값이 숫자가 아니면 줄 번호와 함께 실패한다`() {
        val csv = "$header\n1,쌀밥,밥,많음,37.33,3.36,0.32,D1,가정식"

        val e = assertThrows(IllegalArgumentException::class.java) { FoodCsvParser.parse(csv) }

        assertTrue(e.message!!, e.message!!.startsWith("2행"))
        assertTrue(e.message!!, "kcal" in e.message!!)
    }

    @Test
    fun `영양 값이 음수이거나 비어 있으면 실패한다`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodCsvParser.parse("$header\n1,쌀밥,밥,166,-1,3.36,0.32,D1,가정식")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FoodCsvParser.parse("$header\n1,쌀밥,밥,166,,3.36,0.32,D1,가정식")
        }
    }

    @Test
    fun `열 개수가 맞지 않으면 실패한다`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodCsvParser.parse("$header\n1,쌀밥,밥,166")
        }
    }

    @Test
    fun `필수 열이 없거나 id가 중복되면 실패한다`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoodCsvParser.parse("id,name,kcal\n1,쌀밥,166")
        }
        assertThrows(IllegalArgumentException::class.java) {
            FoodCsvParser.parse(
                "$header\n1,쌀밥,밥,166,37,3,0.3,D1,가정식\n1,현미밥,밥,172,38,3,0.4,D2,가정식",
            )
        }
    }

    @Test
    fun `섭취량 제안 열을 읽고, 없으면 빈 목록이다`() {
        val foods = FoodCsvParser.parse(
            "$header,servings,serving_note\n" +
                "1,쌀밥,밥,166,37,3,0.3,D1,외식,반 공기:105|한 공기:210|곱빼기:300,추정\n" +
                "2,현미밥,밥,172,38,3,0.4,D2,가정식,,",
        )
        assertEquals(
            listOf(Serving("반 공기", 105.0), Serving("한 공기", 210.0), Serving("곱빼기", 300.0)),
            foods[0].servings,
        )
        assertEquals("추정", foods[0].servingNote)
        assertTrue(foods[1].servings.isEmpty())
        // 열 자체가 없는 예전 형식도 읽힌다.
        assertTrue(FoodCsvParser.parse("$header\n1,쌀밥,밥,166,37,3,0.3,D1,외식")[0].servings.isEmpty())
    }

    @Test
    fun `섭취량 제안 형식이 잘못되거나 순서가 뒤섞이면 실패한다`() {
        listOf("한 공기", "한 공기:0", ":210", "한 공기:abc", "많이:300|적게:100").forEach { bad ->
            assertThrows(bad, IllegalArgumentException::class.java) { FoodCsvParser.parseServings(bad, 2) }
        }
    }
}
