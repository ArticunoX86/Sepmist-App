package com.sepmist.app

import android.content.Context
import com.sepmist.app.data.local.AppDatabase
import com.sepmist.app.data.repository.BackupRestoreRepository
import com.sepmist.app.data.repository.CategoryRepository
import com.sepmist.app.data.repository.DamageRepository
import com.sepmist.app.data.repository.MaterialRepository
import com.sepmist.app.data.repository.ProductRepository
import com.sepmist.app.data.repository.QuotationRepository
import com.sepmist.app.data.repository.SettingsRepository
import com.sepmist.app.data.repository.SiteVisitRepository
import com.sepmist.app.data.storage.LocalImageStorage
import com.sepmist.app.data.storage.UserPreferences
import com.sepmist.app.pdf.QuotationPdfGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(private val context: Context) {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context, applicationScope)
    }

    val imageStorage: LocalImageStorage by lazy {
        LocalImageStorage(context)
    }

    val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }

    val pdfGenerator: QuotationPdfGenerator by lazy {
        QuotationPdfGenerator(context)
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }

    val materialRepository: MaterialRepository by lazy {
        MaterialRepository(database.materialDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(database.companySettingsDao())
    }

    val quotationRepository: QuotationRepository by lazy {
        QuotationRepository(database.quotationDao(), database.companySettingsDao())
    }

    val productRepository: ProductRepository by lazy {
        ProductRepository(
            database.productDao(),
            database.categoryDao(),
            database.materialDao(),
            database.variantDao(),
            database.productImageDao(),
            database.specificationDao(),
            database.quotationDao()
        )
    }

    val siteVisitRepository: SiteVisitRepository by lazy {
        SiteVisitRepository(database.siteVisitDao(), quotationRepository)
    }

    val damageRepository: DamageRepository by lazy {
        DamageRepository(
            database.damageRecordDao(),
            database.productDao(),
            database.variantDao(),
            productRepository,
            quotationRepository
        )
    }

    val backupRestoreRepository: BackupRestoreRepository by lazy {
        BackupRestoreRepository(context, database, imageStorage)
    }
}
