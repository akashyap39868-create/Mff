package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FoodNonVegRed
import com.example.ui.theme.FoodVegGreen

@Composable
fun VegBadge(isVeg: Boolean, size: Dp = 18.dp) {
    val borderColor = if (isVeg) FoodVegGreen else FoodNonVegRed

    Box(
        modifier = Modifier
            .size(size)
            .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(size / 2.2f),
            shape = CircleShape,
            color = borderColor
        ) {}
    }
}
