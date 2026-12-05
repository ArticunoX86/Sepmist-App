package com.sepmist.app.ui.screens.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.ui.components.FloatingCartBanner
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.IndustrialProductPlaceholder
import com.sepmist.app.ui.components.PinAuthDialog
import com.sepmist.app.ui.components.SepMistBottomBar
import com.sepmist.app.ui.components.StatusBadge
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryNavyLight
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.DashboardViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToFinishedProducts: () -> Unit,
    onNavigateToDamageTroubleshooting: () -> Unit,
    onNavigateToSiteVisit: () -> Unit,
    onNavigateToCurrentBill: () -> Unit,
    onNavigateToProductDetails: (Long) -> Unit,
    onNavigateToQuotationPreview: (Long) -> Unit,
    onNavigateToQuotationHistory: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val settings by viewModel.companySettings.collectAsState()
    val draft by viewModel.activeDraft.collectAsState()
    val recentQuotes by viewModel.recentQuotations.collectAsState()
    val featuredProducts by viewModel.featuredProducts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }

    val itemCount = draft?.items?.size ?: 0
    val grandTotal = draft?.quotation?.grandTotal ?: 0.0

    Scaffold(
        bottomBar = {
            SepMistBottomBar(
                currentRoute = "dashboard",
                onNavigate = { route ->
                    when (route) {
                        "finished_products" -> onNavigateToFinishedProducts()
                        "current_bill" -> onNavigateToCurrentBill()
                        "site_visit" -> onNavigateToSiteVisit()
                    }
                },
                quoteItemCount = itemCount
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8)),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header: Company Logo & Admin Shortcut
            item {
                DashboardHeader(
                    companyName = settings.companyName,
                    tagLine = settings.tagLine,
                    onAdminClick = { showPinDialog = true }
                )
            }

            // Global Search Bar
            item {
                DashboardSearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChanged(it) }
                )
            }

            // Search Results (if query is active)
            if (searchQuery.isNotBlank()) {
                val results = featuredProducts.filter { p ->
                    val q = searchQuery.lowercase()
                    p.product.name.lowercase().contains(q) ||
                    p.product.productCode.lowercase().contains(q) ||
                    p.variants.any { it.variant.dimensions.lowercase().contains(q) } ||
                    p.specifications.any { it.specKey.lowercase().contains(q) || it.specValue.lowercase().contains(q) }
                }
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "Search Results (${results.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                if (results.isEmpty()) {
                    item {
                        IndustrialCard(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            backgroundColor = SurfaceLight
                        ) {
                            Text(
                                text = "No industrial products found matching \"$searchQuery\"",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                    }
                } else {
                    items(results) { prod ->
                        SearchResultItem(
                            product = prod,
                            onClick = { onNavigateToProductDetails(prod.product.id) }
                        )
                    }
                }
            } else {
                // 3 Primary Workflows: Finished Products, Damage / Troubleshooting, Site Visit
                item {
                    Text(
                        text = "PRIMARY OPERATIONS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SecondaryText,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                    )
                }

                item {
                    PrimaryWorkflowCards(
                        onFinishedProductsClick = onNavigateToFinishedProducts,
                        onDamageClick = onNavigateToDamageTroubleshooting,
                        onSiteVisitClick = onNavigateToSiteVisit
                    )
                }

                // Current Bill Shortcut if has items
                if (itemCount > 0) {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            FloatingCartBanner(
                                itemCount = itemCount,
                                grandTotal = grandTotal,
                                onClick = onNavigateToCurrentBill
                            )
                        }
                    }
                }

                // Recent Quotations
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Quotations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onNavigateToQuotationHistory) {
                            Text("View All", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (recentQuotes.isEmpty()) {
                    item {
                        IndustrialCard(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            backgroundColor = SurfaceLight
                        ) {
                            Text(
                                text = "No quotations prepared yet. Browse catalogue or create a site visit to prepare quotations.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText
                            )
                        }
                    }
                } else {
                    items(recentQuotes.take(3)) { quote ->
                        RecentQuotationCard(
                            quotation = quote,
                            onClick = { onNavigateToQuotationPreview(quote.id) }
                        )
                    }
                }

                // Catalogue Highlights
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Featured Separators & Packings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onNavigateToFinishedProducts) {
                            Text("Catalogue", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredProducts.take(6)) { p ->
                            FeaturedProductCard(
                                product = p,
                                onClick = { onNavigateToProductDetails(p.product.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        PinAuthDialog(
            onDismiss = { showPinDialog = false },
            onPinVerified = {
                showPinDialog = false
                onNavigateToAdmin()
            },
            verifyPin = { pin -> viewModel.verifyAdminPin(pin) }
        )
    }
}

@Composable
fun DashboardHeader(
    companyName: String,
    tagLine: String,
    onAdminClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryNavy)
            .padding(start = 20.dp, end = 16.dp, top = 28.dp, bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = "Logo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "SepMist",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = companyName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = tagLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFCAD5E2)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onAdminClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PrimaryNavyLight)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = "Admin Portal",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun DashboardSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search by code, material, specs, or name...") },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Search", tint = SecondaryText)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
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
}

@Composable
fun PrimaryWorkflowCards(
    onFinishedProductsClick: () -> Unit,
    onDamageClick: () -> Unit,
    onSiteVisitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. FINISHED PRODUCTS
        WorkflowBannerCard(
            title = "Finished Products Catalogue",
            subtitle = "Demisters, Vane Separators, Pall Rings, IMTP, Saddles & Packings",
            icon = Icons.Outlined.Inventory2,
            iconBackground = AccentBlue,
            onClick = onFinishedProductsClick
        )

        // 2. DAMAGE / TROUBLESHOOTING
        WorkflowBannerCard(
            title = "Damage / Troubleshooting",
            subtitle = "Diagnose plant fouling, erosion & wire mesh failures; match replacements",
            icon = Icons.Filled.Build,
            iconBackground = Color(0xFFD97706),
            onClick = onDamageClick
        )

        // 3. SITE VISIT
        WorkflowBannerCard(
            title = "Site Visit & Technical Survey",
            subtitle = "Record operating parameters, column sizing & generate customer quotes",
            icon = Icons.Filled.LocationOn,
            iconBackground = SuccessGreen,
            onClick = onSiteVisitClick
        )
    }
}

@Composable
fun WorkflowBannerCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBackground: Color,
    onClick: () -> Unit
) {
    IndustrialCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackground.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconBackground,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SecondaryText
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open",
                tint = SecondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun RecentQuotationCard(
    quotation: com.sepmist.app.data.local.entity.QuotationEntity,
    onClick: () -> Unit
) {
    IndustrialCard(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = quotation.quotationNumber,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = quotation.status)
                }
                Spacer(modifier = Modifier.height(4.dp))
                val clientStr = quotation.clientCompany.ifBlank { quotation.clientName }.ifBlank { "Unassigned Client" }
                Text(
                    text = clientStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Text(
                    text = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(quotation.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatInr(quotation.grandTotal),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNavy
                    )
                )
                Text(
                    text = "Incl. GST",
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText
                )
            }
        }
    }
}

@Composable
fun FeaturedProductCard(
    product: ProductWithDetails,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val primaryImage = product.images.firstOrNull()
    val imageFile = remember(primaryImage) {
        primaryImage?.localRelativePath?.let { File(context.filesDir, it) }
    }

    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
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
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.product.productCode,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AccentBlue,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.product.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.displayPriceRange,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PrimaryNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun SearchResultItem(
    product: ProductWithDetails,
    onClick: () -> Unit
) {
    IndustrialCard(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEEF2F6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = SecondarySlate)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${product.product.productCode} • ${product.category?.name ?: "Industrial"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            Text(
                text = product.displayPriceRange,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy)
            )
        }
    }
}
