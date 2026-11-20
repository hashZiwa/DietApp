package com.example.dietapp.ui.navigation

import androidx.annotation.DrawableRes
import com.example.dietapp.R

/**
 * 하단 탭. 메인 화면([HOME]) 다음으로, 과제 가이드의 세 기능 영역에 하나씩 대응한다.
 *
 * - [HOME]: 메인 화면 — 각 기능으로 이동하는 카드 목록
 * - [INPUT]: 음식 입력하기 (@hashZiwa)
 * - [MEALS]: 식사 보여주기 — 목록, 상세, 날짜별 요약 (@miichakamil-hash)
 * - [ANALYSIS]: 식사 분석하기 — 최근 1달 칼로리, 끼니별 영양소 (@miichakamil-hash)
 */
enum class AppTab(
    val label: String,
    @param:DrawableRes val iconRes: Int,
    val testTag: String,
) {
    HOME(label = "홈", iconRes = R.drawable.ic_tab_home, testTag = "tab_home"),
    INPUT(label = "식사 입력", iconRes = R.drawable.ic_tab_input, testTag = "tab_input"),
    MEALS(label = "식사 목록", iconRes = R.drawable.ic_tab_meals, testTag = "tab_meals"),
    ANALYSIS(label = "식사 분석", iconRes = R.drawable.ic_tab_analysis, testTag = "tab_analysis"),
    ;

    companion object {
        /** 앱을 처음 열었을 때 보이는 탭. */
        val START = HOME
    }
}
