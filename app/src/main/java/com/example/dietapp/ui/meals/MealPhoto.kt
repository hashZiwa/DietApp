package com.example.dietapp.ui.meals

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.dietapp.R
import com.example.dietapp.ui.components.rememberUriImage

/**
 * 식사 사진 컴포넌트.
 * [photoUri]가 없거나 이미지 로딩에 실패한 경우 기본 아이콘(포크와 나이프) 플레이스홀더를 보여준다.
 */
@Composable
fun MealPhoto(
    photoUri: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = "식사 사진",
    shape: Shape = RoundedCornerShape(12.dp),
    backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
) {
    val bitmap = rememberUriImage(photoUri)

    Surface(
        modifier = modifier.clip(shape),
        shape = shape,
        color = backgroundColor,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            DefaultMealPhotoPlaceholder()
        }
    }
}

/** 사진을 불러올 수 없을 때 보여줄 기본 식사 플레이스홀더 */
@Composable
private fun DefaultMealPhotoPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_restaurant),
            contentDescription = "기본 식사 이미지",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(36.dp)
                .padding(4.dp),
        )
    }
}
