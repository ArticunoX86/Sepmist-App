package com.sepmist.app.data.repository

import com.sepmist.app.data.local.dao.CategoryDao
import com.sepmist.app.data.local.dao.MaterialDao
import com.sepmist.app.data.local.dao.ProductDao
import com.sepmist.app.data.local.dao.ProductImageDao
import com.sepmist.app.data.local.dao.QuotationDao
import com.sepmist.app.data.local.dao.SpecificationDao
import com.sepmist.app.data.local.dao.VariantDao
import com.sepmist.app.data.local.entity.ProductEntity
import com.sepmist.app.data.local.entity.ProductImageEntity
import com.sepmist.app.data.local.entity.ProductSpecificationEntity
import com.sepmist.app.data.local.entity.ProductVariantEntity
import com.sepmist.app.domain.model.ProductVariantWithMaterial
import com.sepmist.app.domain.model.ProductWithDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class ProductRepository(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val materialDao: MaterialDao,
    private val variantDao: VariantDao,
    private val imageDao: ProductImageDao,
    private val specDao: SpecificationDao,
    private val quotationDao: QuotationDao
) {

    fun getActiveProducts(): Flow<List<ProductWithDetails>> {
        return combine(
            productDao.getActiveProducts(),
            categoryDao.getAllCategories(),
            materialDao.getAllMaterials(),
            variantDao.getAllVariants()
        ) { products, categories, materials, allVariants ->
            val catMap = categories.associateBy { it.id }
            val matMap = materials.associateBy { it.id }

            products.map { product ->
                val pVariants = allVariants.filter { it.productId == product.id && it.activeStatus }
                    .map { ProductVariantWithMaterial(it, matMap[it.materialId]) }
                val pImages = imageDao.getImagesForProductSync(product.id)
                val pSpecs = specDao.getSpecsForProductSync(product.id)

                ProductWithDetails(
                    product = product,
                    category = catMap[product.categoryId],
                    defaultMaterial = matMap[product.defaultMaterialId],
                    variants = pVariants,
                    images = pImages,
                    specifications = pSpecs
                )
            }
        }
    }

    fun getAllProducts(): Flow<List<ProductWithDetails>> {
        return combine(
            productDao.getAllProducts(),
            categoryDao.getAllCategories(),
            materialDao.getAllMaterials(),
            variantDao.getAllVariants()
        ) { products, categories, materials, allVariants ->
            val catMap = categories.associateBy { it.id }
            val matMap = materials.associateBy { it.id }

            products.map { product ->
                val pVariants = allVariants.filter { it.productId == product.id }
                    .map { ProductVariantWithMaterial(it, matMap[it.materialId]) }
                val pImages = imageDao.getImagesForProductSync(product.id)
                val pSpecs = specDao.getSpecsForProductSync(product.id)

                ProductWithDetails(
                    product = product,
                    category = catMap[product.categoryId],
                    defaultMaterial = matMap[product.defaultMaterialId],
                    variants = pVariants,
                    images = pImages,
                    specifications = pSpecs
                )
            }
        }
    }

    fun getProductsByCategory(categoryId: Long): Flow<List<ProductWithDetails>> {
        return getActiveProducts().map { list ->
            list.filter { it.product.categoryId == categoryId }
        }
    }

    fun getProductWithDetails(productId: Long): Flow<ProductWithDetails?> {
        return productDao.getProductByIdFlow(productId).flatMapLatest { product ->
            if (product == null) {
                flowOf<ProductWithDetails?>(null)
            } else {
                combine(
                    categoryDao.getAllCategories(),
                    materialDao.getAllMaterials(),
                    variantDao.getVariantsForProduct(productId),
                    imageDao.getImagesForProduct(productId),
                    specDao.getSpecsForProduct(productId)
                ) { categories, materials, variants, images, specs ->
                    val cat = categories.firstOrNull { it.id == product.categoryId }
                    val matMap = materials.associateBy { it.id }
                    val variantsWithMat = variants.map { ProductVariantWithMaterial(it, matMap[it.materialId]) }

                    ProductWithDetails(
                        product = product,
                        category = cat,
                        defaultMaterial = matMap[product.defaultMaterialId],
                        variants = variantsWithMat,
                        images = images,
                        specifications = specs
                    )
                }
            }
        }
    }

    fun searchProducts(query: String): Flow<List<ProductWithDetails>> {
        return getActiveProducts().map { list ->
            if (query.isBlank()) return@map list
            val q = query.trim().lowercase()
            list.filter { item ->
                item.product.name.lowercase().contains(q) ||
                item.product.productCode.lowercase().contains(q) ||
                item.product.description.lowercase().contains(q) ||
                (item.category?.name?.lowercase()?.contains(q) == true) ||
                (item.defaultMaterial?.name?.lowercase()?.contains(q) == true) ||
                item.variants.any { it.variant.variantCode.lowercase().contains(q) || it.variant.dimensions.lowercase().contains(q) } ||
                item.specifications.any { it.specKey.lowercase().contains(q) || it.specValue.lowercase().contains(q) }
            }
        }
    }

    suspend fun saveProduct(
        product: ProductEntity,
        variants: List<ProductVariantEntity>,
        specs: List<ProductSpecificationEntity>,
        images: List<ProductImageEntity>
    ): Long {
        val productId = if (product.id > 0) {
            productDao.update(product.copy(updatedAt = System.currentTimeMillis()))
            product.id
        } else {
            productDao.insert(product)
        }

        // Update specs
        specDao.deleteForProduct(productId)
        specDao.insertAll(specs.map { it.copy(productId = productId) })

        // Update variants
        for (v in variants) {
            variantDao.insert(v.copy(productId = productId))
        }

        // Update images
        for (img in images) {
            imageDao.insert(img.copy(productId = productId))
        }

        return productId
    }

    suspend fun archiveProduct(productId: Long) {
        productDao.archiveProduct(productId)
    }

    suspend fun unarchiveProduct(productId: Long) {
        productDao.unarchiveProduct(productId)
    }

    suspend fun deleteProduct(productId: Long): Result<Unit> {
        val count = quotationDao.countQuotationsUsingProduct(productId)
        if (count > 0) {
            return Result.failure(IllegalStateException("Product is referenced in $count quotation records. You can archive this product, but cannot permanently delete it to preserve historical quotation integrity."))
        }
        val product = productDao.getProductById(productId)
        if (product != null) {
            productDao.delete(product)
        }
        return Result.success(Unit)
    }

    suspend fun updateVariantPrice(variantId: Long, newPrice: Double) {
        variantDao.updatePrice(variantId, newPrice)
    }

    suspend fun addProductImage(image: ProductImageEntity): Long {
        if (image.imageRole == "PRIMARY") {
            imageDao.clearPrimaryStatus(image.productId)
        }
        return imageDao.insert(image)
    }

    suspend fun deleteProductImage(image: ProductImageEntity) {
        imageDao.delete(image)
    }
}
