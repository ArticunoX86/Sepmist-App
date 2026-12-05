package com.sepmist.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

@Composable
fun PriceManagementScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val products by viewModel.allProducts.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Pricing Matrix Management",
                subtitle = "Manage Real-time Unit Rates",
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Informational Banner explaining Snapshot Pricing
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Historical Snapshot Protection Active",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = AccentBlue)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Price updates made here apply immediately to new quotes. Past finalized quotations are immutably preserved with their historical price snapshots.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1E3A8A)),
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            items(products) { prod ->
                ProductPriceCard(
                    product = prod,
                    onUpdateVariantPrice = { variantId, newPrice ->
                        viewModel.updateVariantPrice(variantId, newPrice)
                        scope.launch {
                            snackbarHostState.showSnackbar("Price updated for ${prod.product.name}")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ProductPriceCard(
    product: ProductWithDetails,
    onUpdateVariantPrice: (Long, Double) -> Unit
) {
    IndustrialCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = product.product.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy)
            )
            Text(
                text = "Code: ${product.product.productCode} • ${product.category?.name ?: "Separators"}",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (v in product.variants) {
                    VariantPriceRow(
                        variant = v.variant,
                        onUpdatePrice = { newPrice -> onUpdateVariantPrice(v.variant.id, newPrice) }
                    )
                }
            }
        }
    }
}

@Composable
fun VariantPriceRow(
    variant: com.sepmist.app.data.local.entity.ProductVariantEntity,
    onUpdatePrice: (Double) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var priceText by remember(variant.unitPrice) { mutableStateOf(variant.unitPrice.toLong().toString()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF8FAFC))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = variant.variantName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = PrimaryText)
            )
            Text(
                text = "Code: ${variant.variantCode} • Dim: ${variant.dimensions}",
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText
            )
        }

        if (isEditing) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(90.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(
                    onClick = {
                        val parsed = priceText.toDoubleOrNull()
                        if (parsed != null && parsed >= 0) {
                            onUpdatePrice(parsed)
                            isEditing = false
                        }
                    }
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Save", tint = SuccessGreen)
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.clickable { isEditing = true }
            ) {
                Text(
                    text = CurrencyFormatter.formatInr(variant.unitPrice),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy)
                )
                Text(
                    text = "Tap to edit",
                    style = MaterialTheme.typography.labelSmall.copy(color = AccentBlue)
                )
            }
        }
    }
}
