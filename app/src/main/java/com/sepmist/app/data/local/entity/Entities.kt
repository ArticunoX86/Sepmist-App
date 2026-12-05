package com.sepmist.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["parentCategoryId"]), Index(value = ["code"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val name: String,
    val description: String = "",
    val parentCategoryId: Long? = null,
    val imagePath: String? = null,
    val displayOrder: Int = 0,
    val activeStatus: Boolean = true
)

@Entity(
    tableName = "materials",
    indices = [Index(value = ["name"], unique = true)]
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val materialGroup: String, // METALLIC, NON_METALLIC, CERAMIC, etc.
    val grade: String = "",
    val description: String = "",
    val activeStatus: Boolean = true
)

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["categoryId"]), Index(value = ["productCode"], unique = true)]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productCode: String,
    val name: String,
    val description: String = "",
    val categoryId: Long,
    val defaultMaterialId: Long? = null,
    val baseUnit: String = "Piece",
    val activeStatus: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_variants",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaterialEntity::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["productId"]), Index(value = ["materialId"]), Index(value = ["variantCode"], unique = true)]
)
data class ProductVariantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val variantCode: String,
    val variantName: String,
    val materialId: Long,
    val dimensions: String = "",
    val unitOfMeasure: String = "Piece",
    val unitPrice: Double = 0.0,
    val isCustomConfigurable: Boolean = false,
    val activeStatus: Boolean = true
)

@Entity(
    tableName = "product_images",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class ProductImageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val localRelativePath: String,
    val imageRole: String = "PRIMARY", // PRIMARY, GALLERY, SPECIFICATION
    val displayOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_specifications",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class ProductSpecificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val specKey: String,
    val specValue: String,
    val specUnit: String = "",
    val displayOrder: Int = 0
)

@Entity(
    tableName = "quotations",
    indices = [Index(value = ["quotationNumber"], unique = true), Index(value = ["status"])]
)
data class QuotationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val quotationNumber: String,
    val clientName: String = "",
    val clientCompany: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val siteAddress: String = "",
    val siteVisitId: Long? = null,
    val status: String = "DRAFT", // DRAFT, FINALIZED, SENT, ACCEPTED, REJECTED, CANCELLED
    val subtotal: Double = 0.0,
    val discountTotal: Double = 0.0,
    val taxableValue: Double = 0.0,
    val taxRate: Double = 18.0,
    val taxTotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val currency: String = "INR",
    val notes: String = "",
    val termsAndConditions: String = "",
    val revision: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val finalizedAt: Long? = null
)

@Entity(
    tableName = "quotation_items",
    foreignKeys = [
        ForeignKey(
            entity = QuotationEntity::class,
            parentColumns = ["id"],
            childColumns = ["quotationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quotationId"]), Index(value = ["productId"])]
)
data class QuotationItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val quotationId: Long,
    val productId: Long,
    val variantId: Long? = null,
    val productCodeSnapshot: String,
    val productNameSnapshot: String,
    val variantDescriptionSnapshot: String,
    val materialSnapshot: String,
    val specificationSnapshot: String = "",
    val unitSnapshot: String = "Piece",
    val unitPriceSnapshot: Double = 0.0,
    val quantity: Double = 1.0,
    val discountAmount: Double = 0.0,
    val taxRateSnapshot: Double = 18.0,
    val taxAmount: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Entity(
    tableName = "site_visits",
    indices = [Index(value = ["createdAt"])]
)
data class SiteVisitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val siteName: String,
    val customerName: String,
    val address: String = "",
    val contactPerson: String = "",
    val phone: String = "",
    val visitDate: Long = System.currentTimeMillis(),
    val engineerName: String = "",
    val technicalObservations: String = "",
    val operatingConditions: String = "",
    val requiredProductsSummary: String = "",
    val notes: String = "",
    val quotationId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "damage_records",
    indices = [Index(value = ["productId"]), Index(value = ["createdAt"])]
)
data class DamageRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long? = null,
    val clientOrSiteName: String,
    val operatingEnvironment: String = "",
    val issueDescription: String,
    val rootCauseAnalysis: String = "",
    val imageRelativePaths: String = "", // Comma-separated or JSON list
    val recommendedReplacementProductId: Long? = null,
    val recommendedReplacementVariantId: Long? = null,
    val resolutionNotes: String = "",
    val quotationId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "company_settings")
data class CompanySettingsEntity(
    @PrimaryKey
    val id: Long = 1,
    val companyName: String = "SepMist Separation Technologies Ltd.",
    val tagLine: String = "High-Performance Mist Eliminators & Mass Transfer Internals",
    val logoRelativePath: String? = null,
    val address: String = "Gat No. 124, Chakan Industrial Area, Phase II, Pune - 410501, Maharashtra, India",
    val gstin: String = "27AAACS8765Q1Z2",
    val pan: String = "AAACS8765Q",
    val email: String = "quotes@sepmist.com",
    val phone: String = "+91 98220 54321 / 02135-256789",
    val website: String = "www.sepmist.com",
    val defaultTaxRate: Double = 18.0,
    val currencySymbol: String = "₹",
    val quotationPrefix: String = "SM-QT",
    val standardTerms: String = "1. Validity: Quotation valid for 30 days from issue.\n2. Prices: Ex-Works Pune, freight & insurance extra.\n3. Delivery: 3-4 weeks from formal purchase order.\n4. Payment Terms: 30% advance, balance against proforma.\n5. Warranty: 18 months from dispatch against manufacturing defects.\n6. Taxes: Applicable GST extra as noted.",
    val adminPinHash: String = "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4" // default PIN "1234" SHA-256
)
