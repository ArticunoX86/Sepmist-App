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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.ErrorRed
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch

@Composable
fun CompanySettingsScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val currentSettings by viewModel.companySettings.collectAsState()

    var companyName by remember(currentSettings) { mutableStateOf(currentSettings.companyName) }
    var tagLine by remember(currentSettings) { mutableStateOf(currentSettings.tagLine) }
    var address by remember(currentSettings) { mutableStateOf(currentSettings.address) }
    var gstin by remember(currentSettings) { mutableStateOf(currentSettings.gstin) }
    var pan by remember(currentSettings) { mutableStateOf(currentSettings.pan) }
    var email by remember(currentSettings) { mutableStateOf(currentSettings.email) }
    var phone by remember(currentSettings) { mutableStateOf(currentSettings.phone) }
    var website by remember(currentSettings) { mutableStateOf(currentSettings.website) }
    var defaultTaxRateStr by remember(currentSettings) { mutableStateOf(currentSettings.defaultTaxRate.toString()) }
    var quotationPrefix by remember(currentSettings) { mutableStateOf(currentSettings.quotationPrefix) }
    var standardTerms by remember(currentSettings) { mutableStateOf(currentSettings.standardTerms) }

    // Admin PIN fields
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = "Company Settings",
                subtitle = "Branding, Tax Rules & Security",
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
            // Company Branding
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Company Identity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("Company Legal Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tagLine,
                            onValueChange = { tagLine = it },
                            label = { Text("Corporate Tagline") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Registered Factory / Office Address") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = gstin,
                                onValueChange = { gstin = it },
                                label = { Text("GSTIN") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pan,
                                onValueChange = { pan = it },
                                label = { Text("PAN") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone / Sales Hotline") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Official Quotes Email") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Quotation & Tax Defaults
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Quotation & Tax Configuration", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = quotationPrefix,
                                onValueChange = { quotationPrefix = it },
                                label = { Text("Quote Number Prefix (e.g. SM-QT)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = defaultTaxRateStr,
                                onValueChange = { defaultTaxRateStr = it },
                                label = { Text("Default GST %") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = standardTerms,
                            onValueChange = { standardTerms = it },
                            label = { Text("Standard Commercial Terms & Conditions") },
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Save Company Profile Button
            item {
                Button(
                    onClick = {
                        val tax = defaultTaxRateStr.toDoubleOrNull() ?: 18.0
                        viewModel.updateCompanySettings(
                            currentSettings.copy(
                                companyName = companyName.trim(),
                                tagLine = tagLine.trim(),
                                address = address.trim(),
                                gstin = gstin.trim(),
                                pan = pan.trim(),
                                email = email.trim(),
                                phone = phone.trim(),
                                quotationPrefix = quotationPrefix.trim(),
                                defaultTaxRate = tax,
                                standardTerms = standardTerms.trim()
                            )
                        ) {
                            scope.launch { snackbarHostState.showSnackbar("Company profile saved successfully") }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Company Settings", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Administrator PIN Security Section
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Change Administrator PIN", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        Text(
                            text = "Set a new 4 to 8 digit PIN for protecting administrative functions and catalogue changes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { if (it.length <= 8) newPin = it },
                                label = { Text("New PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = confirmPin,
                                onValueChange = { if (it.length <= 8) confirmPin = it },
                                label = { Text("Confirm PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (pinMessage != null) {
                            Text(pinMessage!!, color = if (pinMessage!!.contains("successfully")) Color(0xFF16845B) else ErrorRed, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                if (newPin.length < 4) {
                                    pinMessage = "PIN must be at least 4 digits."
                                    return@Button
                                }
                                if (newPin != confirmPin) {
                                    pinMessage = "PIN codes do not match."
                                    return@Button
                                }
                                viewModel.updateAdminPin(newPin) {
                                    newPin = ""
                                    confirmPin = ""
                                    pinMessage = "Admin PIN updated successfully."
                                    scope.launch { snackbarHostState.showSnackbar("Admin PIN updated successfully") }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SecondarySlate,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Update PIN", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
