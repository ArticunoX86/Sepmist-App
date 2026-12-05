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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.sepmist.app.ui.theme.WarningAmber
import com.sepmist.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProductManagement: () -> Unit,
    onNavigateToCategoryManagement: () -> Unit,
    onNavigateToMaterialManagement: () -> Unit,
    onNavigateToPriceManagement: () -> Unit,
    onNavigateToCompanySettings: () -> Unit,
    onNavigateToBackupRestore: () -> Unit
) {
    val settings by viewModel.companySettings.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val categories by viewModel.allCategories.collectAsState()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Administration Console",
                subtitle = "Authorized Technical Configuration",
                onBackClick = onNavigateBack
            )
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
            // Admin Security Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Protected Offline Administration",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Catalogue, pricing & hierarchy updates take effect locally immediately without modifying source code.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCAD5E2))
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "CATALOGUE MANAGEMENT",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            }

            // Product Management
            item {
                AdminNavigationTile(
                    title = "Product Management",
                    description = "Add, edit, upload local images, and archive products (${products.size} total)",
                    icon = Icons.Filled.Inventory2,
                    iconColor = AccentBlue,
                    onClick = onNavigateToProductManagement
                )
            }

            // Category Management
            item {
                AdminNavigationTile(
                    title = "Category & Hierarchy Management",
                    description = "Manage tree structure: Demisters, Vanes, Random Packing & subcategories (${categories.size} configured)",
                    icon = Icons.Filled.Category,
                    iconColor = Color(0xFF8B5CF6),
                    onClick = onNavigateToCategoryManagement
                )
            }

            // Material Management
            item {
                AdminNavigationTile(
                    title = "Material & Alloy Specifications",
                    description = "Configure SS 316L, SS 304, Polypropylene, PVDF, Ceramic, CPVC, Hastelloy",
                    icon = Icons.Filled.Layers,
                    iconColor = SuccessGreen,
                    onClick = onNavigateToMaterialManagement
                )
            }

            // Price Management
            item {
                AdminNavigationTile(
                    title = "Pricing Matrix Management",
                    description = "Update variant unit rates; snapshots ensure existing quotations remain unmodified",
                    icon = Icons.Filled.AttachMoney,
                    iconColor = WarningAmber,
                    onClick = onNavigateToPriceManagement
                )
            }

            item {
                Text(
                    text = "SYSTEM & DATA INTEGRITY",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                )
            }

            // Company Settings
            item {
                AdminNavigationTile(
                    title = "Company Profile & Security PIN",
                    description = "Company address, GSTIN, PAN, quotation terms, and admin authorization PIN",
                    icon = Icons.Filled.Business,
                    iconColor = PrimaryNavy,
                    onClick = onNavigateToCompanySettings
                )
            }

            // Backup and Restore
            item {
                AdminNavigationTile(
                    title = "Local Backup & Restore",
                    description = "Export complete catalogue with local photographs to ZIP file and restore safely",
                    icon = Icons.Filled.Backup,
                    iconColor = Color(0xFF0284C7),
                    onClick = onNavigateToBackupRestore
                )
            }
        }
    }
}

@Composable
fun AdminNavigationTile(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor)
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
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }

            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SecondaryText)
        }
    }
}
