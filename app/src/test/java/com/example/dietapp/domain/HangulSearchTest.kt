package com.example.dietapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HangulSearchTest {

    @Test
    fun `음절을 자모로 풀고 겹받침과 겹모음도 낱자로 푼다`() {
        assertEquals("ㄱㅣㅁㅂㅏㅂ", HangulSearch.decompose("김밥"))
        assertEquals("ㄷㅏㄹㄱ", HangulSearch.decompose("닭")) // ㄺ → ㄹㄱ
        assertEquals("ㄱㅗㅏ", HangulSearch.decompose("과")) // ㅘ → ㅗㅏ
        assertEquals("ㄹㄱ", HangulSearch.decompose("ㄺ")) // 키보드로 입력된 겹받침
    }

    @Test
    fun `초성만 모은다`() {
        assertEquals("ㄱㅂ", HangulSearch.choseong("김밥"))
        assertEquals("ㄱㅊㅉㄱ", HangulSearch.choseong("김치찌개"))
    }

    @Test
    fun `자음 하나나 입력 중인 글자로도 앞부분이 맞으면 찾는다`() {
        assertEquals(0, HangulSearch.matchRank("김밥", "ㄱ"))
        assertEquals(0, HangulSearch.matchRank("김밥", "기"))
        assertEquals(0, HangulSearch.matchRank("김밥", "김ㅂ"))
        assertEquals(0, HangulSearch.matchRank("김밥", "김바"))
        assertEquals(0, HangulSearch.matchRank("닭갈비", "달")) // 받침을 아직 덜 친 상태
    }

    @Test
    fun `초성만 입력해도 찾는다`() {
        assertEquals(0, HangulSearch.matchRank("김밥", "ㄱㅂ"))
        assertEquals(1, HangulSearch.matchRank("삼각김밥_참치마요네즈", "ㄱㅂ"))
    }

    @Test
    fun `이름 중간에 들어 있으면 1, 없으면 null이다`() {
        assertEquals(1, HangulSearch.matchRank("배추김치", "김치"))
        assertEquals(1, HangulSearch.matchRank("볶음밥_김치", "김"))
        assertNull(HangulSearch.matchRank("쌀밥", "김"))
        assertNull(HangulSearch.matchRank("쌀밥", "   "))
    }

    @Test
    fun `공백과 밑줄은 무시한다`() {
        assertEquals(0, HangulSearch.matchRank("김치찌개_돼지고기", "김치찌개 돼지"))
        assertEquals(0, HangulSearch.matchRank("볶음밥_김치", "볶음밥김치"))
    }
}
