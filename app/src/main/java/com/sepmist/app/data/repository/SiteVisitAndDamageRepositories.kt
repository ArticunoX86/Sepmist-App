package com.sepmist.app.data.repository

import com.sepmist.app.data.local.dao.DamageRecordDao
import com.sepmist.app.data.local.dao.ProductDao
import com.sepmist.app.data.local.dao.SiteVisitDao
import com.sepmist.app.data.local.dao.VariantDao
import com.sepmist.app.data.local.entity.DamageRecordEntity
import com.sepmist.app.data.local.entity.SiteVisitEntity
import com.sepmist.app.domain.model.DamageRecordWithDetails
import com.sepmist.app.domain.model.SiteVisitWithQuotation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class SiteVisitRepository(
    private val siteVisitDao: SiteVisitDao,
    private val quotationRepository: QuotationRepository
) {
    fun getAllSiteVisits(): Flow<List<SiteVisitEntity>> = siteVisitDao.getAllSiteVisits()

    suspend fun getSiteVisitById(id: Long): SiteVisitEntity? = siteVisitDao.getSiteVisitById(id)

    suspend fun saveSiteVisit(siteVisit: SiteVisitEntity): Long {
        return if (siteVisit.id > 0) {
            siteVisitDao.update(siteVisit)
            siteVisit.id
        } else {
            siteVisitDao.insert(siteVisit)
        }
    }

    suspend fun deleteSiteVisit(siteVisit: SiteVisitEntity) {
        siteVisitDao.delete(siteVisit)
    }

    suspend fun createQuotationFromSiteVisit(siteVisitId: Long): Long {
        val visit = siteVisitDao.getSiteVisitById(siteVisitId) ?: return 0L
        val draft = quotationRepository.getOrCreateDraft().quotation

        quotationRepository.updateDraftClientDetails(
            quotationId = draft.id,
            clientName = visit.contactPerson.ifBlank { visit.customerName },
            clientCompany = visit.customerName,
            clientEmail = "",
            clientPhone = visit.phone,
            siteAddress = "${visit.siteName}, ${visit.address}".trim().removePrefix(",").trim(),
            notes = "Generated from Site Visit on ${java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US).format(java.util.Date(visit.visitDate))}.\nTechnical Observations: ${visit.technicalObservations}\nConditions: ${visit.operatingConditions}",
            terms = draft.termsAndConditions,
            taxRate = draft.taxRate
        )

        siteVisitDao.update(visit.copy(quotationId = draft.id))
        return draft.id
    }
}

class DamageRepository(
    private val damageDao: DamageRecordDao,
    private val productDao: ProductDao,
    private val variantDao: VariantDao,
    private val productRepository: ProductRepository,
    private val quotationRepository: QuotationRepository
) {
    fun getAllDamageRecords(): Flow<List<DamageRecordWithDetails>> {
        return combine(
            damageDao.getAllDamageRecords(),
            productDao.getAllProducts()
        ) { records, products ->
            val pMap = products.associateBy { it.id }
            records.map { r ->
                val p = r.productId?.let { pMap[it] }
                val repP = r.recommendedReplacementProductId?.let { pMap[it] }
                val repV = r.recommendedReplacementVariantId?.let { variantDao.getVariantById(it) }
                DamageRecordWithDetails(r, p, repP, repV)
            }
        }
    }

    suspend fun getDamageRecordById(id: Long): DamageRecordWithDetails? {
        val r = damageDao.getDamageRecordById(id) ?: return null
        val p = r.productId?.let { productDao.getProductById(it) }
        val repP = r.recommendedReplacementProductId?.let { productDao.getProductById(it) }
        val repV = r.recommendedReplacementVariantId?.let { variantDao.getVariantById(it) }
        return DamageRecordWithDetails(r, p, repP, repV)
    }

    suspend fun saveDamageRecord(record: DamageRecordEntity): Long {
        return if (record.id > 0) {
            damageDao.update(record)
            record.id
        } else {
            damageDao.insert(record)
        }
    }

    suspend fun deleteDamageRecord(record: DamageRecordEntity) {
        damageDao.delete(record)
    }

    suspend fun addReplacementToQuotation(recordId: Long): Boolean {
        val record = damageDao.getDamageRecordById(recordId) ?: return false
        val repPId = record.recommendedReplacementProductId ?: return false
        val repVId = record.recommendedReplacementVariantId ?: return false

        // Fetch product with details
        var productWithDetails: com.sepmist.app.domain.model.ProductWithDetails? = null
        productRepository.getProductWithDetails(repPId).collect {
            productWithDetails = it
            return@collect
        }

        val prod = productWithDetails ?: return false
        val variantWithMat = prod.variants.firstOrNull { it.variant.id == repVId } ?: return false

        val draft = quotationRepository.getOrCreateDraft().quotation
        quotationRepository.addItemToDraft(prod, variantWithMat, 1.0)
        damageDao.update(record.copy(quotationId = draft.id))
        return true
    }
}
