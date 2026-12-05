package com.sepmist.app.ui.screens.quotation

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.calculation.PricingCalculator
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.QuantitySelector
import com.sepmist.app.ui.components.SepMistBottomBar
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.ErrorRed
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.QuotationViewModel
import kotlinx.coroutines.launch

@Composable
fun CurrentBillScreen(
    viewModel: QuotationViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCatalogue: () -> Unit,
    onNavigateToPreview: (Long) -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val draftState by viewModel.activeDraft.collectAsState()
    val companySettings by viewModel.companySettings.collectAsState()

    var showClearDialog by remember { mutableStateOf(false) }
    var showClientDetails by remember { mutableStateOf(true) }
    var isInterstate by remember { mutableStateOf(false) }

    val draft = draftState?.quotation
    val items = draftState?.items ?: emptyList()

    // Editable client details state
    var clientName by remember(draft?.id) { mutableStateOf(draft?.clientName ?: "") }
    var clientCompany by remember(draft?.id) { mutableStateOf(draft?.clientCompany ?: "") }
    var clientPhone by remember(draft?.id) { mutableStateOf(draft?.clientPhone ?: "") }
    var clientEmail by remember(draft?.id) { mutableStateOf(draft?.clientEmail ?: "") }
    var siteAddress by remember(draft?.id) { mutableStateOf(draft?.siteAddress ?: "") }
    var notes by remember(draft?.id) { mutableStateOf(draft?.notes ?: "") }
    var terms by remember(draft?.id) { mutableStateOf(draft?.termsAndConditions?.ifBlank { companySettings.standardTerms } ?: companySettings.standardTerms) }
    var taxRate by remember(draft?.id) { mutableStateOf(draft?.taxRate ?: companySettings.defaultTaxRate) }

    val pricing = remember(items, taxRate, isInterstate) {
        PricingCalculator.calculateQuotation(items, taxRate, isInterstate)
    }

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = draft?.quotationNumber ?: "Current Bill",
                subtitle = "${items.size} Items • Active Quotation Draft",
                onBackClick = onNavigateBack,
                actions = {
                    if (items.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Bill", tint = Color.White)
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (items.isNotEmpty() && draft != null) {
                Surface(
                    color = SurfaceLight,
                    tonalElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Grand Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                            Text(
                                text = CurrencyFormatter.formatInr(pricing.grandTotal),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryNavy
                                )
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.saveDraftAndPreview(
                                        draft.id, clientName, clientCompany, clientEmail, clientPhone, siteAddress, notes, terms, taxRate
                                    ) { savedId ->
                                        onNavigateToPreview(savedId)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preview PDF")
                            }

                            Button(
                                onClick = {
                                    viewModel.finalizeQuotation(
                                        draft.id, clientName, clientCompany, clientEmail, clientPhone, siteAddress, notes, terms, taxRate
                                    ) { finalId ->
                                        onNavigateToPreview(finalId)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNavy,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Finalize", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF4F6F8)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = SecondarySlate.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Current Bill is Empty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Browse the product catalogue to add mist eliminators, vane packs, or random tower packing to this bill.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onNavigateToCatalogue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Browse Product Catalogue", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onNavigateToHistory) {
                        Text("View Past Quotations", color = AccentBlue)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF4F6F8)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Client Information Accordion
                item {
                    IndustrialCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showClientDetails = !showClientDetails },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Person, contentDescription = null, tint = PrimaryNavy)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Client & Site Information",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Icon(
                                    imageVector = if (showClientDetails) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = SecondaryText
                                )
                            }

                            AnimatedVisibility(visible = showClientDetails) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = clientCompany,
                                        onValueChange = { clientCompany = it },
                                        label = { Text("Company / Organization Name") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = clientName,
                                            onValueChange = { clientName = it },
                                            label = { Text("Contact Person") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = clientPhone,
                                            onValueChange = { clientPhone = it },
                                            label = { Text("Phone Number") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = clientEmail,
                                        onValueChange = { clientEmail = it },
                                        label = { Text("Client Email") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = siteAddress,
                                        onValueChange = { siteAddress = it },
                                        label = { Text("Site / Plant Delivery Address") },
                                        maxLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = notes,
                                        onValueChange = { notes = it },
                                        label = { Text("Technical Remarks / Sizing Notes") },
                                        maxLines = 3,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Item Header
                item {
                    Text(
                        text = "QUOTATION LINE ITEMS (${items.size})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SecondaryText,
                            letterSpacing = 1.sp
                        )
                    )
                }

                // Line items
                items(items, key = { it.id }) { item ->
                    QuotationItemRowCard(
                        item = item,
                        onQuantityChange = { newQty -> viewModel.updateItemQuantity(item.id, newQty) },
                        onDiscountChange = { newDisc -> viewModel.updateItemDiscount(item.id, newDisc) },
                        onRemove = { viewModel.removeItem(item.id) }
                    )
                }

                // Tax & Financial Calculation Card
                item {
                    FinancialCalculationCard(
                        pricing = pricing,
                        taxRate = taxRate,
                        isInterstate = isInterstate,
                        onTaxRateChange = { taxRate = it },
                        onInterstateToggle = { isInterstate = it }
                    )
                }
            }
        }
    }

    if (showClearDialog && draft != null) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Current Bill?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove all ${items.size} products from this quotation draft?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearDraft(draft.id)
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuotationItemRowCard(
    item: QuotationItemEntity,
    onQuantityChange: (Double) -> Unit,
    onDiscountChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    var isEditingDiscount by remember { mutableStateOf(false) }
    var discountInput by remember(item.discountAmount) {
        mutableStateOf(if (item.discountAmount > 0) item.discountAmount.toString() else "")
    }

    IndustrialCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productCodeSnapshot,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = item.productNameSnapshot,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )
                    Text(
                        text = "Variant: ${item.variantDescriptionSnapshot}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondarySlate)
                    )
                    Text(
                        text = "Material: ${item.materialSnapshot}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Remove",
                        tint = ErrorRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            // Quantity, Unit Price, Line Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantitySelector(
                    quantity = item.quantity,
                    unit = item.unitSnapshot,
                    onQuantityChange = onQuantityChange
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Rate: ${CurrencyFormatter.formatInr(item.unitPriceSnapshot)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                    if (item.discountAmount > 0) {
                        Text(
                            text = "Disc: - ${CurrencyFormatter.formatInr(item.discountAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatInr(item.lineTotal),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryNavy
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FinancialCalculationCard(
    pricing: com.sepmist.app.domain.model.PricingBreakdown,
    taxRate: Double,
    isInterstate: Boolean,
    onTaxRateChange: (Double) -> Unit,
    onInterstateToggle: (Boolean) -> Unit
) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Tax & Commercial Summary",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Interstate IGST switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isInterstate) "Inter-State Supply (IGST)" else "Intra-State Supply (CGST + SGST)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = if (isInterstate) "Applicable for dispatches outside Maharashtra" else "Standard split CGST (9%) + SGST (9%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
                Switch(
                    checked = isInterstate,
                    onCheckedChange = onInterstateToggle,
                    colors = SwitchDefaults.colors(checkedThumbColor = AccentBlue)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            // Financial line rows
            SummaryRow(label = "Gross Subtotal", value = CurrencyFormatter.formatInr(pricing.subtotal))

            if (pricing.discountTotal > java.math.BigDecimal.ZERO) {
                SummaryRow(
                    label = "Total Discount",
                    value = "- " + CurrencyFormatter.formatInr(pricing.discountTotal),
                    valueColor = SuccessGreen
                )
            }

            SummaryRow(
                label = "Taxable Value",
                value = CurrencyFormatter.formatInr(pricing.taxableValue),
                isBold = true
            )

            if (isInterstate) {
                SummaryRow(
                    label = "IGST (${pricing.taxRate}%)",
                    value = CurrencyFormatter.formatInr(pricing.igstAmount)
                )
            } else {
                val halfRate = pricing.taxRate.divide(java.math.BigDecimal(2), 2, java.math.RoundingMode.HALF_UP)
                SummaryRow(
                    label = "CGST ($halfRate%)",
                    value = CurrencyFormatter.formatInr(pricing.cgstAmount)
                )
                SummaryRow(
                    label = "SGST ($halfRate%)",
                    value = CurrencyFormatter.formatInr(pricing.sgstAmount)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderStroke, thickness = 1.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            SummaryRow(
                label = "Grand Total (INR)",
                value = CurrencyFormatter.formatInr(pricing.grandTotal),
                isBold = true,
                fontSize = 17.sp,
                valueColor = PrimaryNavy
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = pricing.grandTotalInWords,
                style = MaterialTheme.typography.labelSmall.copy(color = SecondarySlate),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    valueColor: Color = PrimaryText
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                fontSize = fontSize,
                color = if (isBold) PrimaryText else SecondaryText
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = fontSize,
                color = valueColor
            )
        )
    }
}
