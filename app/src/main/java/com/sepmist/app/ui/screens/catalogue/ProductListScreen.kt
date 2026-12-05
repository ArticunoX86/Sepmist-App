package com.sepmist.app.ui.screens.catalogue

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.sepmist.app.ui.components.IndustrialProductPlaceholder
import com.sepmist.app.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.FloatingCartBanner
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.CatalogueViewModel
import kotlinx.coroutines.launch
import java.io.File

enum class SortOption(val label: String) {
    NAME_ASC("Name: A to Z"),
    NAME_DESC("Name: Z to A"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

@Composable
fun ProductListScreen(
    viewModel: CatalogueViewModel,
    initialCategoryId: Long? = null,
    title: String? = null,
    onNavigateBack: () -> Unit,
    onProductSelected: (Long) -> Unit,
    onNavigateToCurrentBill: () -> Unit
) {
    val allProducts by viewModel.allProducts.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val allMaterials by viewModel.allMaterials.collectAsState()
    val draft by viewModel.activeDraft.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf(initialCategoryId) }
    var selectedMaterialId by remember { mutableStateOf<Long?>(null) }
    var sortOption by remember { mutableStateOf(SortOption.NAME_ASC) }
    var showSortMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Filter and Sort products
    val filteredProducts = allProducts.filter { item ->
        val matchesCategory = selectedCategoryId == null || selectedCategoryId == 0L || item.product.categoryId == selectedCategoryId
        val matchesMaterial = selectedMaterialId == null || item.variants.any { it.variant.materialId == selectedMaterialId } || item.product.defaultMaterialId == selectedMaterialId
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
                item.product.name.lowercase().contains(q) ||
                item.product.productCode.lowercase().contains(q) ||
                item.product.description.lowercase().contains(q) ||
                item.variants.any { it.variant.dimensions.lowercase().contains(q) } ||
                item.specifications.any { it.specKey.lowercase().contains(q) || it.specValue.lowercase().contains(q) }

        matchesCategory && matchesMaterial && matchesSearch
    }.let { list ->
        when (sortOption) {
            SortOption.NAME_ASC -> list.sortedBy { it.product.name }
            SortOption.NAME_DESC -> list.sortedByDescending { it.product.name }
            SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.variants.minOfOrNull { v -> v.variant.unitPrice } ?: 0.0 }
            SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.variants.maxOfOrNull { v -> v.variant.unitPrice } ?: 0.0 }
        }
    }

    val itemCount = draft?.items?.size ?: 0
    val grandTotal = draft?.quotation?.grandTotal ?: 0.0

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = title ?: "Industrial Catalogue",
                subtitle = "${filteredProducts.size} Products Available",
                onBackClick = onNavigateBack,
                actions = {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        sortOption = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (itemCount > 0) {
                FloatingCartBanner(
                    itemCount = itemCount,
                    grandTotal = grandTotal,
                    onClick = onNavigateToCurrentBill
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8))
        ) {
            // Search Input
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
                    placeholder = { Text("Filter products by code, specs, name...") },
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

            // Category Filter Pills
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterPill(
                        text = "All Categories",
                        isSelected = selectedCategoryId == null || selectedCategoryId == 0L,
                        onClick = { selectedCategoryId = null }
                    )
                }
                items(allCategories) { cat ->
                    FilterPill(
                        text = cat.name,
                        isSelected = selectedCategoryId == cat.id,
                        onClick = {
                            selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                        }
                    )
                }
            }

            // Material Filter Pills
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterPill(
                        text = "All Materials",
                        isSelected = selectedMaterialId == null,
                        onClick = { selectedMaterialId = null }
                    )
                }
                items(allMaterials) { mat ->
                    FilterPill(
                        text = mat.name,
                        isSelected = selectedMaterialId == mat.id,
                        onClick = {
                            selectedMaterialId = if (selectedMaterialId == mat.id) null else mat.id
                        }
                    )
                }
            }

            // Product Grid
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No matching industrial products",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Try clearing your filters or search keywords.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                searchQuery = ""
                                selectedCategoryId = null
                                selectedMaterialId = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 280.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts, key = { it.product.id }) { product ->
                        val inCartQuantity = draft?.items
                            ?.filter { it.productId == product.product.id }
                            ?.sumOf { it.quantity } ?: 0.0

                        ProductGridItem(
                            product = product,
                            inCartQuantity = inCartQuantity,
                            onViewDetails = { onProductSelected(product.product.id) },
                            onAddToQuote = {
                                val defaultVariant = product.variants.firstOrNull()
                                if (defaultVariant != null) {
                                    viewModel.addProductToQuote(product, defaultVariant, 1.0)
                                } else {
                                    onProductSelected(product.product.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PrimaryNavy else SurfaceLight
    val textColor = if (isSelected) Color.White else PrimaryText
    val borderColor = if (isSelected) PrimaryNavy else BorderStroke

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        )
    }
}

@Composable
fun ProductGridItem(
    product: ProductWithDetails,
    inCartQuantity: Double = 0.0,
    onViewDetails: () -> Unit,
    onAddToQuote: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isJustAdded by remember { mutableStateOf(false) }

    val primaryImage = product.primaryImage
    val imageFile = remember(primaryImage) {
        primaryImage?.localRelativePath?.let { File(context.filesDir, it) }
    }

    // Button feedback animations
    val buttonBgColor by animateColorAsState(
        targetValue = if (isJustAdded) SuccessGreen else PrimaryNavy,
        animationSpec = tween(durationMillis = 200),
        label = "btnBg"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (isJustAdded) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "btnScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Image Preview Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(0xFFE8EEF5)),
                contentAlignment = Alignment.Center
            ) {
                if (imageFile != null && imageFile.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageFile)
                            .crossfade(true)
                            .build(),
                        contentDescription = product.product.name,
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

                // Code Badge (Top Left)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PrimaryNavy.copy(alpha = 0.85f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = product.product.productCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // In-Cart Badge (Top Right)
                if (inCartQuantity > 0.0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SuccessGreen)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${inCartQuantity.toString().removeSuffix(".0")} in Bill",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }

            // Details Container
            Column(modifier = Modifier.padding(14.dp)) {
                // Category & Material line
                val matName = product.defaultMaterial?.name ?: product.variants.firstOrNull()?.material?.name ?: "Standard"
                Text(
                    text = "${product.category?.name ?: "Separators"} • $matName",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AccentBlue,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Product Name
                Text(
                    text = product.product.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Key Specifications snippet
                val keySpec = product.specifications.firstOrNull()
                if (keySpec != null) {
                    Text(
                        text = "${keySpec.specKey}: ${keySpec.specValue} ${keySpec.specUnit}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (product.variants.firstOrNull()?.variant?.dimensions?.isNotBlank() == true) {
                    Text(
                        text = "Dimensions: ${product.variants.first().variant.dimensions}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Price and Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Unit Rate",
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                        Text(
                            text = product.displayPriceRange,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNavy
                            )
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onViewDetails,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                onAddToQuote()
                                isJustAdded = true
                                coroutineScope.launch {
                                    delay(1400)
                                    isJustAdded = false
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonBgColor,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.graphicsLayer {
                                scaleX = buttonScale
                                scaleY = buttonScale
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            AnimatedContent(
                                targetState = isJustAdded,
                                transitionSpec = {
                                    fadeIn() + scaleIn() togetherWith fadeOut() + scaleOut()
                                },
                                label = "quoteBtnAnim"
                            ) { added ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (added) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (added) "Added!" else "Quote",
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
