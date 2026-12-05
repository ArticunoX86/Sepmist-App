package com.sepmist.app.ui.screens.catalogue

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.model.ProductVariantWithMaterial
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.FloatingCartBanner
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.IndustrialProductPlaceholder
import com.sepmist.app.ui.components.QuantitySelector
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.CatalogueViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ProductDetailScreen(
    viewModel: CatalogueViewModel,
    productId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToCurrentBill: () -> Unit
) {
    val productFlow = remember(productId) { viewModel.getProductDetails(productId) }
    val productState by productFlow.collectAsState()
    val draft by viewModel.activeDraft.collectAsState()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val product = productState
    var selectedVariant by remember(product?.product?.id) {
        mutableStateOf(product?.variants?.firstOrNull())
    }
    var quantity by remember { mutableStateOf(1.0) }
    var fullScreenImageFile by remember { mutableStateOf<File?>(null) }

    var isJustAdded by remember { mutableStateOf(false) }
    val buttonScale by animateFloatAsState(
        targetValue = if (isJustAdded) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "detailButtonScale"
    )
    val buttonBgColor by animateColorAsState(
        targetValue = if (isJustAdded) SuccessGreen else PrimaryNavy,
        label = "detailButtonBgColor"
    )

    val unitPrice = selectedVariant?.variant?.unitPrice ?: 0.0
    val lineTotal = unitPrice * quantity
    val uom = selectedVariant?.variant?.unitOfMeasure ?: product?.product?.baseUnit ?: "Piece"

    val itemCount = draft?.items?.size ?: 0
    val grandTotal = draft?.quotation?.grandTotal ?: 0.0

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = product?.product?.productCode ?: "Product Details",
                subtitle = product?.category?.name ?: "Industrial Separator",
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            if (product != null) {
                Column {
                    if (itemCount > 0) {
                        FloatingCartBanner(
                            itemCount = itemCount,
                            grandTotal = grandTotal,
                            onClick = onNavigateToCurrentBill
                        )
                    }
                    // Sticky Bottom Add-to-Bill Action Bar
                    Surface(
                        color = SurfaceLight,
                        tonalElevation = 8.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Line Total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                                Text(
                                    text = CurrencyFormatter.formatInr(lineTotal),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                )
                            }

                            Button(
                                onClick = {
                                    if (selectedVariant != null && !isJustAdded) {
                                        isJustAdded = true
                                        viewModel.addProductToQuote(product, selectedVariant!!, quantity) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Added ${product.product.name} to Quotation")
                                                delay(1800)
                                                isJustAdded = false
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonBgColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .height(46.dp)
                                    .scale(buttonScale)
                            ) {
                                if (isJustAdded) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("✓ Added to Quotation!", fontWeight = FontWeight.Bold, color = Color.White)
                                } else {
                                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add to Quotation", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryNavy)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF4F6F8)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // A. IMAGE GALLERY
            item {
                ProductGalleryCard(
                    product = product,
                    onImageClick = { file -> fullScreenImageFile = file }
                )
            }

            // B. PRODUCT INFORMATION
            item {
                ProductInfoCard(product = product)
            }

            // C. VARIANT SELECTOR
            if (product.variants.isNotEmpty()) {
                item {
                    VariantSelectorCard(
                        variants = product.variants,
                        selectedVariant = selectedVariant,
                        onVariantSelected = { selectedVariant = it }
                    )
                }
            }

            // D. QUANTITY & PRICING BUILDER
            item {
                QuantityPriceCard(
                    unitPrice = unitPrice,
                    uom = uom,
                    quantity = quantity,
                    lineTotal = lineTotal,
                    onQuantityChange = { quantity = it }
                )
            }

            // E. TECHNICAL SPECIFICATIONS TABLE
            if (product.specifications.isNotEmpty()) {
                item {
                    TechnicalSpecificationsCard(specs = product.specifications)
                }
            }

            // F. ACTIONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("Continue Browsing")
                    }

                    Button(
                        onClick = onNavigateToCurrentBill,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("View Current Bill")
                    }
                }
            }
        }
        }
    }

    // Full screen image preview dialog
    if (fullScreenImageFile != null) {
        Dialog(onDismissRequest = { fullScreenImageFile = null }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { fullScreenImageFile = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }

                AsyncImage(
                    model = ImageRequest.Builder(context).data(fullScreenImageFile).build(),
                    contentDescription = "Full Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun ProductGalleryCard(
    product: ProductWithDetails,
    onImageClick: (File) -> Unit
) {
    val context = LocalContext.current
    var selectedImageIndex by remember { mutableStateOf(0) }

    val images = product.images
    val currentImage = images.getOrNull(selectedImageIndex) ?: images.firstOrNull()
    val imageFile = remember(currentImage) {
        currentImage?.localRelativePath?.let { File(context.filesDir, it) }
    }

    IndustrialCard {
        Column {
            // Main Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(Color(0xFFE8EEF5)),
                contentAlignment = Alignment.Center
            ) {
                if (imageFile != null && imageFile.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageFile)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Product Image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onImageClick(imageFile) }
                    )

                    IconButton(
                        onClick = { onImageClick(imageFile) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.4f))
                    ) {
                        Icon(Icons.Filled.Fullscreen, contentDescription = "Full Screen", tint = Color.White)
                    }
                } else {
                    IndustrialProductPlaceholder(
                        productCode = product.product.productCode,
                        categoryName = product.category?.name ?: "",
                        baseUnit = product.product.baseUnit,
                        isLarge = true
                    )
                }
            }

            // Thumbnail strip if multiple images
            if (images.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(images.indices.toList()) { idx ->
                        val thumbFile = File(context.filesDir, images[idx].localRelativePath)
                        val isSelected = idx == selectedImageIndex
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(
                                    2.dp,
                                    if (isSelected) AccentBlue else BorderStroke,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { selectedImageIndex = idx }
                        ) {
                            if (thumbFile.exists()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context).data(thumbFile).build(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductInfoCard(product: ProductWithDetails) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(AccentBlue.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = product.product.productCode,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Text(
                    text = product.category?.name ?: "Category",
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.product.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNavy
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            val defaultMat = product.defaultMaterial?.name ?: product.variants.firstOrNull()?.material?.name ?: "Metallic"
            Text(
                text = "Primary Material: $defaultMat",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SecondarySlate
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Product Overview",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = product.product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryText,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun VariantSelectorCard(
    variants: List<ProductVariantWithMaterial>,
    selectedVariant: ProductVariantWithMaterial?,
    onVariantSelected: (ProductVariantWithMaterial) -> Unit
) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Select Engineered Variant / Size",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (v in variants) {
                    val isSelected = v.variant.id == selectedVariant?.variant?.id
                    val borderColor = if (isSelected) AccentBlue else BorderStroke
                    val bgColor = if (isSelected) AccentBlue.copy(alpha = 0.05f) else Color.White

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgColor)
                            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
                            .clickable { onVariantSelected(v) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = v.variant.variantName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PrimaryNavy else PrimaryText
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val matText = v.material?.name ?: "Standard Material"
                                val dimText = if (v.variant.dimensions.isNotBlank()) " • Dim: ${v.variant.dimensions}" else ""
                                Text(
                                    text = "$matText$dimText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatInr(v.variant.unitPrice),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                )
                                Text(
                                    text = "per ${v.variant.unitOfMeasure}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuantityPriceCard(
    unitPrice: Double,
    uom: String,
    quantity: Double,
    lineTotal: Double,
    onQuantityChange: (Double) -> Unit
) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Order Quantity & Estimate",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Quantity ($uom)", style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
                    Spacer(modifier = Modifier.height(4.dp))
                    QuantitySelector(
                        quantity = quantity,
                        unit = uom,
                        onQuantityChange = onQuantityChange
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Unit Rate", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    Text(
                        text = CurrencyFormatter.formatInr(unitPrice),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Estimated Line Total", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                    Text(
                        text = CurrencyFormatter.formatInr(lineTotal),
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
fun TechnicalSpecificationsCard(specs: List<com.sepmist.app.data.local.entity.ProductSpecificationEntity>) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Technical Specifications",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
            ) {
                specs.forEachIndexed { index, spec ->
                    val bg = if (index % 2 == 0) Color(0xFFF8FAFC) else Color.White
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = spec.specKey,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = SecondarySlate
                            )
                        )
                        val unitStr = if (spec.specUnit.isNotBlank()) " ${spec.specUnit}" else ""
                        Text(
                            text = "${spec.specValue}$unitStr",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        )
                    }
                    if (index < specs.size - 1) {
                        HorizontalDivider(color = BorderSubtle)
                    }
                }
            }
        }
    }
}
