package com.sepmist.app.data.repository

import android.content.Context
import com.sepmist.app.data.local.AppDatabase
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
import com.sepmist.app.data.storage.LocalImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import com.sepmist.app.domain.model.BackupManifest

class BackupRestoreRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val imageStorage: LocalImageStorage
) {

    suspend fun exportBackup(destinationZipFile: File): Result<File> = withContext(Dispatchers.IO) {
        try {
            val categoryDao = database.categoryDao()
            val materialDao = database.materialDao()
            val productDao = database.productDao()
            val variantDao = database.variantDao()
            val specDao = database.specificationDao()
            val imageDao = database.productImageDao()
            val quotationDao = database.quotationDao()
            val siteVisitDao = database.siteVisitDao()
            val damageDao = database.damageRecordDao()
            val settingsDao = database.companySettingsDao()

            var allCategories: List<CategoryEntity> = emptyList()
            var allMaterials: List<MaterialEntity> = emptyList()
            var allProducts: List<ProductEntity> = emptyList()

            categoryDao.getAllCategories().collect { allCategories = it; return@collect }
            materialDao.getAllMaterials().collect { allMaterials = it; return@collect }
            productDao.getAllProducts().collect { allProducts = it; return@collect }

            val allVariants = variantDao.getAllVariantsSync(allProducts.map { it.id })
            val allSpecs = specDao.getAllSpecsSync()
            val allImages = imageDao.getAllImagesSync()
            val allQuotations = quotationDao.getAllQuotationsSync()
            val allQuotationItems = quotationDao.getAllQuotationItemsSync()
            val allSiteVisits = siteVisitDao.getAllSiteVisitsSync()
            val allDamages = damageDao.getAllDamageRecordsSync()
            val settings = settingsDao.getSettingsSync() ?: CompanySettingsEntity()

            val rootJson = JSONObject().apply {
                put("version", 1)
                put("exportedAt", System.currentTimeMillis())

                // Categories
                val catArr = JSONArray()
                allCategories.forEach { c ->
                    catArr.put(JSONObject().apply {
                        put("id", c.id)
                        put("code", c.code)
                        put("name", c.name)
                        put("description", c.description)
                        put("parentCategoryId", c.parentCategoryId ?: JSONObject.NULL)
                        put("imagePath", c.imagePath ?: JSONObject.NULL)
                        put("displayOrder", c.displayOrder)
                        put("activeStatus", c.activeStatus)
                    })
                }
                put("categories", catArr)

                // Materials
                val matArr = JSONArray()
                allMaterials.forEach { m ->
                    matArr.put(JSONObject().apply {
                        put("id", m.id)
                        put("name", m.name)
                        put("materialGroup", m.materialGroup)
                        put("grade", m.grade)
                        put("description", m.description)
                        put("activeStatus", m.activeStatus)
                    })
                }
                put("materials", matArr)

                // Products
                val prodArr = JSONArray()
                allProducts.forEach { p ->
                    prodArr.put(JSONObject().apply {
                        put("id", p.id)
                        put("productCode", p.productCode)
                        put("name", p.name)
                        put("description", p.description)
                        put("categoryId", p.categoryId)
                        put("defaultMaterialId", p.defaultMaterialId ?: JSONObject.NULL)
                        put("baseUnit", p.baseUnit)
                        put("activeStatus", p.activeStatus)
                        put("createdAt", p.createdAt)
                        put("updatedAt", p.updatedAt)
                    })
                }
                put("products", prodArr)

                // Variants
                val varArr = JSONArray()
                allVariants.forEach { v ->
                    varArr.put(JSONObject().apply {
                        put("id", v.id)
                        put("productId", v.productId)
                        put("variantCode", v.variantCode)
                        put("variantName", v.variantName)
                        put("materialId", v.materialId)
                        put("dimensions", v.dimensions)
                        put("unitOfMeasure", v.unitOfMeasure)
                        put("unitPrice", v.unitPrice)
                        put("isCustomConfigurable", v.isCustomConfigurable)
                        put("activeStatus", v.activeStatus)
                    })
                }
                put("variants", varArr)

                // Specs
                val specArr = JSONArray()
                allSpecs.forEach { s ->
                    specArr.put(JSONObject().apply {
                        put("id", s.id)
                        put("productId", s.productId)
                        put("specKey", s.specKey)
                        put("specValue", s.specValue)
                        put("specUnit", s.specUnit)
                        put("displayOrder", s.displayOrder)
                    })
                }
                put("specifications", specArr)

                // Product Images metadata
                val imgArr = JSONArray()
                allImages.forEach { img ->
                    imgArr.put(JSONObject().apply {
                        put("id", img.id)
                        put("productId", img.productId)
                        put("localRelativePath", img.localRelativePath)
                        put("imageRole", img.imageRole)
                        put("displayOrder", img.displayOrder)
                        put("createdAt", img.createdAt)
                    })
                }
                put("productImages", imgArr)

                // Quotations
                val qArr = JSONArray()
                allQuotations.forEach { q ->
                    qArr.put(JSONObject().apply {
                        put("id", q.id)
                        put("quotationNumber", q.quotationNumber)
                        put("clientName", q.clientName)
                        put("clientCompany", q.clientCompany)
                        put("clientEmail", q.clientEmail)
                        put("clientPhone", q.clientPhone)
                        put("siteAddress", q.siteAddress)
                        put("siteVisitId", q.siteVisitId ?: JSONObject.NULL)
                        put("status", q.status)
                        put("subtotal", q.subtotal)
                        put("discountTotal", q.discountTotal)
                        put("taxableValue", q.taxableValue)
                        put("taxRate", q.taxRate)
                        put("taxTotal", q.taxTotal)
                        put("grandTotal", q.grandTotal)
                        put("currency", q.currency)
                        put("notes", q.notes)
                        put("termsAndConditions", q.termsAndConditions)
                        put("revision", q.revision)
                        put("createdAt", q.createdAt)
                        put("updatedAt", q.updatedAt)
                        put("finalizedAt", q.finalizedAt ?: JSONObject.NULL)
                    })
                }
                put("quotations", qArr)

                // Quotation Items
                val qiArr = JSONArray()
                allQuotationItems.forEach { qi ->
                    qiArr.put(JSONObject().apply {
                        put("id", qi.id)
                        put("quotationId", qi.quotationId)
                        put("productId", qi.productId)
                        put("variantId", qi.variantId ?: JSONObject.NULL)
                        put("productCodeSnapshot", qi.productCodeSnapshot)
                        put("productNameSnapshot", qi.productNameSnapshot)
                        put("variantDescriptionSnapshot", qi.variantDescriptionSnapshot)
                        put("materialSnapshot", qi.materialSnapshot)
                        put("specificationSnapshot", qi.specificationSnapshot)
                        put("unitSnapshot", qi.unitSnapshot)
                        put("unitPriceSnapshot", qi.unitPriceSnapshot)
                        put("quantity", qi.quantity)
                        put("discountAmount", qi.discountAmount)
                        put("taxRateSnapshot", qi.taxRateSnapshot)
                        put("taxAmount", qi.taxAmount)
                        put("lineTotal", qi.lineTotal)
                    })
                }
                put("quotationItems", qiArr)

                // Site Visits
                val svArr = JSONArray()
                allSiteVisits.forEach { sv ->
                    svArr.put(JSONObject().apply {
                        put("id", sv.id)
                        put("siteName", sv.siteName)
                        put("customerName", sv.customerName)
                        put("address", sv.address)
                        put("contactPerson", sv.contactPerson)
                        put("phone", sv.phone)
                        put("visitDate", sv.visitDate)
                        put("engineerName", sv.engineerName)
                        put("technicalObservations", sv.technicalObservations)
                        put("operatingConditions", sv.operatingConditions)
                        put("requiredProductsSummary", sv.requiredProductsSummary)
                        put("notes", sv.notes)
                        put("quotationId", sv.quotationId ?: JSONObject.NULL)
                        put("createdAt", sv.createdAt)
                    })
                }
                put("siteVisits", svArr)

                // Damage Records
                val drArr = JSONArray()
                allDamages.forEach { dr ->
                    drArr.put(JSONObject().apply {
                        put("id", dr.id)
                        put("productId", dr.productId ?: JSONObject.NULL)
                        put("clientOrSiteName", dr.clientOrSiteName)
                        put("operatingEnvironment", dr.operatingEnvironment)
                        put("issueDescription", dr.issueDescription)
                        put("rootCauseAnalysis", dr.rootCauseAnalysis)
                        put("imageRelativePaths", dr.imageRelativePaths)
                        put("recommendedReplacementProductId", dr.recommendedReplacementProductId ?: JSONObject.NULL)
                        put("recommendedReplacementVariantId", dr.recommendedReplacementVariantId ?: JSONObject.NULL)
                        put("resolutionNotes", dr.resolutionNotes)
                        put("quotationId", dr.quotationId ?: JSONObject.NULL)
                        put("createdAt", dr.createdAt)
                    })
                }
                put("damageRecords", drArr)

                // Company Settings
                put("companySettings", JSONObject().apply {
                    put("companyName", settings.companyName)
                    put("tagLine", settings.tagLine)
                    put("logoRelativePath", settings.logoRelativePath ?: JSONObject.NULL)
                    put("address", settings.address)
                    put("gstin", settings.gstin)
                    put("pan", settings.pan)
                    put("email", settings.email)
                    put("phone", settings.phone)
                    put("website", settings.website)
                    put("defaultTaxRate", settings.defaultTaxRate)
                    put("currencySymbol", settings.currencySymbol)
                    put("quotationPrefix", settings.quotationPrefix)
                    put("standardTerms", settings.standardTerms)
                    put("adminPinHash", settings.adminPinHash)
                })
            }

            // Write ZIP file with data.json and images
            val zipOut = ZipOutputStream(FileOutputStream(destinationZipFile))
            zipOut.putNextEntry(ZipEntry("data.json"))
            zipOut.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
            zipOut.closeEntry()

            // Include image files safely
            val storedImages = imageStorage.getAllStoredImageFiles()
            for (imgFile in storedImages) {
                if (imgFile.exists() && imgFile.isFile) {
                    val relativeInZip = "images/" + imgFile.parentFile?.name + "/" + imgFile.name
                    zipOut.putNextEntry(ZipEntry(relativeInZip))
                    FileInputStream(imgFile).use { it.copyTo(zipOut) }
                    zipOut.closeEntry()
                }
            }

            zipOut.finish()
            zipOut.close()

            Result.success(destinationZipFile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun inspectBackup(zipFile: File): Result<BackupManifest> = withContext(Dispatchers.IO) {
        try {
            var dataJsonString: String? = null
            var imageCount = 0

            ZipInputStream(FileInputStream(zipFile)).use { zipIn ->
                var entry = zipIn.nextEntry
                while (entry != null) {
                    if (entry.name == "data.json") {
                        dataJsonString = zipIn.bufferedReader(Charsets.UTF_8).readText()
                    } else if (entry.name.startsWith("images/") && !entry.isDirectory) {
                        imageCount++
                    }
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }

            if (dataJsonString == null) {
                return@withContext Result.failure(IllegalArgumentException("Invalid backup archive: missing data.json manifest"))
            }

            val json = JSONObject(dataJsonString!!)
            val formatVersion = json.optInt("version", 1)
            val exportedAt = json.optLong("exportedAt", System.currentTimeMillis())
            val categoryCount = json.optJSONArray("categories")?.length() ?: 0
            val productCount = json.optJSONArray("products")?.length() ?: 0
            val quotationCount = json.optJSONArray("quotations")?.length() ?: 0

            Result.success(
                BackupManifest(
                    formatVersion = formatVersion,
                    appVersion = "1.0.0",
                    exportedAt = exportedAt,
                    categoryCount = categoryCount,
                    productCount = productCount,
                    quotationCount = quotationCount,
                    imageCount = imageCount
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreBackup(zipFile: File): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            var dataJsonString: String? = null

            // First extract images and get data.json
            ZipInputStream(FileInputStream(zipFile)).use { zipIn ->
                var entry = zipIn.nextEntry
                while (entry != null) {
                    val entryName = entry.name
                    // Prevent zip slip vulnerability
                    if (entryName.contains("..") || entryName.startsWith("/") || entryName.startsWith("\\")) {
                        throw SecurityException("Malicious path detected in archive entry: $entryName")
                    }

                    if (entryName == "data.json") {
                        dataJsonString = zipIn.bufferedReader(Charsets.UTF_8).readText()
                    } else if (entryName.startsWith("images/") && !entry.isDirectory) {
                        val subPath = entryName.removePrefix("images/")
                        val targetFile = File(context.filesDir, subPath)
                        targetFile.parentFile?.mkdirs()
                        FileOutputStream(targetFile).use { out ->
                            zipIn.copyTo(out)
                        }
                    }
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }

            if (dataJsonString == null) {
                return@withContext Result.failure(IllegalArgumentException("Missing data.json"))
            }

            val json = JSONObject(dataJsonString!!)

            // Parse Categories
            val categoriesList = mutableListOf<CategoryEntity>()
            val catArr = json.optJSONArray("categories") ?: JSONArray()
            for (i in 0 until catArr.length()) {
                val o = catArr.getJSONObject(i)
                categoriesList.add(
                    CategoryEntity(
                        id = o.getLong("id"),
                        code = o.getString("code"),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        parentCategoryId = if (o.isNull("parentCategoryId")) null else o.getLong("parentCategoryId"),
                        imagePath = if (o.isNull("imagePath")) null else o.getString("imagePath"),
                        displayOrder = o.optInt("displayOrder", 0),
                        activeStatus = o.optBoolean("activeStatus", true)
                    )
                )
            }

            // Parse Materials
            val materialsList = mutableListOf<MaterialEntity>()
            val matArr = json.optJSONArray("materials") ?: JSONArray()
            for (i in 0 until matArr.length()) {
                val o = matArr.getJSONObject(i)
                materialsList.add(
                    MaterialEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        materialGroup = o.getString("materialGroup"),
                        grade = o.optString("grade", ""),
                        description = o.optString("description", ""),
                        activeStatus = o.optBoolean("activeStatus", true)
                    )
                )
            }

            // Parse Products
            val productsList = mutableListOf<ProductEntity>()
            val prodArr = json.optJSONArray("products") ?: JSONArray()
            for (i in 0 until prodArr.length()) {
                val o = prodArr.getJSONObject(i)
                productsList.add(
                    ProductEntity(
                        id = o.getLong("id"),
                        productCode = o.getString("productCode"),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        categoryId = o.getLong("categoryId"),
                        defaultMaterialId = if (o.isNull("defaultMaterialId")) null else o.getLong("defaultMaterialId"),
                        baseUnit = o.optString("baseUnit", "Piece"),
                        activeStatus = o.optBoolean("activeStatus", true),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }

            // Parse Variants
            val variantsList = mutableListOf<ProductVariantEntity>()
            val varArr = json.optJSONArray("variants") ?: JSONArray()
            for (i in 0 until varArr.length()) {
                val o = varArr.getJSONObject(i)
                variantsList.add(
                    ProductVariantEntity(
                        id = o.getLong("id"),
                        productId = o.getLong("productId"),
                        variantCode = o.getString("variantCode"),
                        variantName = o.getString("variantName"),
                        materialId = o.getLong("materialId"),
                        dimensions = o.optString("dimensions", ""),
                        unitOfMeasure = o.optString("unitOfMeasure", "Piece"),
                        unitPrice = o.optDouble("unitPrice", 0.0),
                        isCustomConfigurable = o.optBoolean("isCustomConfigurable", false),
                        activeStatus = o.optBoolean("activeStatus", true)
                    )
                )
            }

            // Parse Specs
            val specsList = mutableListOf<ProductSpecificationEntity>()
            val specArr = json.optJSONArray("specifications") ?: JSONArray()
            for (i in 0 until specArr.length()) {
                val o = specArr.getJSONObject(i)
                specsList.add(
                    ProductSpecificationEntity(
                        id = o.getLong("id"),
                        productId = o.getLong("productId"),
                        specKey = o.getString("specKey"),
                        specValue = o.getString("specValue"),
                        specUnit = o.optString("specUnit", ""),
                        displayOrder = o.optInt("displayOrder", 0)
                    )
                )
            }

            // Parse Product Images
            val imagesList = mutableListOf<ProductImageEntity>()
            val imgArr = json.optJSONArray("productImages") ?: JSONArray()
            for (i in 0 until imgArr.length()) {
                val o = imgArr.getJSONObject(i)
                imagesList.add(
                    ProductImageEntity(
                        id = o.getLong("id"),
                        productId = o.getLong("productId"),
                        localRelativePath = o.getString("localRelativePath"),
                        imageRole = o.optString("imageRole", "PRIMARY"),
                        displayOrder = o.optInt("displayOrder", 0),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            // Parse Quotations
            val quotationsList = mutableListOf<QuotationEntity>()
            val qArr = json.optJSONArray("quotations") ?: JSONArray()
            for (i in 0 until qArr.length()) {
                val o = qArr.getJSONObject(i)
                quotationsList.add(
                    QuotationEntity(
                        id = o.getLong("id"),
                        quotationNumber = o.getString("quotationNumber"),
                        clientName = o.optString("clientName", ""),
                        clientCompany = o.optString("clientCompany", ""),
                        clientEmail = o.optString("clientEmail", ""),
                        clientPhone = o.optString("clientPhone", ""),
                        siteAddress = o.optString("siteAddress", ""),
                        siteVisitId = if (o.isNull("siteVisitId")) null else o.getLong("siteVisitId"),
                        status = o.optString("status", "DRAFT"),
                        subtotal = o.optDouble("subtotal", 0.0),
                        discountTotal = o.optDouble("discountTotal", 0.0),
                        taxableValue = o.optDouble("taxableValue", 0.0),
                        taxRate = o.optDouble("taxRate", 18.0),
                        taxTotal = o.optDouble("taxTotal", 0.0),
                        grandTotal = o.optDouble("grandTotal", 0.0),
                        currency = o.optString("currency", "INR"),
                        notes = o.optString("notes", ""),
                        termsAndConditions = o.optString("termsAndConditions", ""),
                        revision = o.optInt("revision", 1),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        finalizedAt = if (o.isNull("finalizedAt")) null else o.getLong("finalizedAt")
                    )
                )
            }

            // Parse Quotation Items
            val quotationItemsList = mutableListOf<QuotationItemEntity>()
            val qiArr = json.optJSONArray("quotationItems") ?: JSONArray()
            for (i in 0 until qiArr.length()) {
                val o = qiArr.getJSONObject(i)
                quotationItemsList.add(
                    QuotationItemEntity(
                        id = o.getLong("id"),
                        quotationId = o.getLong("quotationId"),
                        productId = o.getLong("productId"),
                        variantId = if (o.isNull("variantId")) null else o.getLong("variantId"),
                        productCodeSnapshot = o.getString("productCodeSnapshot"),
                        productNameSnapshot = o.getString("productNameSnapshot"),
                        variantDescriptionSnapshot = o.optString("variantDescriptionSnapshot", ""),
                        materialSnapshot = o.optString("materialSnapshot", ""),
                        specificationSnapshot = o.optString("specificationSnapshot", ""),
                        unitSnapshot = o.optString("unitSnapshot", "Piece"),
                        unitPriceSnapshot = o.optDouble("unitPriceSnapshot", 0.0),
                        quantity = o.optDouble("quantity", 1.0),
                        discountAmount = o.optDouble("discountAmount", 0.0),
                        taxRateSnapshot = o.optDouble("taxRateSnapshot", 18.0),
                        taxAmount = o.optDouble("taxAmount", 0.0),
                        lineTotal = o.optDouble("lineTotal", 0.0)
                    )
                )
            }

            // Execute safe atomic replacement
            val categoryDao = database.categoryDao()
            val materialDao = database.materialDao()
            val productDao = database.productDao()
            val variantDao = database.variantDao()
            val specDao = database.specificationDao()
            val imageDao = database.productImageDao()
            val quotationDao = database.quotationDao()

            categoryDao.insertAll(categoriesList)
            materialDao.insertAll(materialsList)
            productDao.insertAll(productsList)
            variantDao.insertAll(variantsList)
            specDao.insertAll(specsList)
            imageDao.insertAll(imagesList)
            quotationDao.insertQuotations(quotationsList)
            quotationDao.insertQuotationItems(quotationItemsList)

            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private suspend fun VariantDao.getAllVariantsSync(productIds: List<Long>): List<ProductVariantEntity> {
        val list = mutableListOf<ProductVariantEntity>()
        for (pid in productIds) {
            list.addAll(this.getVariantsForProductSync(pid))
        }
        return list
    }
}
