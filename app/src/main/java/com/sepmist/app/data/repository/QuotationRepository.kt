package com.sepmist.app.data.repository

import com.sepmist.app.data.local.dao.CompanySettingsDao
import com.sepmist.app.data.local.dao.QuotationDao
import com.sepmist.app.data.local.entity.QuotationEntity
import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.domain.calculation.PricingCalculator
import com.sepmist.app.domain.model.ProductVariantWithMaterial
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.domain.model.QuotationStatus
import com.sepmist.app.domain.model.QuotationWithItems
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class QuotationRepository(
    private val quotationDao: QuotationDao,
    private val settingsDao: CompanySettingsDao
) {

    fun getAllQuotations(): Flow<List<QuotationEntity>> = quotationDao.getAllQuotations()

    fun getRecentQuotations(limit: Int = 5): Flow<List<QuotationEntity>> = quotationDao.getRecentQuotations(limit)

    fun getQuotationsByStatus(status: QuotationStatus): Flow<List<QuotationEntity>> =
        quotationDao.getQuotationsByStatus(status.name)

    fun getQuotationWithItems(quotationId: Long): Flow<QuotationWithItems?> {
        return quotationDao.getQuotationByIdFlow(quotationId).flatMapLatest { quotation ->
            if (quotation == null) {
                flowOf<QuotationWithItems?>(null)
            } else {
                quotationDao.getItemsForQuotation(quotationId).map { items ->
                    QuotationWithItems(quotation, items)
                }
            }
        }
    }

    suspend fun getOrCreateDraft(): QuotationWithItems {
        val existingDraft = quotationDao.getDraftQuotation()
        if (existingDraft != null) {
            val items = quotationDao.getItemsForQuotationSync(existingDraft.id)
            return QuotationWithItems(existingDraft, items)
        }

        val settings = settingsDao.getSettingsSync()
        val prefix = settings?.quotationPrefix ?: "SM-QT"
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val count = quotationDao.getAllQuotationsSync().size + 1
        val quotationNumber = "$prefix-$year-%04d".format(count)

        val newDraft = QuotationEntity(
            quotationNumber = quotationNumber,
            status = QuotationStatus.DRAFT.name,
            termsAndConditions = settings?.standardTerms ?: "",
            taxRate = settings?.defaultTaxRate ?: 18.0
        )
        val id = quotationDao.insertQuotation(newDraft)
        val inserted = quotationDao.getQuotationById(id) ?: newDraft.copy(id = id)
        return QuotationWithItems(inserted, emptyList())
    }

    fun getActiveDraftFlow(): Flow<QuotationWithItems?> {
        return quotationDao.getDraftQuotationFlow().flatMapLatest { draft ->
            if (draft == null) {
                flowOf<QuotationWithItems?>(null)
            } else {
                quotationDao.getItemsForQuotation(draft.id).map { items ->
                    QuotationWithItems(draft, items)
                }
            }
        }
    }

    suspend fun addItemToDraft(
        product: ProductWithDetails,
        variant: ProductVariantWithMaterial,
        quantity: Double
    ): Long {
        val draft = getOrCreateDraft().quotation
        val existingItems = quotationDao.getItemsForQuotationSync(draft.id)
        val existing = existingItems.firstOrNull { it.variantId == variant.variant.id }

        if (existing != null) {
            val newQty = existing.quantity + quantity
            val gross = PricingCalculator.calculateLineGross(existing.unitPriceSnapshot, newQty)
            val taxable = PricingCalculator.calculateLineTaxable(gross, existing.discountAmount)
            val tax = PricingCalculator.calculateLineTax(taxable, existing.taxRateSnapshot)
            val total = PricingCalculator.calculateLineTotal(taxable, tax)

            val updated = existing.copy(
                quantity = newQty,
                taxAmount = tax.toDouble(),
                lineTotal = total.toDouble()
            )
            quotationDao.updateQuotationItem(updated)
            recalculateQuotationTotals(draft.id)
            return existing.id
        } else {
            val price = variant.variant.unitPrice
            val gross = PricingCalculator.calculateLineGross(price, quantity)
            val taxable = PricingCalculator.calculateLineTaxable(gross, 0.0)
            val tax = PricingCalculator.calculateLineTax(taxable, draft.taxRate)
            val total = PricingCalculator.calculateLineTotal(taxable, tax)

            val specSummary = product.specifications.take(3).joinToString("; ") { "${it.specKey}: ${it.specValue} ${it.specUnit}".trim() }
            val item = QuotationItemEntity(
                quotationId = draft.id,
                productId = product.product.id,
                variantId = variant.variant.id,
                productCodeSnapshot = variant.variant.variantCode.ifBlank { product.product.productCode },
                productNameSnapshot = product.product.name,
                variantDescriptionSnapshot = variant.variant.variantName,
                materialSnapshot = variant.material?.name ?: product.defaultMaterial?.name ?: "Standard",
                specificationSnapshot = specSummary,
                unitSnapshot = variant.variant.unitOfMeasure,
                unitPriceSnapshot = price,
                quantity = quantity,
                discountAmount = 0.0,
                taxRateSnapshot = draft.taxRate,
                taxAmount = tax.toDouble(),
                lineTotal = total.toDouble()
            )
            val itemId = quotationDao.insertQuotationItem(item)
            recalculateQuotationTotals(draft.id)
            return itemId
        }
    }

    suspend fun updateItemQuantity(itemId: Long, newQuantity: Double) {
        val items = quotationDao.getAllQuotationItemsSync()
        val item = items.firstOrNull { it.id == itemId } ?: return
        if (newQuantity <= 0) {
            quotationDao.deleteQuotationItem(item)
        } else {
            val gross = PricingCalculator.calculateLineGross(item.unitPriceSnapshot, newQuantity)
            val taxable = PricingCalculator.calculateLineTaxable(gross, item.discountAmount)
            val tax = PricingCalculator.calculateLineTax(taxable, item.taxRateSnapshot)
            val total = PricingCalculator.calculateLineTotal(taxable, tax)

            quotationDao.updateQuotationItem(
                item.copy(
                    quantity = newQuantity,
                    taxAmount = tax.toDouble(),
                    lineTotal = total.toDouble()
                )
            )
        }
        recalculateQuotationTotals(item.quotationId)
    }

    suspend fun updateItemDiscount(itemId: Long, discountAmount: Double) {
        val items = quotationDao.getAllQuotationItemsSync()
        val item = items.firstOrNull { it.id == itemId } ?: return
        val gross = PricingCalculator.calculateLineGross(item.unitPriceSnapshot, item.quantity)
        val taxable = PricingCalculator.calculateLineTaxable(gross, discountAmount)
        val tax = PricingCalculator.calculateLineTax(taxable, item.taxRateSnapshot)
        val total = PricingCalculator.calculateLineTotal(taxable, tax)

        quotationDao.updateQuotationItem(
            item.copy(
                discountAmount = discountAmount,
                taxAmount = tax.toDouble(),
                lineTotal = total.toDouble()
            )
        )
        recalculateQuotationTotals(item.quotationId)
    }

    suspend fun removeItem(itemId: Long) {
        val items = quotationDao.getAllQuotationItemsSync()
        val item = items.firstOrNull { it.id == itemId } ?: return
        quotationDao.deleteQuotationItem(item)
        recalculateQuotationTotals(item.quotationId)
    }

    suspend fun clearDraft(quotationId: Long) {
        quotationDao.clearItemsForQuotation(quotationId)
        recalculateQuotationTotals(quotationId)
    }

    suspend fun recalculateQuotationTotals(quotationId: Long) {
        val quotation = quotationDao.getQuotationById(quotationId) ?: return
        val items = quotationDao.getItemsForQuotationSync(quotationId)
        val pricing = PricingCalculator.calculateQuotation(items, quotation.taxRate)

        quotationDao.updateQuotation(
            quotation.copy(
                subtotal = pricing.subtotal.toDouble(),
                discountTotal = pricing.discountTotal.toDouble(),
                taxableValue = pricing.taxableValue.toDouble(),
                taxTotal = pricing.taxTotal.toDouble(),
                grandTotal = pricing.grandTotal.toDouble(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateDraftClientDetails(
        quotationId: Long,
        clientName: String,
        clientCompany: String,
        clientEmail: String,
        clientPhone: String,
        siteAddress: String,
        notes: String,
        terms: String,
        taxRate: Double
    ) {
        val q = quotationDao.getQuotationById(quotationId) ?: return
        quotationDao.updateQuotation(
            q.copy(
                clientName = clientName,
                clientCompany = clientCompany,
                clientEmail = clientEmail,
                clientPhone = clientPhone,
                siteAddress = siteAddress,
                notes = notes,
                termsAndConditions = terms,
                taxRate = taxRate,
                updatedAt = System.currentTimeMillis()
            )
        )
        recalculateQuotationTotals(quotationId)
    }

    suspend fun finalizeQuotation(quotationId: Long): QuotationEntity {
        recalculateQuotationTotals(quotationId)
        val quotation = quotationDao.getQuotationById(quotationId)
            ?: throw IllegalStateException("Quotation not found")
        val finalized = quotation.copy(
            status = QuotationStatus.FINALIZED.name,
            finalizedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        quotationDao.updateQuotation(finalized)
        return finalized
    }

    suspend fun updateQuotationStatus(quotationId: Long, status: QuotationStatus) {
        val quotation = quotationDao.getQuotationById(quotationId) ?: return
        quotationDao.updateQuotation(
            quotation.copy(
                status = status.name,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createRevision(quotationId: Long): Long {
        val original = quotationDao.getQuotationById(quotationId)
            ?: throw IllegalStateException("Original quotation not found")
        val items = quotationDao.getItemsForQuotationSync(quotationId)

        val nextRevision = original.revision + 1
        val newNumber = "${original.quotationNumber}-R$nextRevision"

        val revisionQuotation = original.copy(
            id = 0,
            quotationNumber = newNumber,
            status = QuotationStatus.DRAFT.name,
            revision = nextRevision,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            finalizedAt = null
        )
        val newId = quotationDao.insertQuotation(revisionQuotation)

        val newItems = items.map {
            it.copy(id = 0, quotationId = newId)
        }
        quotationDao.insertQuotationItems(newItems)
        return newId
    }
}
