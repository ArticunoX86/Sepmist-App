package com.sepmist.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY displayOrder ASC, name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE activeStatus = 1 ORDER BY displayOrder ASC, name ASC")
    fun getActiveCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE parentCategoryId IS NULL AND activeStatus = 1 ORDER BY displayOrder ASC, name ASC")
    fun getRootCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE parentCategoryId = :parentId AND activeStatus = 1 ORDER BY displayOrder ASC, name ASC")
    fun getSubcategories(parentId: Long): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: Long): CategoryEntity?

    @Query("SELECT COUNT(*) FROM products WHERE categoryId = :categoryId")
    suspend fun countProductsForCategory(categoryId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE activeStatus = 1 ORDER BY name ASC")
    fun getActiveMaterials(): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE materialGroup = :group AND activeStatus = 1 ORDER BY name ASC")
    fun getMaterialsByGroup(group: String): Flow<List<MaterialEntity>>

    @Query("SELECT * FROM materials WHERE id = :id")
    suspend fun getMaterialById(id: Long): MaterialEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: MaterialEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(materials: List<MaterialEntity>)

    @Update
    suspend fun update(material: MaterialEntity)

    @Delete
    suspend fun delete(material: MaterialEntity)

    @Query("DELETE FROM materials")
    suspend fun deleteAll()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE activeStatus = 1 ORDER BY name ASC")
    fun getActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE categoryId = :categoryId AND activeStatus = 1 ORDER BY name ASC")
    fun getProductsByCategory(categoryId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductByIdFlow(id: Long): Flow<ProductEntity?>

    @Query("""
        SELECT * FROM products 
        WHERE activeStatus = 1 AND (
            name LIKE '%' || :query || '%' OR 
            productCode LIKE '%' || :query || '%' OR 
            description LIKE '%' || :query || '%'
        )
        ORDER BY name ASC
    """)
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Query("UPDATE products SET activeStatus = 0, updatedAt = :updatedTime WHERE id = :id")
    suspend fun archiveProduct(id: Long, updatedTime: Long = System.currentTimeMillis())

    @Query("UPDATE products SET activeStatus = 1, updatedAt = :updatedTime WHERE id = :id")
    suspend fun unarchiveProduct(id: Long, updatedTime: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("DELETE FROM products")
    suspend fun deleteAll()
}

@Dao
interface VariantDao {
    @Query("SELECT * FROM product_variants WHERE productId = :productId ORDER BY variantCode ASC")
    fun getVariantsForProduct(productId: Long): Flow<List<ProductVariantEntity>>

    @Query("SELECT * FROM product_variants WHERE productId = :productId AND activeStatus = 1 ORDER BY variantCode ASC")
    fun getActiveVariantsForProduct(productId: Long): Flow<List<ProductVariantEntity>>

    @Query("SELECT * FROM product_variants WHERE productId = :productId")
    suspend fun getVariantsForProductSync(productId: Long): List<ProductVariantEntity>

    @Query("SELECT * FROM product_variants WHERE id = :id")
    suspend fun getVariantById(id: Long): ProductVariantEntity?

    @Query("SELECT * FROM product_variants ORDER BY variantCode ASC")
    fun getAllVariants(): Flow<List<ProductVariantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(variant: ProductVariantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(variants: List<ProductVariantEntity>)

    @Update
    suspend fun update(variant: ProductVariantEntity)

    @Query("UPDATE product_variants SET unitPrice = :newPrice WHERE id = :variantId")
    suspend fun updatePrice(variantId: Long, newPrice: Double)

    @Delete
    suspend fun delete(variant: ProductVariantEntity)

    @Query("DELETE FROM product_variants")
    suspend fun deleteAll()
}

@Dao
interface ProductImageDao {
    @Query("SELECT * FROM product_images WHERE productId = :productId ORDER BY displayOrder ASC, id ASC")
    fun getImagesForProduct(productId: Long): Flow<List<ProductImageEntity>>

    @Query("SELECT * FROM product_images WHERE productId = :productId ORDER BY displayOrder ASC, id ASC")
    suspend fun getImagesForProductSync(productId: Long): List<ProductImageEntity>

    @Query("SELECT * FROM product_images WHERE productId = :productId AND imageRole = 'PRIMARY' LIMIT 1")
    suspend fun getPrimaryImageForProduct(productId: Long): ProductImageEntity?

    @Query("SELECT * FROM product_images")
    suspend fun getAllImagesSync(): List<ProductImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(image: ProductImageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<ProductImageEntity>)

    @Query("UPDATE product_images SET imageRole = 'GALLERY' WHERE productId = :productId")
    suspend fun clearPrimaryStatus(productId: Long)

    @Delete
    suspend fun delete(image: ProductImageEntity)

    @Query("DELETE FROM product_images WHERE localRelativePath = :path")
    suspend fun deleteByPath(path: String)

    @Query("DELETE FROM product_images")
    suspend fun deleteAll()
}

@Dao
interface SpecificationDao {
    @Query("SELECT * FROM product_specifications WHERE productId = :productId ORDER BY displayOrder ASC, id ASC")
    fun getSpecsForProduct(productId: Long): Flow<List<ProductSpecificationEntity>>

    @Query("SELECT * FROM product_specifications WHERE productId = :productId ORDER BY displayOrder ASC, id ASC")
    suspend fun getSpecsForProductSync(productId: Long): List<ProductSpecificationEntity>

    @Query("SELECT * FROM product_specifications")
    suspend fun getAllSpecsSync(): List<ProductSpecificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(spec: ProductSpecificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(specs: List<ProductSpecificationEntity>)

    @Query("DELETE FROM product_specifications WHERE productId = :productId")
    suspend fun deleteForProduct(productId: Long)

    @Query("DELETE FROM product_specifications")
    suspend fun deleteAll()
}

@Dao
interface QuotationDao {
    @Query("SELECT * FROM quotations ORDER BY updatedAt DESC")
    fun getAllQuotations(): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations ORDER BY updatedAt DESC")
    suspend fun getAllQuotationsSync(): List<QuotationEntity>

    @Query("SELECT * FROM quotations ORDER BY updatedAt DESC LIMIT :limit")
    fun getRecentQuotations(limit: Int): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE status = :status ORDER BY updatedAt DESC")
    fun getQuotationsByStatus(status: String): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE id = :id")
    suspend fun getQuotationById(id: Long): QuotationEntity?

    @Query("SELECT * FROM quotations WHERE id = :id")
    fun getQuotationByIdFlow(id: Long): Flow<QuotationEntity?>

    @Query("SELECT * FROM quotations WHERE status = 'DRAFT' ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getDraftQuotation(): QuotationEntity?

    @Query("SELECT * FROM quotations WHERE status = 'DRAFT' ORDER BY updatedAt DESC LIMIT 1")
    fun getDraftQuotationFlow(): Flow<QuotationEntity?>

    @Query("SELECT COUNT(*) FROM quotation_items WHERE productId = :productId")
    suspend fun countQuotationsUsingProduct(productId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(quotation: QuotationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotations(quotations: List<QuotationEntity>)

    @Update
    suspend fun updateQuotation(quotation: QuotationEntity)

    @Delete
    suspend fun deleteQuotation(quotation: QuotationEntity)

    @Query("SELECT * FROM quotation_items WHERE quotationId = :quotationId")
    fun getItemsForQuotation(quotationId: Long): Flow<List<QuotationItemEntity>>

    @Query("SELECT * FROM quotation_items WHERE quotationId = :quotationId")
    suspend fun getItemsForQuotationSync(quotationId: Long): List<QuotationItemEntity>

    @Query("SELECT * FROM quotation_items")
    suspend fun getAllQuotationItemsSync(): List<QuotationItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotationItem(item: QuotationItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotationItems(items: List<QuotationItemEntity>)

    @Update
    suspend fun updateQuotationItem(item: QuotationItemEntity)

    @Delete
    suspend fun deleteQuotationItem(item: QuotationItemEntity)

    @Query("DELETE FROM quotation_items WHERE quotationId = :quotationId")
    suspend fun clearItemsForQuotation(quotationId: Long)

    @Query("DELETE FROM quotation_items")
    suspend fun deleteAllQuotationItems()

    @Query("DELETE FROM quotations")
    suspend fun deleteAllQuotations()
}

@Dao
interface SiteVisitDao {
    @Query("SELECT * FROM site_visits ORDER BY visitDate DESC")
    fun getAllSiteVisits(): Flow<List<SiteVisitEntity>>

    @Query("SELECT * FROM site_visits ORDER BY visitDate DESC")
    suspend fun getAllSiteVisitsSync(): List<SiteVisitEntity>

    @Query("SELECT * FROM site_visits WHERE id = :id")
    suspend fun getSiteVisitById(id: Long): SiteVisitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(siteVisit: SiteVisitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(siteVisits: List<SiteVisitEntity>)

    @Update
    suspend fun update(siteVisit: SiteVisitEntity)

    @Delete
    suspend fun delete(siteVisit: SiteVisitEntity)

    @Query("DELETE FROM site_visits")
    suspend fun deleteAll()
}

@Dao
interface DamageRecordDao {
    @Query("SELECT * FROM damage_records ORDER BY createdAt DESC")
    fun getAllDamageRecords(): Flow<List<DamageRecordEntity>>

    @Query("SELECT * FROM damage_records ORDER BY createdAt DESC")
    suspend fun getAllDamageRecordsSync(): List<DamageRecordEntity>

    @Query("SELECT * FROM damage_records WHERE id = :id")
    suspend fun getDamageRecordById(id: Long): DamageRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: DamageRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<DamageRecordEntity>)

    @Update
    suspend fun update(record: DamageRecordEntity)

    @Delete
    suspend fun delete(record: DamageRecordEntity)

    @Query("DELETE FROM damage_records")
    suspend fun deleteAll()
}

@Dao
interface CompanySettingsDao {
    @Query("SELECT * FROM company_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<CompanySettingsEntity?>

    @Query("SELECT * FROM company_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsSync(): CompanySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: CompanySettingsEntity)

    @Query("DELETE FROM company_settings")
    suspend fun deleteAll()
}
