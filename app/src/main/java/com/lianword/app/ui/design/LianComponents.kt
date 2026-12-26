package com.lianword.app.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lianword.app.ui.theme.Forest
import com.lianword.app.ui.theme.Lime

/** Shared, visually editable primitives inspired by Onlook's component-first workflow. */
object LianSpacing {
    val screen: Dp = 20.dp
    val section: Dp = 20.dp
    val card: Dp = 20.dp
    val item: Dp = 12.dp
}

@Composable
fun LianEyebrow(text: String, modifier: Modifier = Modifier, onDark: Boolean = false) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = if (onDark) Color.White.copy(alpha = .5f) else Forest.copy(alpha = .5f),
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.6.sp
    )
}

@Composable
fun LianBrandMark(modifier: Modifier = Modifier, dark: Boolean = false, size: Dp = 48.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * .31f))
            .background(if (dark) Forest else Lime),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "联",
            color = if (dark) Lime else Forest,
            fontSize = size.value.times(.46f).sp,
            fontWeight = FontWeight.Black,
            style = MaterialTheme.typography.titleLarge
        )
    }
}
