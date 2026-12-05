package com.sepmist.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.PrimaryNavy

enum class IndustrialProductType(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val gradientStart: Color,
    val gradientEnd: Color
) {
    DEMISTER(
        title = "WIRE MESH DEMISTER",
        subtitle = "Liquid-Vapour Mist Eliminator Pad",
        icon = Icons.Filled.BlurOn,
        accentColor = Color(0xFF38BDF8), // Cyan / Sky
        gradientStart = Color(0xFF0F172A),
        gradientEnd = Color(0xFF1E293B)
    ),
    CHEVRON_VANE(
        title = "CHEVRON VANE PACK",
        subtitle = "Multi-Pass High Velocity Droplet Separator",
        icon = Icons.Filled.Waves,
        accentColor = Color(0xFF60A5FA), // Blue
        gradientStart = Color(0xFF111827),
        gradientEnd = Color(0xFF1F2937)
    ),
    RANDOM_PACKING(
        title = "TOWER RANDOM PACKING",
        subtitle = "Pall Ring / IMTP / Saddle Mass Transfer Media",
        icon = Icons.Filled.DonutLarge,
        accentColor = Color(0xFF34D399), // Emerald
        gradientStart = Color(0xFF064E3B).copy(alpha = 0.85f),
        gradientEnd = Color(0xFF0F172A)
    ),
    GENERIC_INDUSTRIAL(
        title = "PROCESS SEPARATOR",
        subtitle = "Engineered Separation Internals",
        icon = Icons.Filled.Layers,
        accentColor = Color(0xFF93C5FD),
        gradientStart = Color(0xFF1E293B),
        gradientEnd = Color(0xFF0F172A)
    )
}

fun resolveIndustrialType(code: String, categoryName: String): IndustrialProductType {
    val upperCode = code.uppercase()
    val upperCat = categoryName.uppercase()

    return when {
        upperCode.startsWith("DEM") || upperCat.contains("DEMISTER") || upperCat.contains("WIRE") ->
            IndustrialProductType.DEMISTER
        upperCode.startsWith("VANE") || upperCat.contains("VANE") || upperCat.contains("CHEVRON") ->
            IndustrialProductType.CHEVRON_VANE
        upperCode.startsWith("RP") || upperCat.contains("PACKING") || upperCat.contains("PALL") ||
                upperCat.contains("IMTP") || upperCat.contains("SADDLE") || upperCat.contains("TELLERETTE") ->
            IndustrialProductType.RANDOM_PACKING
        else -> IndustrialProductType.GENERIC_INDUSTRIAL
    }
}

@Composable
fun IndustrialProductPlaceholder(
    productCode: String,
    categoryName: String,
    baseUnit: String,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val type = resolveIndustrialType(productCode, categoryName)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(type.gradientStart, type.gradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(12.dp)
        ) {
            // Icon in glowing industrial ring
            Box(
                modifier = Modifier
                    .size(if (isLarge) 64.dp else 48.dp)
                    .clip(CircleShape)
                    .background(type.accentColor.copy(alpha = 0.15f))
                    .border(1.5.dp, type.accentColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = type.icon,
                    contentDescription = type.title,
                    tint = type.accentColor,
                    modifier = Modifier.size(if (isLarge) 36.dp else 28.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Technical Type Label
            Text(
                text = type.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontSize = if (isLarge) 11.sp else 9.5.sp
                )
            )

            // Subtitle
            Text(
                text = type.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF94A3B8),
                    fontSize = if (isLarge) 9.5.sp else 8.sp
                ),
                maxLines = 1
            )

            if (baseUnit.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Standard Unit: $baseUnit",
                        color = Color(0xFFCBD5E1),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

