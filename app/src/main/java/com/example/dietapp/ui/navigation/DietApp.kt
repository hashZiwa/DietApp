package com.example.dietapp.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.dietapp.ui.components.UnderDevelopmentScreen
import com.example.dietapp.ui.home.HomeFeature
import com.example.dietapp.ui.home.HomeScreen

/**
 * 메인 화면에 보이는 기능 카드 목록.
 * 팀원 화면이 완성되면 해당 카드의 inDevelopment를 false로 바꾼다.
 */
private val homeFeatures = listOf(
    HomeFeature(
        tab = AppTab.INPUT,
        title = "식사 입력",
        description = "먹은 음식과 섭취량을 기록하고 영양소를 바로 확인해요",
    ),
    HomeFeature(
        tab = AppTab.MEALS,
        title = "식사 목록",
        description = "기록한 식사를 사진과 함께 날짜별로 모아 봐요",
        inDevelopment = true,
    ),
    HomeFeature(
        tab = AppTab.ANALYSIS,
        title = "식사 분석",
        description = "최근 1달 칼로리와 끼니별 영양 균형을 분석해요",
        inDevelopment = true,
    ),
)

/**
 * 앱 최상위 화면: 하단 탭 + 탭별 화면.
 *
 * 각 기능 영역의 화면은 여기서 탭에 연결한다. 아직 없는 화면은 [UnderDevelopmentScreen]으로 비워 둔다.
 * 탭을 오가도 각 탭의 스크롤 위치나 입력 중인 값이 유지되도록 [rememberSaveableStateHolder]로 감싼다.
 *
 * @param mealInputContent 식사 입력 탭 내용. 받은 Modifier(탭 바 여백)를 그대로 적용해야 한다.
 */
@Composable
fun DietApp(
    mealInputContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.START) }
    val tabStateHolder = rememberSaveableStateHolder()

    // 시작 탭이 아닐 때 뒤로 가기를 누르면 앱을 닫지 않고 시작 탭으로 돌아간다.
    BackHandler(enabled = selectedTab != AppTab.START) { selectedTab = AppTab.START }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag(tab.testTag),
                    )
                }
            }
        },
    ) { innerPadding ->
        // 탭 바와 시스템 바 여백은 여기서 처리했으므로, 안쪽 화면이 같은 여백을 또 넣지 않게 소비 처리한다.
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        tabStateHolder.SaveableStateProvider(selectedTab.name) {
            when (selectedTab) {
                AppTab.HOME -> HomeScreen(
                    features = homeFeatures,
                    onFeatureClick = { selectedTab = it },
                    modifier = contentModifier,
                )

                AppTab.INPUT -> mealInputContent(contentModifier)

                // TODO(@miichakamil-hash): 식사 목록 화면이 완성되면 여기에 연결한다.
                AppTab.MEALS -> UnderDevelopmentScreen(
                    title = AppTab.MEALS.label,
                    iconRes = AppTab.MEALS.iconRes,
                    plannedFeatures = listOf(
                        "식사 사진과 날짜 목록",
                        "식사 상세 내용과 영양소·열량",
                        "날짜별 열량과 끼니 수 요약",
                    ),
                    modifier = contentModifier,
                )

                // TODO(@miichakamil-hash): 식사 분석 화면이 완성되면 여기에 연결한다.
                AppTab.ANALYSIS -> UnderDevelopmentScreen(
                    title = AppTab.ANALYSIS.label,
                    iconRes = AppTab.ANALYSIS.iconRes,
                    plannedFeatures = listOf(
                        "최근 1달 칼로리 총량",
                        "조식·중식·석식·간식별 영양소 분석",
                    ),
                    modifier = contentModifier,
                )
            }
        }
    }
}
