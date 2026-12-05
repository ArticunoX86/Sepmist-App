package com.sepmist.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sepmist.app.data.local.dao.CategoryDao
import com.sepmist.app.data.local.dao.CompanySettingsDao
import com.sepmist.app.data.local.dao.DamageRecordDao
import com.sepmist.app.data.local.dao.MaterialDao
import com.sepmist.app.data.local.dao.ProductDao
import com.sepmist.app.data.local.dao.ProductImageDao
import com.sepmist.app.data.local.dao.SpecificationDao
import com.sepmist.app.data.local.dao.QuotationDao
import com.sepmist.app.data.local.dao.SiteVisitDao
import com.sepmist.app.data.local.dao.VariantDao
import com.sepmist.app.data.local.entity.CategoryEntity
import com.sepmist.app.data.local.entity.CompanySettingsEntity
import com.sepmist.app.data.local.entity.DamageRecordEntity
import com.sepmist.app.data.local.entity.MaterialEntity
import com.sepmist.app.data.local.entity.ProductEntity
import com.sepmist.app.data.local.entity.ProductImageEntity
import com.sepmist.app.data.local.entity.ProductSpecificationEntity
import com.sepmist.app.data.local.entity.ProductVariantEntity
import com.sepmist.app.data.local.entity.QuotationEntity
import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.data.local.entity.SiteVisitEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CategoryEntity::class,
        MaterialEntity::class,
        ProductEntity::class,
        ProductVariantEntity::class,
        ProductImageEntity::class,
        ProductSpecificationEntity::class,
        QuotationEntity::class,
        QuotationItemEntity::class,
        SiteVisitEntity::class,
        DamageRecordEntity::class,
        CompanySettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun materialDao(): MaterialDao
    abstract fun productDao(): ProductDao
    abstract fun variantDao(): VariantDao
    abstract fun productImageDao(): ProductImageDao
    abstract fun specificationDao(): SpecificationDao
    abstract fun quotationDao(): QuotationDao
    abstract fun siteVisitDao(): SiteVisitDao
    abstract fun damageRecordDao(): DamageRecordDao
    abstract fun companySettingsDao(): CompanySettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope? = null): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sepmist_catalogue.db"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed initial data
                        scope?.launch(Dispatchers.IO) {
                            InitialDataSeeder.seedInitialData(getInstance(context))
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
