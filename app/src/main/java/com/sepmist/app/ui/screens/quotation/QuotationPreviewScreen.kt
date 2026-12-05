package com.sepmist.app.ui.screens.quotation

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.calculation.PricingCalculator
import com.sepmist.app.ui.components.IndustrialCard
import com.sepmist.app.ui.components.SepMistTopAppBar
import com.sepmist.app.ui.components.StatusBadge
import com.sepmist.app.ui.theme.AccentBlue
import com.sepmist.app.ui.theme.BorderStroke
import com.sepmist.app.ui.theme.BorderSubtle
import com.sepmist.app.ui.theme.PrimaryNavy
import com.sepmist.app.ui.theme.PrimaryText
import com.sepmist.app.ui.theme.SecondarySlate
import com.sepmist.app.ui.theme.SecondaryText
import com.sepmist.app.ui.theme.SuccessGreen
import com.sepmist.app.ui.theme.SurfaceLight
import com.sepmist.app.ui.viewmodel.QuotationViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuotationPreviewScreen(
    viewModel: QuotationViewModel,
    quotationId: Long,
    onNavigateBack: () -> Unit,
    onEditQuotation: (Long) -> Unit
) {
    val quotationWithItemsFlow = remember(quotationId) { viewModel.getQuotation(quotationId) }
    val quotationWithItemsState by quotationWithItemsFlow.collectAsState()
    val companySettings by viewModel.companySettings.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isGeneratingPdf by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    val quoteWithItems = quotationWithItemsState
    val quotation = quoteWithItems?.quotation
    val items = quoteWithItems?.items ?: emptyList()

    val pricing = remember(items, quotation?.taxRate) {
        if (quotation != null) {
            PricingCalculator.calculateQuotation(items, quotation.taxRate, false)
        } else null
    }

    Scaffold(
        topBar = {
            SepMistTopAppBar(
                title = quotation?.quotationNumber?.let { "Quotation: $it" } ?: "Quotation Preview",
                subtitle = quotation?.let { "Status: ${it.status}" } ?: "Loading Quotation...",
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            if (quoteWithItems != null && quotation != null) {
                Surface(
                    color = SurfaceLight,
                    tonalElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStroke)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.createRevision(quotation.id) { newId ->
                                    onEditQuotation(newId)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Create Revision")
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    isGeneratingPdf = true
                                    val res = viewModel.generatePdf(quoteWithItems)
                                    isGeneratingPdf = false
                                    res.onSuccess { file ->
                                        generatedPdfFile = file
                                        // Trigger Android native share sheet
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            putExtra(Intent.EXTRA_SUBJECT, "Quotation ${quotation.quotationNumber} from ${companySettings.companyName}")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Quotation PDF"))
                                    }.onFailure { err ->
                                        snackbarHostState.showSnackbar("PDF generation failed: ${err.message}")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryNavy,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f),
                            enabled = !isGeneratingPdf
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share PDF", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (quoteWithItems == null || quotation == null || pricing == null) {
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Header Card
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = companySettings.companyName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                )
                                Text(
                                    text = "GSTIN: ${companySettings.gstin}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                                Text(
                                    text = companySettings.address.take(70),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                            StatusBadge(status = quotation.status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderSubtle)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Quote Reference", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                                Text(quotation.quotationNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Issue Date", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                                Text(
                                    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(quotation.createdAt)),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Client Info Card
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Customer Details",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SecondaryText
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val nameStr = if (quotation.clientCompany.isNotBlank()) quotation.clientCompany else quotation.clientName.ifBlank { "Unassigned Customer" }
                        Text(
                            text = nameStr,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        if (quotation.clientName.isNotBlank() && quotation.clientCompany.isNotBlank()) {
                            Text(
                                text = "Attn: ${quotation.clientName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondarySlate
                            )
                        }
                        if (quotation.siteAddress.isNotBlank()) {
                            Text(
                                text = "Delivery Site: ${quotation.siteAddress}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }

            // Line Items Table Card
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Itemized Specifications",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BorderStroke, RoundedCornerShape(8.dp))
                        ) {
                            items.forEachIndexed { index, item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (index % 2 == 0) Color.White else Color(0xFFF9FAFB))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${index + 1}. ${item.productNameSnapshot}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = CurrencyFormatter.formatInr(item.lineTotal),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryNavy
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Code: ${item.productCodeSnapshot} • Variant: ${item.variantDescriptionSnapshot}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                    Text(
                                        text = "Qty: %,.1f %s @ %s".format(
                                            item.quantity,
                                            item.unitSnapshot,
                                            CurrencyFormatter.formatInr(item.unitPriceSnapshot)
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                                    )
                                    if (item.specificationSnapshot.isNotBlank()) {
                                        Text(
                                            text = "Specs: ${item.specificationSnapshot}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SecondarySlate
                                        )
                                    }
                                }
                                if (index < items.size - 1) {
                                    HorizontalDivider(color = BorderSubtle)
                                }
                            }
                        }
                    }
                }
            }

            // Financial Summary Card
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Commercial Summary",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        SummaryRow(label = "Gross Subtotal", value = CurrencyFormatter.formatInr(pricing.subtotal))
                        if (pricing.discountTotal > java.math.BigDecimal.ZERO) {
                            SummaryRow(
                                label = "Total Discount",
                                value = "- " + CurrencyFormatter.formatInr(pricing.discountTotal),
                                valueColor = SuccessGreen
                            )
                        }
                        SummaryRow(label = "Taxable Value", value = CurrencyFormatter.formatInr(pricing.taxableValue), isBold = true)
                        SummaryRow(label = "GST (${pricing.taxRate}%)", value = CurrencyFormatter.formatInr(pricing.taxTotal))

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = BorderStroke, thickness = 1.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        SummaryRow(
                            label = "Grand Total",
                            value = CurrencyFormatter.formatInr(pricing.grandTotal),
                            isBold = true,
                            fontSize = 17.sp,
                            valueColor = PrimaryNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pricing.grandTotalInWords,
                            style = MaterialTheme.typography.labelSmall.copy(color = SecondarySlate),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }

            // Terms and Conditions Card
            item {
                IndustrialCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Commercial Terms & Conditions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = quotation.termsAndConditions.ifBlank { companySettings.standardTerms },
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        }
    }
}
