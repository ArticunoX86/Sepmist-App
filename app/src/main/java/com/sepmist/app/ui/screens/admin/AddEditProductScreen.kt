package com.sepmist.app.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sepmist.app.data.local.entity.ProductEntity
import com.sepmist.app.data.local.entity.ProductImageEntity
import com.sepmist.app.data.local.entity.ProductSpecificationEntity
import com.sepmist.app.data.local.entity.ProductVariantEntity
import com.sepmist.app.ui.components.IndustrialCard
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
import com.sepmist.app.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    viewModel: AdminViewModel,
    productId: Long? = null,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allCategories by viewModel.allCategories.collectAsState()
    val allMaterials by viewModel.allMaterials.collectAsState()

    var isInitialized by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedMaterialId by remember { mutableStateOf<Long?>(null) }
    var baseUnit by remember { mutableStateOf("Piece") }

    val variants = remember { mutableStateListOf<ProductVariantEntity>() }
    val specs = remember { mutableStateListOf<ProductSpecificationEntity>() }
    val images = remember { mutableStateListOf<ProductImageEntity>() }

    var showAddVariantDialog by remember { mutableStateOf(false) }
    var showAddSpecDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var materialDropdownExpanded by remember { mutableStateOf(false) }

    // Android Photo Picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val relativePath = viewModel.saveImageFromUri(uri, "product_images")
                if (relativePath != null) {
                    val isFirst = images.isEmpty()
                    images.add(
                        ProductImageEntity(
                            productId = productId ?: 0L,
                            localRelativePath = relativePath,
                            imageRole = if (isFirst) "PRIMARY" else "GALLERY",
                            displayOrder = images.size
                        )
                    )
                    snackbarHostState.showSnackbar("Photograph imported successfully")
                } else {
                    snackbarHostState.showSnackbar("Failed to process image file")
                }
            }
        }
    }

    // Load existing product if editing
    val productFlow = remember(productId) {
        if (productId != null && productId > 0) viewModel.getProductDetails(productId) else null
    }
    val existingProductState by (productFlow?.collectAsState() ?: remember { mutableStateOf(null) })

    androidx.compose.runtime.LaunchedEffect(existingProductState) {
        val prod = existingProductState
        if (prod != null && !isInitialized) {
            name = prod.product.name
            code = prod.product.productCode
            description = prod.product.description
            selectedCategoryId = prod.product.categoryId
            selectedMaterialId = prod.product.defaultMaterialId
            baseUnit = prod.product.baseUnit

            variants.clear()
            variants.addAll(prod.variants.map { it.variant })

            specs.clear()
            specs.addAll(prod.specifications)

            images.clear()
            images.addAll(prod.images)

            isInitialized = true
        }
    }

    androidx.compose.runtime.LaunchedEffect(allCategories, allMaterials) {
        if (productId == null && !isInitialized) {
            if (allCategories.isNotEmpty() && selectedCategoryId == null) selectedCategoryId = allCategories.first().id
            if (allMaterials.isNotEmpty() && selectedMaterialId == null) selectedMaterialId = allMaterials.first().id
            isInitialized = true
        }
    }

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = if (productId != null && productId > 0) "Edit Product" else "New Industrial Product",
                subtitle = if (code.isNotBlank()) code else "Equipment Configuration",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. LOCAL IMAGE GALLERY PICKER
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Local Product Photographs (${images.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNavy,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Photo", fontSize = 12.sp, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (images.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No images selected. Tap 'Add Photo' to import from device camera or gallery.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(images) { index, img ->
                                    val imgFile = File(context.filesDir, img.localRelativePath)
                                    val isPrimary = img.imageRole == "PRIMARY"

                                    Card(
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            2.dp,
                                            if (isPrimary) AccentBlue else BorderStroke
                                        ),
                                        modifier = Modifier.width(130.dp)
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                                    .background(Color(0xFFE2E8F0)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (imgFile.exists()) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(context).data(imgFile).build(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                if (isPrimary) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(4.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(AccentBlue)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Primary", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                IconButton(
                                                    onClick = { images.removeAt(index) },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.5f))
                                                ) {
                                                    Icon(Icons.Filled.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(16.dp))
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        // Mark this image as primary, all others as gallery
                                                        val updated = images.mapIndexed { idx, itm ->
                                                            itm.copy(imageRole = if (idx == index) "PRIMARY" else "GALLERY")
                                                        }
                                                        images.clear()
                                                        images.addAll(updated)
                                                    }
                                                    .padding(6.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isPrimary) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = null,
                                                    tint = if (isPrimary) AccentBlue else SecondaryText,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isPrimary) "Primary Photo" else "Set Primary",
                                                    fontSize = 11.sp,
                                                    color = if (isPrimary) AccentBlue else SecondaryText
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

            // B. CORE ATTRIBUTES
            item {
                IndustrialCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "General Information",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Product Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("Unique Product Code (e.g. DEM-SS-001) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Engineering Description & Operating Principles") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Category Dropdown
                            ExposedDropdownMenuBox(
                                expanded = categoryDropdownExpanded,
                                onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                val catName = allCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Select Category"
                                OutlinedTextField(
                                    value = catName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Category *") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = categoryDropdownExpanded,
                                    onDismissRequest = { categoryDropdownExpanded = false }
                                ) {
                                    allCategories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat.name) },
                                            onClick = {
                                                selectedCategoryId = cat.id
                                                categoryDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Base Unit Field
                            OutlinedTextField(
                                value = baseUnit,
                                onValueChange = { baseUnit = it },
                                label = { Text("Unit of Measure") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Default Material Dropdown
                        ExposedDropdownMenuBox(
                            expanded = materialDropdownExpanded,
                            onExpandedChange = { materialDropdownExpanded = !materialDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val matName = allMaterials.firstOrNull { it.id == selectedMaterialId }?.name ?: "Select Material"
                            OutlinedTextField(
                                value = matName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Default Material *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = materialDropdownExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = materialDropdownExpanded,
                                onDismissRequest = { materialDropdownExpanded = false }
                            ) {
                                allMaterials.forEach { mat ->
                                    DropdownMenuItem(
                                        text = { Text("${mat.name} (${mat.grade})") },
                                        onClick = {
                                            selectedMaterialId = mat.id
                                            materialDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // C. ENGINEERED VARIANTS
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Engineered Variants (${variants.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            Button(
                                onClick = { showAddVariantDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNavy,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Variant", fontSize = 12.sp, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (variants.isEmpty()) {
                            Text(
                                text = "No variants configured. A product should have at least one variant with pricing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                variants.forEachIndexed { idx, v ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFF8FAFC))
                                            .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(v.variantName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                            val matName = allMaterials.firstOrNull { it.id == v.materialId }?.name ?: "Material"
                                            Text("Code: ${v.variantCode} • Dim: ${v.dimensions} • $matName", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("₹ %,.0f".format(v.unitPrice), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy))
                                            IconButton(onClick = { variants.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // D. TECHNICAL SPECIFICATIONS
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Technical Specifications (${specs.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            Button(
                                onClick = { showAddSpecDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNavy,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Spec", fontSize = 12.sp, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (specs.isEmpty()) {
                            Text(
                                text = "No engineering specifications added yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                specs.forEachIndexed { idx, s ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFF8FAFC))
                                            .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(s.specKey, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${s.specValue} ${s.specUnit}".trim(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(onClick = { specs.removeAt(idx) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Error display if validation fails
            if (errorMessage != null) {
                item {
                    Text(errorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Save / Cancel Actions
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
                            .height(48.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (name.isBlank() || code.isBlank() || selectedCategoryId == null) {
                                errorMessage = "Please enter Product Name, Code, and Category."
                                return@Button
                            }
                            isSaving = true
                            viewModel.saveProduct(
                                product = ProductEntity(
                                    id = productId ?: 0L,
                                    productCode = code.trim(),
                                    name = name.trim(),
                                    description = description.trim(),
                                    categoryId = selectedCategoryId!!,
                                    defaultMaterialId = selectedMaterialId,
                                    baseUnit = baseUnit.trim()
                                ),
                                variants = variants.toList(),
                                specs = specs.toList(),
                                images = images.toList(),
                                onSuccess = {
                                    isSaving = false
                                    onNavigateBack()
                                }
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Save Product", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Add Variant Dialog
    if (showAddVariantDialog) {
        AddVariantDialog(
            productId = productId ?: 0L,
            productCode = code,
            materials = allMaterials,
            defaultMaterialId = selectedMaterialId,
            baseUnit = baseUnit,
            onDismiss = { showAddVariantDialog = false },
            onAdd = { newVariant ->
                variants.add(newVariant)
                showAddVariantDialog = false
            }
        )
    }

    // Add Spec Dialog
    if (showAddSpecDialog) {
        AddSpecificationDialog(
            productId = productId ?: 0L,
            onDismiss = { showAddSpecDialog = false },
            onAdd = { newSpec ->
                specs.add(newSpec)
                showAddSpecDialog = false
            }
        )
    }
}

@Composable
fun AddVariantDialog(
    productId: Long,
    productCode: String,
    materials: List<com.sepmist.app.data.local.entity.MaterialEntity>,
    defaultMaterialId: Long?,
    baseUnit: String,
    onDismiss: () -> Unit,
    onAdd: (ProductVariantEntity) -> Unit
) {
    var variantName by remember { mutableStateOf("") }
    var variantCode by remember { mutableStateOf("") }
    var dimensions by remember { mutableStateOf("") }
    var unitPriceStr by remember { mutableStateOf("") }
    var selectedMatId by remember { mutableStateOf(defaultMaterialId ?: materials.firstOrNull()?.id ?: 0L) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Engineered Variant", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = variantName,
                    onValueChange = { variantName = it },
                    label = { Text("Variant Name (e.g. Dia 1500mm x 150mm Thk)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = variantCode,
                    onValueChange = { variantCode = it },
                    label = { Text("Variant Code (e.g. $productCode-D1500)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dimensions,
                    onValueChange = { dimensions = it },
                    label = { Text("Dimensions (e.g. Dia 1500 x 150 mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unitPriceStr,
                    onValueChange = { unitPriceStr = it },
                    label = { Text("Unit Price (INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = unitPriceStr.toDoubleOrNull()
                    if (variantName.isBlank() || price == null) {
                        err = "Please enter valid variant name and price"
                        return@Button
                    }
                    onAdd(
                        ProductVariantEntity(
                            productId = productId,
                            variantCode = variantCode.ifBlank { "${productCode.ifBlank { "VAR" }}-${System.currentTimeMillis() % 1000}" },
                            variantName = variantName.trim(),
                            materialId = selectedMatId,
                            dimensions = dimensions.trim(),
                            unitOfMeasure = baseUnit,
                            unitPrice = price
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                )
            ) {
                Text("Add", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSpecificationDialog(
    productId: Long,
    onDismiss: () -> Unit,
    onAdd: (ProductSpecificationEntity) -> Unit
) {
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Technical Specification", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("Property / Key (e.g. Free Voidage, Wire Dia)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value (e.g. 98.2, 0.28)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (e.g. %, mm, kg/m³, °C)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (key.isBlank() || value.isBlank()) {
                        err = "Please enter Property Key and Value"
                        return@Button
                    }
                    onAdd(
                        ProductSpecificationEntity(
                            productId = productId,
                            specKey = key.trim(),
                            specValue = value.trim(),
                            specUnit = unit.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                )
            ) {
                Text("Add", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
