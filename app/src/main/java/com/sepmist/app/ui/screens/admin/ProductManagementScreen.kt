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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.IndustrialProductPlaceholder
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.screens.catalogue.FilterPill
import com.sepmist.app.ui.theme.AccentBlue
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
import com.sepmist.app.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ProductManagementScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (Long) -> Unit
) {
    val allProducts by viewModel.allProducts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showArchivedOnly by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<ProductWithDetails?>(null) }
    var deleteErrorMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filtered = allProducts.filter { p ->
        val statusMatches = if (showArchivedOnly) !p.product.activeStatus else p.product.activeStatus
        val q = searchQuery.trim().lowercase()
        val searchMatches = q.isEmpty() ||
                p.product.name.lowercase().contains(q) ||
                p.product.productCode.lowercase().contains(q) ||
                p.product.description.lowercase().contains(q)
        statusMatches && searchMatches
    }

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Product Management",
                subtitle = "${filtered.size} Items Shown",
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProduct,
                containerColor = PrimaryNavy,
                contentColor = Color.White
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Product")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Product", fontWeight = FontWeight.Bold)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8))
        ) {
            // Search Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search products by code or name...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SecondaryText) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = SecondaryText)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }

            // Status Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill(
                    text = "Active Catalogue",
                    isSelected = !showArchivedOnly,
                    onClick = { showArchivedOnly = false }
                )
                FilterPill(
                    text = "Archived Products",
                    isSelected = showArchivedOnly,
                    onClick = { showArchivedOnly = true }
                )
            }

            // Products List
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No products in this view", color = SecondaryText)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.product.id }) { item ->
                        AdminProductRowCard(
                            product = item,
                            onEdit = { onEditProduct(item.product.id) },
                            onArchive = { viewModel.archiveProduct(item.product.id) },
                            onUnarchive = { viewModel.unarchiveProduct(item.product.id) },
                            onDelete = { productToDelete = item }
                        )
                    }
                }
            }
        }
    }

    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                productToDelete = null
                deleteErrorMessage = null
            },
            title = { Text("Delete Product?", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Are you sure you want to permanently delete \"${productToDelete!!.product.name}\"?")
                    if (deleteErrorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(deleteErrorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(productToDelete!!.product.id) { result ->
                            result.onSuccess {
                                productToDelete = null
                                deleteErrorMessage = null
                                scope.launch { snackbarHostState.showSnackbar("Product deleted") }
                            }.onFailure { err ->
                                deleteErrorMessage = err.message
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    productToDelete = null
                    deleteErrorMessage = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AdminProductRowCard(
    product: ProductWithDetails,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val primaryImage = product.primaryImage
    val imageFile = remember(primaryImage) {
        primaryImage?.localRelativePath?.let { File(context.filesDir, it) }
    }

    IndustrialCard {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbnail
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8EEF5)),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageFile != null && imageFile.exists()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(imageFile).build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        IndustrialProductPlaceholder(
                            productCode = product.product.productCode,
                            categoryName = product.category?.name ?: "",
                            baseUnit = product.product.baseUnit,
                            isLarge = false
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = product.product.productCode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (product.product.activeStatus) SuccessGreenLight else ErrorRedLight)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (product.product.activeStatus) "Active" else "Archived",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (product.product.activeStatus) SuccessGreen else ErrorRed
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = product.product.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )

                    Text(
                        text = "${product.category?.name ?: "Cat"} • Rate: ${product.displayPriceRange}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(6.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (product.product.activeStatus) {
                    TextButton(onClick = onArchive) {
                        Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archive", fontSize = 12.sp, color = SecondarySlate)
                    }
                } else {
                    TextButton(onClick = onUnarchive) {
                        Icon(Icons.Filled.Unarchive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore", fontSize = 12.sp, color = SuccessGreen)
                    }
                }

                TextButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, color = AccentBlue)
                }

                TextButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", fontSize = 12.sp, color = ErrorRed)
                }
            }
        }
    }
}
