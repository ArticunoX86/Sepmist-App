package com.sepmist.app.ui.screens.admin

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.data.local.entity.CategoryEntity
import com.sepmist.app.data.local.entity.MaterialEntity
import com.sepmist.app.domain.model.MaterialGroup
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.ErrorRed
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

// ==========================================
// CATEGORY MANAGEMENT SCREEN
// ==========================================
@Composable
fun CategoryManagementScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val categories by viewModel.allCategories.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var categoryToDelete by remember { mutableStateOf<CategoryEntity?>(null) }
    var deleteErrorMsg by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Category Hierarchy",
                subtitle = "${categories.size} Categories Configured",
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCategory = null
                    showDialog = true
                },
                containerColor = PrimaryNavy,
                contentColor = Color.White
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Category")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Category", fontWeight = FontWeight.Bold)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                val parentName = categories.firstOrNull { it.id == cat.parentCategoryId }?.name
                IndustrialCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy))
                            Text("Code: ${cat.code} • Parent: ${parentName ?: "Root Division"}", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            if (cat.description.isNotBlank()) {
                                Text(cat.description, style = MaterialTheme.typography.bodySmall, color = SecondarySlate, maxLines = 2)
                            }
                        }

                        Row {
                            IconButton(onClick = {
                                editingCategory = cat
                                showDialog = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = AccentBlue, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                categoryToDelete = cat
                                deleteErrorMsg = null
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddEditCategoryDialog(
            category = editingCategory,
            allCategories = categories,
            onDismiss = { showDialog = false },
            onSave = { entity ->
                viewModel.saveCategory(entity) {
                    showDialog = false
                    scope.launch { snackbarHostState.showSnackbar("Category saved") }
                }
            }
        )
    }

    if (categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete Category?", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Are you sure you want to delete \"${categoryToDelete!!.name}\"?")
                    if (deleteErrorMsg != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(deleteErrorMsg!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCategory(categoryToDelete!!) { res ->
                            res.onSuccess {
                                categoryToDelete = null
                                scope.launch { snackbarHostState.showSnackbar("Category deleted") }
                            }.onFailure { err ->
                                deleteErrorMsg = err.message
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCategoryDialog(
    category: CategoryEntity?,
    allCategories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var code by remember { mutableStateOf(category?.code ?: "") }
    var description by remember { mutableStateOf(category?.description ?: "") }
    var parentId by remember { mutableStateOf(category?.parentCategoryId) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category != null) "Edit Category" else "Add New Category", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Category Code (e.g. CAT_DEM_WIRE) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                // Parent Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    val pName = allCategories.firstOrNull { it.id == parentId }?.name ?: "None (Root Division)"
                    OutlinedTextField(
                        value = pName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Parent Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None (Root Division)") },
                            onClick = {
                                parentId = null
                                expandedDropdown = false
                            }
                        )
                        allCategories.filter { it.id != category?.id }.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    parentId = c.id
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                if (err != null) {
                    Text(err!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || code.isBlank()) {
                        err = "Please enter Category Name and Code"
                        return@Button
                    }
                    onSave(
                        CategoryEntity(
                            id = category?.id ?: 0L,
                            code = code.trim().uppercase(),
                            name = name.trim(),
                            description = description.trim(),
                            parentCategoryId = parentId
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                )
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ==========================================
// MATERIAL MANAGEMENT SCREEN
// ==========================================
@Composable
fun MaterialManagementScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val materials by viewModel.allMaterials.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<MaterialEntity?>(null) }
    var materialToDelete by remember { mutableStateOf<MaterialEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Material & Alloy Specifications",
                subtitle = "${materials.size} Materials Configured",
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingMaterial = null
                    showDialog = true
                },
                containerColor = PrimaryNavy,
                contentColor = Color.White
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Material")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Material", fontWeight = FontWeight.Bold)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F6F8)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(materials, key = { it.id }) { mat ->
                IndustrialCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(mat.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryNavy))
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFEEF2F6))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(mat.materialGroup, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondarySlate)
                                }
                            }
                            if (mat.grade.isNotBlank()) {
                                Text("Grade: ${mat.grade}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = PrimaryText)
                            }
                            if (mat.description.isNotBlank()) {
                                Text(mat.description, style = MaterialTheme.typography.bodySmall, color = SecondaryText, maxLines = 2)
                            }
                        }

                        Row {
                            IconButton(onClick = {
                                editingMaterial = mat
                                showDialog = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = AccentBlue, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { materialToDelete = mat }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddEditMaterialDialog(
            material = editingMaterial,
            onDismiss = { showDialog = false },
            onSave = { entity ->
                viewModel.saveMaterial(entity) {
                    showDialog = false
                    scope.launch { snackbarHostState.showSnackbar("Material saved successfully") }
                }
            }
        )
    }

    if (materialToDelete != null) {
        AlertDialog(
            onDismissRequest = { materialToDelete = null },
            title = { Text("Delete Material?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete \"${materialToDelete!!.name}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMaterial(materialToDelete!!)
                        materialToDelete = null
                        scope.launch { snackbarHostState.showSnackbar("Material removed") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { materialToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMaterialDialog(
    material: MaterialEntity?,
    onDismiss: () -> Unit,
    onSave: (MaterialEntity) -> Unit
) {
    var name by remember { mutableStateOf(material?.name ?: "") }
    var group by remember { mutableStateOf(material?.materialGroup ?: "METALLIC") }
    var grade by remember { mutableStateOf(material?.grade ?: "") }
    var description by remember { mutableStateOf(material?.description ?: "") }
    var expandedDropdown by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (material != null) "Edit Material" else "Add New Material", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Material Name (e.g. SS 316L, PP) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Material Group Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    OutlinedTextField(
                        value = group,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Material Classification *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        listOf("METALLIC", "NON_METALLIC", "CERAMIC", "SPECIAL_ALLOY").forEach { grp ->
                            DropdownMenuItem(
                                text = { Text(grp) },
                                onClick = {
                                    group = grp
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Standard Grade (e.g. AISI 316L, EN 1.4404)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Chemical & Temperature Thresholds") },
                    maxLines = 2,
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
                    if (name.isBlank()) {
                        err = "Please enter material name"
                        return@Button
                    }
                    onSave(
                        MaterialEntity(
                            id = material?.id ?: 0L,
                            name = name.trim(),
                            materialGroup = group,
                            grade = grade.trim(),
                            description = description.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                )
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
