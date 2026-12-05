package com.sepmist.app.ui.screens.catalogue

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.domain.model.CategoryTreeItem
import com.sepmist.app.ui.components.FloatingCartBanner
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistBottomBar
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.CatalogueViewModel

@Composable
fun CategoryListScreen(
    viewModel: CatalogueViewModel,
    onNavigateBack: () -> Unit,
    onCategorySelected: (Long, String) -> Unit,
    onViewAllProducts: () -> Unit,
    onNavigateToCurrentBill: () -> Unit
) {
    val categoryTree by viewModel.categoryTree.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val draft by viewModel.activeDraft.collectAsState()

    val itemCount = draft?.items?.size ?: 0
    val grandTotal = draft?.quotation?.grandTotal ?: 0.0

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Product Catalogue",
                subtitle = "Browse Industrial Equipment Hierarchy",
                onBackClick = onNavigateBack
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // View All Products Action Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewAllProducts() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AccentBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "All Finished Products",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Explore complete inventory across all categories",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCAD5E2))
                                )
                            }
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.White)
                    }
                }
            }

            item {
                Text(
                    text = "CATALOGUE DIVISIONS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            // Top level categories
            val rootOrFinished = categoryTree.firstOrNull { it.category.code == "CAT_FINISHED" }
            val primaryDivisions = rootOrFinished?.children ?: categoryTree

            items(primaryDivisions) { division ->
                DivisionHierarchyCard(
                    treeItem = division,
                    allCategories = allCategories,
                    onCategoryClick = { id, name -> onCategorySelected(id, name) }
                )
            }
        }
    }
}

@Composable
fun DivisionHierarchyCard(
    treeItem: CategoryTreeItem,
    allCategories: List<com.sepmist.app.data.local.entity.CategoryEntity>,
    onCategoryClick: (Long, String) -> Unit
) {
    IndustrialCard {
        Column(modifier = Modifier.padding(16.dp)) {
            // Main division header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCategoryClick(treeItem.category.id, treeItem.category.name) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryNavy.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Category,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = treeItem.category.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )
                    if (treeItem.category.description.isNotBlank()) {
                        Text(
                            text = treeItem.category.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }

                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SecondaryText)
            }

            // Subcategories / Material Groups (e.g. Wire Type -> SS / PP)
            if (treeItem.children.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (sub in treeItem.children) {
                        SubcategoryRow(
                            treeItem = sub,
                            onCategoryClick = onCategoryClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubcategoryRow(
    treeItem: CategoryTreeItem,
    onCategoryClick: (Long, String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .clickable { onCategoryClick(treeItem.category.id, treeItem.category.name) }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = treeItem.category.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryNavy
                    )
                )
                if (treeItem.category.description.isNotBlank()) {
                    Text(
                        text = treeItem.category.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = SecondarySlate,
                modifier = Modifier.size(16.dp)
            )
        }

        // Sub-subcategories (e.g. SS / Metallic, PP / Non-metallic)
        if (treeItem.children.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 2.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (leaf in treeItem.children) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .clickable { onCategoryClick(leaf.category.id, leaf.category.name) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = leaf.category.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentBlue,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
