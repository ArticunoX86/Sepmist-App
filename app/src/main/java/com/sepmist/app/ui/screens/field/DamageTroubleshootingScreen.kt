package com.sepmist.app.ui.screens.field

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.data.local.entity.DamageRecordEntity
import com.sepmist.app.domain.model.DamageRecordWithDetails
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.ErrorRed
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.WarningAmber
import com.sepmist.app.ui.viewmodel.FieldViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DamageTroubleshootingScreen(
    viewModel: FieldViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCurrentBill: () -> Unit
) {
    val damageRecords by viewModel.damageRecords.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    var showNewRecordDialog by remember { mutableStateOf(false) }
    var selectedForDelete by remember { mutableStateOf<DamageRecordEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Damage & Troubleshooting",
                subtitle = "${damageRecords.size} Plant Issues Tracked",
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewRecordDialog = true },
                containerColor = PrimaryNavy,
                contentColor = Color.White
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = "Log Issue")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Failure / Issue", fontWeight = FontWeight.Bold)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (damageRecords.isEmpty()) {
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
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = SecondarySlate.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Failure Reports Logged",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Identify column flooding, wire mesh collapse, vane clogging, or acid corrosion and match replacement demisters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showNewRecordDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Log First Troubleshooting Case", color = Color.White, fontWeight = FontWeight.Bold)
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(damageRecords, key = { it.record.id }) { recordWithDetails ->
                    DamageRecordCard(
                        item = recordWithDetails,
                        onAddReplacementToBill = {
                            viewModel.addReplacementToDraft(recordWithDetails.record.id) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Replacement product added to Bill")
                                }
                                onNavigateToCurrentBill()
                            }
                        },
                        onDelete = { selectedForDelete = recordWithDetails.record }
                    )
                }
            }
        }
    }

    if (showNewRecordDialog) {
        NewDamageRecordDialog(
            products = allProducts,
            onDismiss = { showNewRecordDialog = false },
            onSave = { record ->
                viewModel.saveDamageRecord(record) {
                    showNewRecordDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Damage case logged successfully")
                    }
                }
            }
        )
    }

    if (selectedForDelete != null) {
        AlertDialog(
            onDismissRequest = { selectedForDelete = null },
            title = { Text("Delete Troubleshooting Record?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this failure record?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDamageRecord(selectedForDelete!!)
                        selectedForDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedForDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DamageRecordCard(
    item: DamageRecordWithDetails,
    onAddReplacementToBill: () -> Unit,
    onDelete: () -> Unit
) {
    val record = item.record

    IndustrialCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = record.clientOrSiteName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy
                            )
                        )
                    }
                    if (item.product != null) {
                        Text(
                            text = "Affected Unit: ${item.product.name} (${item.product.productCode})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = PrimaryText)
                        )
                    }
                    Text(
                        text = "Logged: " + SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(record.createdAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Issue Observed:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = SecondarySlate)
            )
            Text(
                text = record.issueDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryText
            )

            if (record.operatingEnvironment.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Environment: ${record.operatingEnvironment}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }

            if (record.rootCauseAnalysis.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Root Cause Analysis: ${record.rootCauseAnalysis}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = SecondarySlate
                )
            }

            // Recommended Replacement Section
            if (item.replacementProduct != null && item.replacementVariant != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "RECOMMENDED REPLACEMENT SOLUTION:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.replacementProduct.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryText)
                    )
                    Text(
                        text = "Variant: ${item.replacementVariant.variantName} • ₹ %,.0f".format(item.replacementVariant.unitPrice),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onAddReplacementToBill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Quotation", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewDamageRecordDialog(
    products: List<ProductWithDetails>,
    onDismiss: () -> Unit,
    onSave: (DamageRecordEntity) -> Unit
) {
    var clientOrSiteName by remember { mutableStateOf("") }
    var selectedProductId by remember { mutableStateOf<Long?>(null) }
    var operatingEnvironment by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }
    var rootCauseAnalysis by remember { mutableStateOf("") }
    var replacementProductId by remember { mutableStateOf<Long?>(null) }
    var replacementVariantId by remember { mutableStateOf<Long?>(null) }
    var resolutionNotes by remember { mutableStateOf("") }

    var expandedProdDropdown by remember { mutableStateOf(false) }
    var expandedRepDropdown by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val replacementProduct = products.firstOrNull { it.product.id == replacementProductId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Equipment Issue", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = clientOrSiteName,
                        onValueChange = { clientOrSiteName = it },
                        label = { Text("Plant / Site Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Select Affected Product Dropdown
                item {
                    ExposedDropdownMenuBox(
                        expanded = expandedProdDropdown,
                        onExpandedChange = { expandedProdDropdown = !expandedProdDropdown }
                    ) {
                        val currentName = products.firstOrNull { it.product.id == selectedProductId }?.product?.name ?: "Select Equipment Type"
                        OutlinedTextField(
                            value = currentName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Affected Equipment") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProdDropdown) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedProdDropdown,
                            onDismissRequest = { expandedProdDropdown = false }
                        ) {
                            products.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.product.productCode} - ${p.product.name}") },
                                    onClick = {
                                        selectedProductId = p.product.id
                                        expandedProdDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = issueDescription,
                        onValueChange = { issueDescription = it },
                        label = { Text("Observed Issue (Flooding, Collapse, Clog) *") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = operatingEnvironment,
                        onValueChange = { operatingEnvironment = it },
                        label = { Text("Process Conditions / Gas Media") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = rootCauseAnalysis,
                        onValueChange = { rootCauseAnalysis = it },
                        label = { Text("Root Cause Analysis (e.g. Acid attack, High vel.)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Select Recommended Replacement Product Dropdown
                item {
                    ExposedDropdownMenuBox(
                        expanded = expandedRepDropdown,
                        onExpandedChange = { expandedRepDropdown = !expandedRepDropdown }
                    ) {
                        val repName = replacementProduct?.product?.name ?: "Select Replacement Product"
                        OutlinedTextField(
                            value = repName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Recommended Replacement") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRepDropdown) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedRepDropdown,
                            onDismissRequest = { expandedRepDropdown = false }
                        ) {
                            products.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.product.productCode} - ${p.product.name}") },
                                    onClick = {
                                        replacementProductId = p.product.id
                                        replacementVariantId = p.variants.firstOrNull()?.variant?.id
                                        expandedRepDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    item {
                        Text(errorMsg!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (clientOrSiteName.isBlank() || issueDescription.isBlank()) {
                        errorMsg = "Please fill in Site Name and Issue Description."
                        return@Button
                    }
                    onSave(
                        DamageRecordEntity(
                            clientOrSiteName = clientOrSiteName.trim(),
                            productId = selectedProductId,
                            issueDescription = issueDescription.trim(),
                            operatingEnvironment = operatingEnvironment.trim(),
                            rootCauseAnalysis = rootCauseAnalysis.trim(),
                            recommendedReplacementProductId = replacementProductId,
                            recommendedReplacementVariantId = replacementVariantId,
                            resolutionNotes = resolutionNotes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                )
            ) {
                Text("Save Report", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
