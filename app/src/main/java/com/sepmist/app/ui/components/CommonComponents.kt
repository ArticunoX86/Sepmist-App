package com.sepmist.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.model.ProductWithDetails
import androidx.compose.foundation.layout.RowScope
import kotlinx.coroutines.launch
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.AccentBlueLight
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.ErrorRed
import com.sepmist.app.ui.theme.ErrorRedLight
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SuccessGreenLight
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.theme.WarningAmber
import com.sepmist.app.ui.theme.WarningAmberLight
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SepMistTopAppBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFCAD5E2)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PrimaryNavy,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun SepMistBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    quoteItemCount: Int = 0
) {
    NavigationBar(
        containerColor = SurfaceLight,
        tonalElevation = 6.dp,
        modifier = Modifier.border(width = 0.5.dp, color = BorderStroke)
    ) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = { onNavigate("dashboard") },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Dashboard") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                unselectedIconColor = SecondaryText,
                unselectedTextColor = SecondaryText,
                indicatorColor = AccentBlue.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentRoute.startsWith("product") || currentRoute == "finished_products",
            onClick = { onNavigate("finished_products") },
            icon = { Icon(Icons.Outlined.Inventory2, contentDescription = "Catalogue") },
            label = { Text("Products") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                unselectedIconColor = SecondaryText,
                unselectedTextColor = SecondaryText,
                indicatorColor = AccentBlue.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "current_bill" || currentRoute.startsWith("quotation"),
            onClick = { onNavigate("current_bill") },
            icon = {
                val badgeScale by animateFloatAsState(
                    targetValue = if (quoteItemCount > 0) 1.0f else 0.5f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "badgeScale"
                )
                BadgedBox(badge = {
                    if (quoteItemCount > 0) {
                        Badge(
                            containerColor = AccentBlue,
                            modifier = Modifier.graphicsLayer {
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                        ) {
                            Text("$quoteItemCount", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = "Quotations")
                }
            },
            label = { Text("Current Bill") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                unselectedIconColor = SecondaryText,
                unselectedTextColor = SecondaryText,
                indicatorColor = AccentBlue.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected = currentRoute == "site_visit" || currentRoute == "damage_troubleshooting",
            onClick = { onNavigate("site_visit") },
            icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Field") },
            label = { Text("Site / Issues") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                unselectedIconColor = SecondaryText,
                unselectedTextColor = SecondaryText,
                indicatorColor = AccentBlue.copy(alpha = 0.12f)
            )
        )
    }
}

@Composable
fun IndustrialCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color = SurfaceLight,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.uppercase()) {
        "FINALIZED", "ACCEPTED" -> SuccessGreenLight to SuccessGreen
        "DRAFT" -> WarningAmberLight to WarningAmber
        "CANCELLED", "REJECTED" -> ErrorRedLight to ErrorRed
        else -> Color(0xFFEFF6FF) to AccentBlue
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        )
    }
}

@Composable
fun FloatingCartBanner(
    itemCount: Int,
    grandTotal: Double,
    onClick: () -> Unit
) {
    val iconScale by animateFloatAsState(
        targetValue = if (itemCount > 0) 1.0f else 0.8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "cartScale"
    )

    AnimatedVisibility(
        visible = itemCount > 0,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { onClick() },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                            .clip(CircleShape)
                            .background(AccentBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = "Bill",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        AnimatedContent(
                            targetState = itemCount,
                            transitionSpec = {
                                (slideInVertically { height -> height } + fadeIn()) togetherWith
                                        (slideOutVertically { height -> -height } + fadeOut())
                            },
                            label = "itemCountText"
                        ) { count ->
                            Text(
                                text = "$count ${if (count == 1) "item" else "items"} in Bill",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFD1D5DB)
                                )
                            )
                        }
                        AnimatedContent(
                            targetState = grandTotal,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "grandTotalText"
                        ) { total ->
                            Text(
                                text = CurrencyFormatter.formatInr(total),
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View Quotation",
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                            color = AccentBlueLight,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View",
                        tint = AccentBlueLight,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuantitySelector(
    quantity: Double,
    unit: String,
    onQuantityChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var textInput by remember(quantity) { mutableStateOf(quantity.toString().removeSuffix(".0")) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                val next = (quantity - 1.0).coerceAtLeast(1.0)
                onQuantityChange(next)
            },
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BorderSubtle)
        ) {
            Icon(Icons.Filled.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isEditing) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { input ->
                    textInput = input
                    val parsed = input.toDoubleOrNull()
                    if (parsed != null && parsed > 0) {
                        onQuantityChange(parsed)
                    }
                },
                modifier = Modifier.width(70.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center)
            )
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { isEditing = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${quantity.toString().removeSuffix(".0")} $unit",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = { onQuantityChange(quantity + 1.0) },
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PrimaryNavy)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Increase", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun PinAuthDialog(
    onDismiss: () -> Unit,
    onPinVerified: () -> Unit,
    verifyPin: suspend (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isChecking by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = "Security", tint = PrimaryNavy)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Administrator Access", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    "Please enter your 4-digit Administrator PIN to proceed. (Default PIN: 1234)",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 8) {
                            pin = it
                            errorMessage = null
                        }
                    },
                    label = { Text("PIN Code") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage!!,
                        color = ErrorRed,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin.isBlank()) {
                        errorMessage = "Please enter PIN"
                        return@Button
                    }
                    isChecking = true
                    scope.launch {
                        val valid = verifyPin(pin)
                        isChecking = false
                        if (valid) {
                            onPinVerified()
                        } else {
                            errorMessage = "Incorrect PIN code. Try default 1234."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Unlock", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PrimaryNavy, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
