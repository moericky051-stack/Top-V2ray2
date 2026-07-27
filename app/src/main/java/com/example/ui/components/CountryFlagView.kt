package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.VpnSurfaceVariant

@Composable
fun CountryFlagView(
    countryCode: String,
    size: Dp = 36.dp
) {
    val flagEmoji = getFlagEmoji(countryCode)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(VpnSurfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = flagEmoji,
            fontSize = (size.value * 0.55).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun getFlagEmoji(countryCode: String): String {
    val upper = countryCode.uppercase().trim()
    if (upper.length != 2) return "🌐"
    return when (upper) {
        "US" -> "🇺🇸"
        "SG" -> "🇸🇬"
        "JP" -> "🇯🇵"
        "DE" -> "🇩🇪"
        "FI" -> "🇫🇮"
        "GB" -> "🇬🇧"
        "KR" -> "🇰🇷"
        "HK" -> "🇭🇰"
        "CA" -> "🇨🇦"
        "NL" -> "🇳🇱"
        "FR" -> "🇫🇷"
        "AU" -> "🇦🇺"
        else -> "🌐"
    }
}
