package com.example.dietapp.domain

/**
 * 한글 자모 단위 검색.
 *
 * 음식 이름과 검색어를 모두 자모로 풀어서 비교하기 때문에, 글자를 다 치기 전에도 찾을 수 있다.
 * - "기", "김ㅂ", "김바" → "김밥" (입력 중인 글자도 맞춰 봄)
 * - "ㄱ" → "김밥" (자음 하나만 입력)
 * - "ㄱㅂ" → "김밥" (초성만 입력)
 *
 * 공백과 `_`는 무시한다. 결과 순서는 [matchRank]로 정한다.
 */
object HangulSearch {

    private const val SYLLABLE_START = 0xAC00
    private const val SYLLABLE_END = 0xD7A3
    private const val JUNG_COUNT = 21
    private const val JONG_COUNT = 28

    private val CHOSEONG = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ',
    )
    private val JUNGSEONG = arrayOf(
        "ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ", "ㅗ", "ㅗㅏ", "ㅗㅐ",
        "ㅗㅣ", "ㅛ", "ㅜ", "ㅜㅓ", "ㅜㅔ", "ㅜㅣ", "ㅠ", "ㅡ", "ㅡㅣ", "ㅣ",
    )
    private val JONGSEONG = arrayOf(
        "", "ㄱ", "ㄲ", "ㄱㅅ", "ㄴ", "ㄴㅈ", "ㄴㅎ", "ㄷ", "ㄹ", "ㄹㄱ",
        "ㄹㅁ", "ㄹㅂ", "ㄹㅅ", "ㄹㅌ", "ㄹㅍ", "ㄹㅎ", "ㅁ", "ㅂ", "ㅂㅅ", "ㅅ",
        "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ",
    )

    /** 키보드로 바로 입력되는 겹자모(ㅘ, ㄺ 등)를 낱자로 푼다. 자판 입력 도중의 상태와 맞추기 위함. */
    private val COMPOUND_JAMO = mapOf(
        'ㄳ' to "ㄱㅅ", 'ㄵ' to "ㄴㅈ", 'ㄶ' to "ㄴㅎ", 'ㄺ' to "ㄹㄱ", 'ㄻ' to "ㄹㅁ",
        'ㄼ' to "ㄹㅂ", 'ㄽ' to "ㄹㅅ", 'ㄾ' to "ㄹㅌ", 'ㄿ' to "ㄹㅍ", 'ㅀ' to "ㄹㅎ", 'ㅄ' to "ㅂㅅ",
        'ㅘ' to "ㅗㅏ", 'ㅙ' to "ㅗㅐ", 'ㅚ' to "ㅗㅣ", 'ㅝ' to "ㅜㅓ", 'ㅞ' to "ㅜㅔ", 'ㅟ' to "ㅜㅣ", 'ㅢ' to "ㅡㅣ",
    )

    /** 공백과 `_`를 지운다. */
    fun normalize(text: String): String = text.filterNot { it.isWhitespace() || it == '_' }

    /** 문자열을 자모로 푼다. 예: "김밥" → "ㄱㅣㅁㅂㅏㅂ". 한글이 아닌 글자는 소문자로 그대로 둔다. */
    fun decompose(text: String): String = buildString {
        for (c in text) {
            if (c.isSyllable()) {
                val index = c.code - SYLLABLE_START
                append(CHOSEONG[index / (JUNG_COUNT * JONG_COUNT)])
                append(JUNGSEONG[(index % (JUNG_COUNT * JONG_COUNT)) / JONG_COUNT])
                append(JONGSEONG[index % JONG_COUNT])
            } else {
                append(COMPOUND_JAMO[c] ?: c.lowercaseChar().toString())
            }
        }
    }

    /** 각 글자의 초성만 모은다. 예: "김밥" → "ㄱㅂ". 한글 음절이 아닌 글자는 그대로 둔다. */
    fun choseong(text: String): String = buildString {
        for (c in text) {
            if (c.isSyllable()) {
                append(CHOSEONG[(c.code - SYLLABLE_START) / (JUNG_COUNT * JONG_COUNT)])
            } else {
                append(c.lowercaseChar())
            }
        }
    }

    /**
     * [name]이 [query]와 얼마나 맞는지 돌려준다.
     * - 0: 이름이 검색어로 시작함 (자모 기준 또는 초성 기준)
     * - 1: 이름 중간에 검색어가 들어 있음
     * - null: 맞지 않음 (검색어가 비어 있어도 null)
     */
    fun matchRank(name: String, query: String): Int? {
        val q = normalize(query)
        if (q.isEmpty()) return null
        val n = normalize(name)

        val jamoIndex = decompose(n).indexOf(decompose(q))
        // 자음만 입력했다면 초성끼리도 비교한다. ("ㄱㅂ" → "김밥")
        val choseongIndex = if (q.all { it in CHOSEONG }) choseong(n).indexOf(q) else -1

        return when {
            jamoIndex == 0 || choseongIndex == 0 -> 0
            jamoIndex > 0 || choseongIndex > 0 -> 1
            else -> null
        }
    }

    private fun Char.isSyllable() = code in SYLLABLE_START..SYLLABLE_END
}
