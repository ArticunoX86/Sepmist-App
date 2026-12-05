package com.sepmist.app.domain.model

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
import java.math.BigDecimal

data class ProductVariantWithMaterial(
    val variant: ProductVariantEntity,
    val material: MaterialEntity?
)

data class ProductWithDetails(
    val product: ProductEntity,
    val category: CategoryEntity?,
    val defaultMaterial: MaterialEntity?,
    val variants: List<ProductVariantWithMaterial> = emptyList(),
    val images: List<ProductImageEntity> = emptyList(),
    val specifications: List<ProductSpecificationEntity> = emptyList()
) {
    val primaryImage: ProductImageEntity?
        get() = images.firstOrNull { it.imageRole == "PRIMARY" } ?: images.firstOrNull()

    val displayPriceRange: String
        get() {
            if (variants.isEmpty()) return "Contact for quote"
            val min = variants.minOf { it.variant.unitPrice }
            val max = variants.maxOf { it.variant.unitPrice }
            return if (min == max) {
                "₹ %,.0f".format(min)
            } else {
                "₹ %,.0f - ₹ %,.0f".format(min, max)
            }
        }
}

data class QuotationWithItems(
    val quotation: QuotationEntity,
    val items: List<QuotationItemEntity>
)

data class CategoryTreeItem(
    val category: CategoryEntity,
    val children: List<CategoryTreeItem> = emptyList(),
    val productCount: Int = 0
)

data class PricingBreakdown(
    val subtotal: BigDecimal,
    val discountTotal: BigDecimal,
    val taxableValue: BigDecimal,
    val taxRate: BigDecimal,
    val cgstAmount: BigDecimal,
    val sgstAmount: BigDecimal,
    val igstAmount: BigDecimal,
    val isInterstate: Boolean,
    val taxTotal: BigDecimal,
    val grandTotal: BigDecimal,
    val grandTotalInWords: String = ""
)

data class DamageRecordWithDetails(
    val record: DamageRecordEntity,
    val product: ProductEntity?,
    val replacementProduct: ProductEntity?,
    val replacementVariant: ProductVariantEntity?
)

data class SiteVisitWithQuotation(
    val siteVisit: SiteVisitEntity,
    val quotation: QuotationEntity?
)

data class BackupManifest(
    val formatVersion: Int,
    val appVersion: String,
    val exportedAt: Long,
    val categoryCount: Int,
    val productCount: Int,
    val quotationCount: Int,
    val imageCount: Int
)
