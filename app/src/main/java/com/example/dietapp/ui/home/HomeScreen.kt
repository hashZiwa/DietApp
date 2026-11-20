package com.example.dietapp.ui.home

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.ui.navigation.AppTab
import com.example.dietapp.ui.theme.DietAppTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 메인 화면에 보이는 기능 카드 하나. */
data class HomeFeature(
    val tab: AppTab,
    val title: String,
    val description: String,
    /** 아직 구현되지 않은 기능이면 카드에 "개발 중" 표시를 붙인다. */
    val inDevelopment: Boolean = false,
)

/** 앱 첫 화면. 인사 문구와 함께 각 기능으로 이동하는 카드 목록을 보여준다. */
@Composable
fun HomeScreen(
    features: List<HomeFeature>,
    onFeatureClick: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val dateText = remember(today) {
        today.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("home_screen"),
    ) {
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "오늘은 무엇을 드셨나요?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "먹은 음식을 기록하고 영양 균형을 확인해 보세요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            features.forEachIndexed { index, feature ->
                val (container, content) = accentColors(index)
                FeatureCard(
                    feature = feature,
                    accentContainer = container,
                    accentContent = content,
                    onClick = { onFeatureClick(feature.tab) },
                )
            }
        }
    }
}

/** 카드마다 아이콘 배경색을 달리해서 기능이 한눈에 구분되게 한다. */
@Composable
private fun accentColors(index: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
}

@Composable
private fun FeatureCard(
    feature: HomeFeature,
    accentContainer: Color,
    accentContent: Color,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_card_${feature.tab.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeatureIcon(feature.tab.iconRes, accentContainer, accentContent)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = feature.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (feature.inDevelopment) {
                        Spacer(Modifier.width(8.dp))
                        InDevelopmentBadge()
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FeatureIcon(@DrawableRes iconRes: Int, container: Color, content: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        modifier = Modifier.size(52.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun InDevelopmentBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = "개발 중",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DietAppTheme {
        HomeScreen(
            features = listOf(
                HomeFeature(AppTab.INPUT, "식사 입력", "먹은 음식과 섭취량을 기록해요"),
                HomeFeature(AppTab.MEALS, "식사 목록", "기록한 식사를 날짜별로 봐요", inDevelopment = true),
                HomeFeature(AppTab.ANALYSIS, "식사 분석", "최근 1달 영양 균형을 분석해요", inDevelopment = true),
            ),
            onFeatureClick = {},
            today = LocalDate.of(2026, 11, 21),
        )
    }
}
