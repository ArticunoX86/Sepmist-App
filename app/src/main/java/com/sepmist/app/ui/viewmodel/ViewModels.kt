package com.sepmist.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sepmist.app.AppContainer
import com.sepmist.app.data.local.entity.CategoryEntity
import com.sepmist.app.data.local.entity.CompanySettingsEntity
import com.sepmist.app.data.local.entity.DamageRecordEntity
import com.sepmist.app.data.local.entity.MaterialEntity
import com.sepmist.app.data.local.entity.ProductEntity
import com.sepmist.app.data.local.entity.ProductImageEntity
import com.sepmist.app.data.local.entity.ProductSpecificationEntity
import com.sepmist.app.data.local.entity.ProductVariantEntity
import com.sepmist.app.data.local.entity.QuotationEntity
import com.sepmist.app.data.local.entity.SiteVisitEntity
import com.sepmist.app.domain.calculation.PricingCalculator
import com.sepmist.app.domain.model.BackupManifest
import com.sepmist.app.domain.model.CategoryTreeItem
import com.sepmist.app.domain.model.DamageRecordWithDetails
import com.sepmist.app.domain.model.ProductVariantWithMaterial
import com.sepmist.app.domain.model.ProductWithDetails
import com.sepmist.app.domain.model.QuotationStatus
import com.sepmist.app.domain.model.QuotationWithItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

// ==========================================
// 1. DASHBOARD VIEW MODEL
// ==========================================
class DashboardViewModel(private val container: AppContainer) : ViewModel() {

    val companySettings: StateFlow<CompanySettingsEntity> =
        container.settingsRepository.getSettings().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CompanySettingsEntity()
        )

    val activeDraft: StateFlow<QuotationWithItems?> =
        container.quotationRepository.getActiveDraftFlow().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val recentQuotations: StateFlow<List<QuotationEntity>> =
        container.quotationRepository.getRecentQuotations(5).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val featuredProducts: StateFlow<List<ProductWithDetails>> =
        container.productRepository.getActiveProducts().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<ProductWithDetails>> =
        container.productRepository.searchProducts("").stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun onSearchQueryChanged(q: String) {
        _searchQuery.value = q
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        return container.settingsRepository.verifyAdminPin(pin)
    }
}

// ==========================================
// 2. CATALOGUE VIEW MODEL
// ==========================================
class CatalogueViewModel(private val container: AppContainer) : ViewModel() {

    val categoryTree: StateFlow<List<CategoryTreeItem>> =
        container.categoryRepository.getCategoryTree().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allCategories: StateFlow<List<CategoryEntity>> =
        container.categoryRepository.getActiveCategories().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allMaterials: StateFlow<List<MaterialEntity>> =
        container.materialRepository.getActiveMaterials().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allProducts: StateFlow<List<ProductWithDetails>> =
        container.productRepository.getActiveProducts().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val activeDraft: StateFlow<QuotationWithItems?> =
        container.quotationRepository.getActiveDraftFlow().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    private val productDetailsCache = mutableMapOf<Long, StateFlow<ProductWithDetails?>>()

    fun getProductDetails(productId: Long): StateFlow<ProductWithDetails?> {
        return productDetailsCache.getOrPut(productId) {
            container.productRepository.getProductWithDetails(productId).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )
        }
    }

    fun addProductToQuote(
        product: ProductWithDetails,
        variant: ProductVariantWithMaterial,
        quantity: Double,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            container.quotationRepository.addItemToDraft(product, variant, quantity)
            onSuccess()
        }
    }
}

// ==========================================
// 3. QUOTATION VIEW MODEL
// ==========================================
class QuotationViewModel(private val container: AppContainer) : ViewModel() {

    val activeDraft: StateFlow<QuotationWithItems?> =
        container.quotationRepository.getActiveDraftFlow().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val allQuotations: StateFlow<List<QuotationEntity>> =
        container.quotationRepository.getAllQuotations().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val companySettings: StateFlow<CompanySettingsEntity> =
        container.settingsRepository.getSettings().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CompanySettingsEntity()
        )

    private val quotationCache = mutableMapOf<Long, StateFlow<QuotationWithItems?>>()

    fun getQuotation(quotationId: Long): StateFlow<QuotationWithItems?> {
        return quotationCache.getOrPut(quotationId) {
            container.quotationRepository.getQuotationWithItems(quotationId).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )
        }
    }

    fun updateItemQuantity(itemId: Long, qty: Double) {
        viewModelScope.launch {
            container.quotationRepository.updateItemQuantity(itemId, qty)
        }
    }

    fun updateItemDiscount(itemId: Long, discount: Double) {
        viewModelScope.launch {
            container.quotationRepository.updateItemDiscount(itemId, discount)
        }
    }

    fun removeItem(itemId: Long) {
        viewModelScope.launch {
            container.quotationRepository.removeItem(itemId)
        }
    }

    fun clearDraft(quotationId: Long) {
        viewModelScope.launch {
            container.quotationRepository.clearDraft(quotationId)
        }
    }

    fun updateDraftClientDetails(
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
        viewModelScope.launch {
            container.quotationRepository.updateDraftClientDetails(
                quotationId, clientName, clientCompany, clientEmail, clientPhone, siteAddress, notes, terms, taxRate
            )
        }
    }

    fun finalizeQuotation(
        quotationId: Long,
        clientName: String? = null,
        clientCompany: String? = null,
        clientEmail: String? = null,
        clientPhone: String? = null,
        siteAddress: String? = null,
        notes: String? = null,
        terms: String? = null,
        taxRate: Double? = null,
        onFinalized: (Long) -> Unit
    ) {
        viewModelScope.launch {
            if (clientName != null && clientCompany != null && clientEmail != null && clientPhone != null && siteAddress != null && notes != null && terms != null && taxRate != null) {
                container.quotationRepository.updateDraftClientDetails(
                    quotationId, clientName, clientCompany, clientEmail, clientPhone, siteAddress, notes, terms, taxRate
                )
            }
            val finalized = container.quotationRepository.finalizeQuotation(quotationId)
            onFinalized(finalized.id)
        }
    }

    fun saveDraftAndPreview(
        quotationId: Long,
        clientName: String,
        clientCompany: String,
        clientEmail: String,
        clientPhone: String,
        siteAddress: String,
        notes: String,
        terms: String,
        taxRate: Double,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            container.quotationRepository.updateDraftClientDetails(
                quotationId, clientName, clientCompany, clientEmail, clientPhone, siteAddress, notes, terms, taxRate
            )
            onSaved(quotationId)
        }
    }

    fun createRevision(quotationId: Long, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = container.quotationRepository.createRevision(quotationId)
            onCreated(newId)
        }
    }

    fun updateQuotationStatus(quotationId: Long, status: QuotationStatus) {
        viewModelScope.launch {
            container.quotationRepository.updateQuotationStatus(quotationId, status)
        }
    }

    suspend fun generatePdf(quotationWithItems: QuotationWithItems, isInterstate: Boolean = false): Result<File> {
        val settings = container.settingsRepository.getSettingsSync()
        return container.pdfGenerator.generatePdf(quotationWithItems, settings, isInterstate)
    }
}

// ==========================================
// 4. FIELD VIEW MODEL (Site Visits & Damage)
// ==========================================
class FieldViewModel(private val container: AppContainer) : ViewModel() {

    val siteVisits: StateFlow<List<SiteVisitEntity>> =
        container.siteVisitRepository.getAllSiteVisits().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val damageRecords: StateFlow<List<DamageRecordWithDetails>> =
        container.damageRepository.getAllDamageRecords().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allProducts: StateFlow<List<ProductWithDetails>> =
        container.productRepository.getActiveProducts().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun saveSiteVisit(siteVisit: SiteVisitEntity, onSuccess: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = container.siteVisitRepository.saveSiteVisit(siteVisit)
            onSuccess(id)
        }
    }

    fun deleteSiteVisit(siteVisit: SiteVisitEntity) {
        viewModelScope.launch {
            container.siteVisitRepository.deleteSiteVisit(siteVisit)
        }
    }

    fun convertSiteVisitToQuotation(siteVisitId: Long, onQuotationCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val qId = container.siteVisitRepository.createQuotationFromSiteVisit(siteVisitId)
            onQuotationCreated(qId)
        }
    }

    fun saveDamageRecord(record: DamageRecordEntity, onSuccess: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = container.damageRepository.saveDamageRecord(record)
            onSuccess(id)
        }
    }

    fun deleteDamageRecord(record: DamageRecordEntity) {
        viewModelScope.launch {
            container.damageRepository.deleteDamageRecord(record)
        }
    }

    fun addReplacementToDraft(recordId: Long, onAdded: () -> Unit) {
        viewModelScope.launch {
            val success = container.damageRepository.addReplacementToQuotation(recordId)
            if (success) onAdded()
        }
    }
}

// ==========================================
// 5. ADMIN VIEW MODEL
// ==========================================
class AdminViewModel(private val container: AppContainer) : ViewModel() {

    val companySettings: StateFlow<CompanySettingsEntity> =
        container.settingsRepository.getSettings().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CompanySettingsEntity()
        )

    val allProducts: StateFlow<List<ProductWithDetails>> =
        container.productRepository.getAllProducts().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allCategories: StateFlow<List<CategoryEntity>> =
        container.categoryRepository.getAllCategories().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val allMaterials: StateFlow<List<MaterialEntity>> =
        container.materialRepository.getAllMaterials().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val productDetailsCache = mutableMapOf<Long, StateFlow<ProductWithDetails?>>()

    fun getProductDetails(productId: Long): StateFlow<ProductWithDetails?> {
        return productDetailsCache.getOrPut(productId) {
            container.productRepository.getProductWithDetails(productId).stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )
        }
    }

    fun saveProduct(
        product: ProductEntity,
        variants: List<ProductVariantEntity>,
        specs: List<ProductSpecificationEntity>,
        images: List<ProductImageEntity>,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val id = container.productRepository.saveProduct(product, variants, specs, images)
            onSuccess(id)
        }
    }

    fun archiveProduct(productId: Long) {
        viewModelScope.launch {
            container.productRepository.archiveProduct(productId)
        }
    }

    fun unarchiveProduct(productId: Long) {
        viewModelScope.launch {
            container.productRepository.unarchiveProduct(productId)
        }
    }

    fun deleteProduct(productId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = container.productRepository.deleteProduct(productId)
            onResult(res)
        }
    }

    fun saveCategory(category: CategoryEntity, onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val id = container.categoryRepository.saveCategory(category)
            onSuccess(id)
        }
    }

    fun deleteCategory(category: CategoryEntity, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = container.categoryRepository.deleteCategory(category)
            onResult(res)
        }
    }

    fun saveMaterial(material: MaterialEntity, onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val id = container.materialRepository.saveMaterial(material)
            onSuccess(id)
        }
    }

    fun deleteMaterial(material: MaterialEntity) {
        viewModelScope.launch {
            container.materialRepository.deleteMaterial(material)
        }
    }

    fun updateVariantPrice(variantId: Long, newPrice: Double) {
        viewModelScope.launch {
            container.productRepository.updateVariantPrice(variantId, newPrice)
        }
    }

    fun updateCompanySettings(settings: CompanySettingsEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            container.settingsRepository.updateSettings(settings)
            onSuccess()
        }
    }

    fun updateAdminPin(newPin: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            container.settingsRepository.setAdminPin(newPin)
            onSuccess()
        }
    }

    suspend fun saveImageFromUri(uri: android.net.Uri, subFolder: String = "product_images"): String? {
        return container.imageStorage.saveImageFromUri(uri, subFolder)
    }

    suspend fun exportBackup(targetFile: File): Result<File> {
        return container.backupRestoreRepository.exportBackup(targetFile)
    }

    suspend fun inspectBackup(zipFile: File): Result<BackupManifest> {
        return container.backupRestoreRepository.inspectBackup(zipFile)
    }

    suspend fun restoreBackup(zipFile: File): Result<Unit> {
        return container.backupRestoreRepository.restoreBackup(zipFile)
    }
}

// ==========================================
// 6. VIEW MODEL FACTORY PROVIDER
// ==========================================
class SepMistViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(container) as T
            modelClass.isAssignableFrom(CatalogueViewModel::class.java) ->
                CatalogueViewModel(container) as T
            modelClass.isAssignableFrom(QuotationViewModel::class.java) ->
                QuotationViewModel(container) as T
            modelClass.isAssignableFrom(FieldViewModel::class.java) ->
                FieldViewModel(container) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(container) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
