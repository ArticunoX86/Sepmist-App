package com.sepmist.app.data.local

import com.sepmist.app.data.local.entity.CategoryEntity
import com.sepmist.app.data.local.entity.CompanySettingsEntity
import com.sepmist.app.data.local.entity.MaterialEntity
import com.sepmist.app.data.local.entity.ProductEntity
import com.sepmist.app.data.local.entity.ProductImageEntity
import com.sepmist.app.data.local.entity.ProductSpecificationEntity
import com.sepmist.app.data.local.entity.ProductVariantEntity

object InitialDataSeeder {

    suspend fun seedInitialData(database: AppDatabase) {
        val categoryDao = database.categoryDao()
        val materialDao = database.materialDao()
        val productDao = database.productDao()
        val variantDao = database.variantDao()
        val specDao = database.specificationDao()
        val settingsDao = database.companySettingsDao()

        // 1. Company Settings
        if (settingsDao.getSettingsSync() == null) {
            settingsDao.insertOrUpdate(CompanySettingsEntity())
        }

        // 2. Materials
        val matSS316LId = materialDao.insert(
            MaterialEntity(
                name = "SS 316L",
                materialGroup = "METALLIC",
                grade = "AISI 316L (EN 1.4404)",
                description = "Low carbon molybdenum-bearing austenitic stainless steel with superior corrosion resistance against chlorides and sour media."
            )
        )
        val matSS304Id = materialDao.insert(
            MaterialEntity(
                name = "SS 304",
                materialGroup = "METALLIC",
                grade = "AISI 304 (EN 1.4301)",
                description = "Standard 18/8 austenitic stainless steel suitable for clean water, non-corrosive hydrocarbons and general service."
            )
        )
        val matPPId = materialDao.insert(
            MaterialEntity(
                name = "Polypropylene (PP)",
                materialGroup = "NON_METALLIC",
                grade = "Virgin Homopolymer PP-H",
                description = "Lightweight, highly inert polymer resistant to strong mineral acids and alkalis up to 90°C."
            )
        )
        val matPVDFId = materialDao.insert(
            MaterialEntity(
                name = "PVDF / PTFE",
                materialGroup = "NON_METALLIC",
                grade = "Fluoropolymer",
                description = "Engineered fluoropolymer for aggressive halogens, chlorinated organics and continuous operating temps up to 140°C."
            )
        )
        val matCeramicId = materialDao.insert(
            MaterialEntity(
                name = "Ceramic",
                materialGroup = "CERAMIC",
                grade = "Chemical Porcelain / Alumina",
                description = "Dense, acid-proof technical ceramic with near-zero porosity for severe sulfuric acid and high-temperature thermal towers."
            )
        )
        val matCPVCId = materialDao.insert(
            MaterialEntity(
                name = "CPVC",
                materialGroup = "NON_METALLIC",
                grade = "Chlorinated PVC",
                description = "Chlorinated polyvinyl chloride with enhanced temperature rating up to 100°C for corrosive wet chemical scrubbers."
            )
        )
        val matHastelloyId = materialDao.insert(
            MaterialEntity(
                name = "Hastelloy C-276",
                materialGroup = "SPECIAL_ALLOY",
                grade = "UNS N10276 (DIN 2.4819)",
                description = "Nickel-molybdenum-chromium superalloy with exceptional resistance to wet chlorine, hypochlorite and severe oxidizing environments."
            )
        )

        // 3. Category Hierarchy
        // Root: Finished Products
        val catFinishedId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_FINISHED",
                name = "Finished Products",
                description = "Complete industrial catalogue of mist eliminators, mass transfer internals, and tower packings.",
                parentCategoryId = null,
                displayOrder = 1
            )
        )

        // Level 1
        val catDemisterId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_DEMISTER",
                name = "Demister",
                description = "High efficiency droplet separation pads and knitted mesh internals.",
                parentCategoryId = catFinishedId,
                displayOrder = 1
            )
        )
        val catVaneId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_VANE",
                name = "Vane / Chevron Type",
                description = "Inertial separation vane packs designed for high-velocity gas flows and fouling slurry streams.",
                parentCategoryId = catFinishedId,
                displayOrder = 2
            )
        )
        val catRandomPackingId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_RANDOM_PACKING",
                name = "Random Packing",
                description = "High surface area dumped packing elements for absorption and distillation columns.",
                parentCategoryId = catFinishedId,
                displayOrder = 3
            )
        )
        val catMistEliminatorRelatedId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_RELATED_PACKING",
                name = "Mist Eliminator / Related Packing Products",
                description = "Specialized column packings, mist elimination media, and mass transfer rings.",
                parentCategoryId = catFinishedId,
                displayOrder = 4
            )
        )

        // Subcategories under Demister
        val catWireTypeId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_DEM_WIRE",
                name = "Wire Type",
                description = "Knitted mesh wire demisters with support grids.",
                parentCategoryId = catDemisterId,
                displayOrder = 1
            )
        )
        val catDemWireSSId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_DEM_WIRE_SS",
                name = "SS / Metallic",
                description = "Austenitic and duplex stainless steel knitted mesh demister pads.",
                parentCategoryId = catWireTypeId,
                displayOrder = 1
            )
        )
        val catDemWirePPId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_DEM_WIRE_PP",
                name = "PP / Non-metallic",
                description = "Polypropylene, PTFE, and polymer monofilament knitted mesh demisters.",
                parentCategoryId = catWireTypeId,
                displayOrder = 2
            )
        )

        // Subcategories under Vane
        val catVaneSSId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_VANE_SS",
                name = "SS / Metallic",
                description = "Stainless steel corrugated vane profile packs for high-capacity scrubbers.",
                parentCategoryId = catVaneId,
                displayOrder = 1
            )
        )
        val catVanePPId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_VANE_PP",
                name = "PP / Non-metallic",
                description = "Polypropylene and PVDF extruded chevron blade modules.",
                parentCategoryId = catVaneId,
                displayOrder = 2
            )
        )

        // Subcategories under Mist Eliminator / Related Packing Products
        val catPallRingId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_PALL_RING",
                name = "Pall Ring",
                description = "Open-wall cylindrical rings with internal contact fingers in metal and plastic.",
                parentCategoryId = catMistEliminatorRelatedId,
                displayOrder = 1
            )
        )
        val catIMTPId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_IMTP",
                name = "IMTP",
                description = "Intalox Metal Tower Packing for high-vacuum fractionators and chemical columns.",
                parentCategoryId = catMistEliminatorRelatedId,
                displayOrder = 2
            )
        )
        val catSaddleId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_SADDLE",
                name = "Saddle",
                description = "Ceramic and chemical porcelain saddles for severe acid service.",
                parentCategoryId = catMistEliminatorRelatedId,
                displayOrder = 3
            )
        )
        val catTelleretteId = categoryDao.insert(
            CategoryEntity(
                code = "CAT_TELLERETTE",
                name = "Tellerette",
                description = "Toroidal spiral helix packings for gas scrubbing and biological treatment.",
                parentCategoryId = catMistEliminatorRelatedId,
                displayOrder = 4
            )
        )

        // 4. Products & Specifications & Variants

        // PRODUCT 1: SS Knitted Wire Mesh Demister
        val p1Id = productDao.insert(
            ProductEntity(
                productCode = "DEM-SS-001",
                name = "Stainless Steel Wire Mesh Demister Pad",
                description = "High-efficiency knitted wire mesh demister pad engineered for separation of liquid entrainment down to 3 microns in gas/vapor streams. Standard style 431/931 mesh with 98.2% free volume, low pressure drop, and rigid SS 316L round bar support grids.",
                categoryId = catDemWireSSId,
                defaultMaterialId = matSS316LId,
                baseUnit = "Piece"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p1Id, specKey = "Wire Diameter", specValue = "0.28", specUnit = "mm", displayOrder = 1),
                ProductSpecificationEntity(productId = p1Id, specKey = "Bulk Density", specValue = "144", specUnit = "kg/m³", displayOrder = 2),
                ProductSpecificationEntity(productId = p1Id, specKey = "Free Voidage", specValue = "98.2", specUnit = "%", displayOrder = 3),
                ProductSpecificationEntity(productId = p1Id, specKey = "Specific Surface Area", specValue = "280", specUnit = "m²/m³", displayOrder = 4),
                ProductSpecificationEntity(productId = p1Id, specKey = "Max Operating Temp", specValue = "450", specUnit = "°C", displayOrder = 5),
                ProductSpecificationEntity(productId = p1Id, specKey = "Nominal Pressure Drop", specValue = "< 25", specUnit = "mm WC", displayOrder = 6)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p1Id, variantCode = "DEM-SS-001-D1000", variantName = "Dia 1000 mm x 150 mm Thk (SS 316L)", materialId = matSS316LId, dimensions = "Dia 1000 x 150 mm", unitOfMeasure = "Piece", unitPrice = 24500.0),
                ProductVariantEntity(productId = p1Id, variantCode = "DEM-SS-001-D1500", variantName = "Dia 1500 mm x 150 mm Thk (SS 316L)", materialId = matSS316LId, dimensions = "Dia 1500 x 150 mm", unitOfMeasure = "Piece", unitPrice = 48000.0),
                ProductVariantEntity(productId = p1Id, variantCode = "DEM-SS-001-D2000", variantName = "Dia 2000 mm x 150 mm Thk (SS 316L)", materialId = matSS316LId, dimensions = "Dia 2000 x 150 mm", unitOfMeasure = "Piece", unitPrice = 76500.0),
                ProductVariantEntity(productId = p1Id, variantCode = "DEM-SS-001-D1000-304", variantName = "Dia 1000 mm x 150 mm Thk (SS 304)", materialId = matSS304Id, dimensions = "Dia 1000 x 150 mm", unitOfMeasure = "Piece", unitPrice = 18500.0)
            )
        )

        // PRODUCT 2: PP Knitted Wire Mesh Demister
        val p2Id = productDao.insert(
            ProductEntity(
                productCode = "DEM-PP-002",
                name = "Polypropylene Knitted Mesh Mist Eliminator",
                description = "Corrosion-resistant PP monofilament knitted mesh demister for hydrochloric acid, chlorine gas, scrubbing towers, and wet FGD scrubbers. Welded polypropylene support grid frame prevents metallic contamination.",
                categoryId = catDemWirePPId,
                defaultMaterialId = matPPId,
                baseUnit = "Piece"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p2Id, specKey = "Monofilament Diameter", specValue = "0.35", specUnit = "mm", displayOrder = 1),
                ProductSpecificationEntity(productId = p2Id, specKey = "Bulk Density", specValue = "96", specUnit = "kg/m³", displayOrder = 2),
                ProductSpecificationEntity(productId = p2Id, specKey = "Free Voidage", specValue = "94.5", specUnit = "%", displayOrder = 3),
                ProductSpecificationEntity(productId = p2Id, specKey = "Operating Temp Limit", specValue = "90", specUnit = "°C", displayOrder = 4),
                ProductSpecificationEntity(productId = p2Id, specKey = "Grid Construction", specValue = "PP Flat Bar Grid", specUnit = "", displayOrder = 5)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p2Id, variantCode = "DEM-PP-002-D1200", variantName = "Dia 1200 mm x 150 mm Thk (PP)", materialId = matPPId, dimensions = "Dia 1200 x 150 mm", unitOfMeasure = "Piece", unitPrice = 14200.0),
                ProductVariantEntity(productId = p2Id, variantCode = "DEM-PP-002-D1800", variantName = "Dia 1800 mm x 150 mm Thk (PP)", materialId = matPPId, dimensions = "Dia 1800 x 150 mm", unitOfMeasure = "Piece", unitPrice = 29800.0)
            )
        )

        // PRODUCT 3: Metallic Chevron Vane Pack
        val p3Id = productDao.insert(
            ProductEntity(
                productCode = "VANE-SS-001",
                name = "Chevron / Vane Type Mist Eliminator Pack (Metallic)",
                description = "Heavy-duty zigzag profile chevron vane separator designed for high gas velocities (up to 5.5 m/s) with heavy liquid loading or fouling slurries. Eliminates clogging issues common in wire mesh pads.",
                categoryId = catVaneSSId,
                defaultMaterialId = matSS316LId,
                baseUnit = "Module"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p3Id, specKey = "Blade Pitch", specValue = "25", specUnit = "mm", displayOrder = 1),
                ProductSpecificationEntity(productId = p3Id, specKey = "Profile Geometry", specValue = "Double Pocket 3-Bend", specUnit = "", displayOrder = 2),
                ProductSpecificationEntity(productId = p3Id, specKey = "Blade Thickness", specValue = "1.2", specUnit = "mm", displayOrder = 3),
                ProductSpecificationEntity(productId = p3Id, specKey = "Face Velocity", specValue = "2.5 - 5.5", specUnit = "m/s", displayOrder = 4),
                ProductSpecificationEntity(productId = p3Id, specKey = "Liquid Handling", specValue = "High Liquid Flux (> 10 m³/m²·h)", specUnit = "", displayOrder = 5)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p3Id, variantCode = "VANE-SS-001-MOD1", variantName = "Module 1000 x 500 x 200 mm (SS 316L)", materialId = matSS316LId, dimensions = "1000 x 500 x 200 mm", unitOfMeasure = "Module", unitPrice = 38000.0),
                ProductVariantEntity(productId = p3Id, variantCode = "VANE-SS-001-MOD2", variantName = "Module 1200 x 600 x 200 mm (SS 316L)", materialId = matSS316LId, dimensions = "1200 x 600 x 200 mm", unitOfMeasure = "Module", unitPrice = 52000.0)
            )
        )

        // PRODUCT 4: PP Chevron Vane Module
        val p4Id = productDao.insert(
            ProductEntity(
                productCode = "VANE-PP-002",
                name = "Polypropylene Chevron Vane Blade Mist Eliminator",
                description = "Extruded virgin polypropylene chevron vane assembly with snap-in spacers and bottom drainage hooks. Ideal for chemical scrubbers, sulfuric acid plants, and marine exhaust scrubbers.",
                categoryId = catVanePPId,
                defaultMaterialId = matPPId,
                baseUnit = "Module"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p4Id, specKey = "Blade Pitch", specValue = "30", specUnit = "mm", displayOrder = 1),
                ProductSpecificationEntity(productId = p4Id, specKey = "Wall Thickness", specValue = "2.0", specUnit = "mm", displayOrder = 2),
                ProductSpecificationEntity(productId = p4Id, specKey = "Max Temperature", specValue = "85", specUnit = "°C", displayOrder = 3),
                ProductSpecificationEntity(productId = p4Id, specKey = "Housing Frame", specValue = "Polypropylene Box Frame", specUnit = "", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p4Id, variantCode = "VANE-PP-002-MOD1", variantName = "Module 1000 x 500 x 170 mm (PP)", materialId = matPPId, dimensions = "1000 x 500 x 170 mm", unitOfMeasure = "Module", unitPrice = 19500.0),
                ProductVariantEntity(productId = p4Id, variantCode = "VANE-PP-002-MOD2", variantName = "Module 1200 x 500 x 170 mm (PP)", materialId = matPPId, dimensions = "1200 x 500 x 170 mm", unitOfMeasure = "Module", unitPrice = 26000.0)
            )
        )

        // PRODUCT 5: Metal Pall Rings
        val p5Id = productDao.insert(
            ProductEntity(
                productCode = "RP-PALL-SS-001",
                name = "Metal Pall Rings Random Tower Packing",
                description = "Industry standard punched cylindrical ring with internal inward-bent curved tongues, providing large active surface area and high liquid redistribution for distillation and absorption columns.",
                categoryId = catPallRingId,
                defaultMaterialId = matSS316LId,
                baseUnit = "Cu. Meter"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p5Id, specKey = "Void Fraction", specValue = "96.5", specUnit = "%", displayOrder = 1),
                ProductSpecificationEntity(productId = p5Id, specKey = "Specific Surface Area", specValue = "220", specUnit = "m²/m³", displayOrder = 2),
                ProductSpecificationEntity(productId = p5Id, specKey = "Piece Count (25mm)", specValue = "52000", specUnit = "pcs/m³", displayOrder = 3),
                ProductSpecificationEntity(productId = p5Id, specKey = "Packing Factor (25mm)", specValue = "56", specUnit = "", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p5Id, variantCode = "PALL-SS-25", variantName = "Pall Ring 25 mm (1\") SS 316L", materialId = matSS316LId, dimensions = "25 x 25 x 0.5 mm", unitOfMeasure = "Cu. Meter", unitPrice = 82000.0),
                ProductVariantEntity(productId = p5Id, variantCode = "PALL-SS-50", variantName = "Pall Ring 50 mm (2\") SS 316L", materialId = matSS316LId, dimensions = "50 x 50 x 0.8 mm", unitOfMeasure = "Cu. Meter", unitPrice = 74000.0),
                ProductVariantEntity(productId = p5Id, variantCode = "PALL-304-25", variantName = "Pall Ring 25 mm (1\") SS 304", materialId = matSS304Id, dimensions = "25 x 25 x 0.5 mm", unitOfMeasure = "Cu. Meter", unitPrice = 62000.0)
            )
        )

        // PRODUCT 6: PP Pall Rings
        val p6Id = productDao.insert(
            ProductEntity(
                productCode = "RP-PALL-PP-002",
                name = "Polypropylene Pall Rings Tower Packing",
                description = "Molded virgin PP pall rings offering high chemical inertness, high gas throughput, and cost effectiveness for acid stripping, water scrubbing, and air pollution control columns.",
                categoryId = catPallRingId,
                defaultMaterialId = matPPId,
                baseUnit = "Cu. Meter"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p6Id, specKey = "Void Fraction", specValue = "90.0", specUnit = "%", displayOrder = 1),
                ProductSpecificationEntity(productId = p6Id, specKey = "Bulk Density (50mm)", specValue = "85", specUnit = "kg/m³", displayOrder = 2),
                ProductSpecificationEntity(productId = p6Id, specKey = "Packing Factor (50mm)", specValue = "28", specUnit = "", displayOrder = 3),
                ProductSpecificationEntity(productId = p6Id, specKey = "Max Temperature", specValue = "90", specUnit = "°C", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p6Id, variantCode = "PALL-PP-25", variantName = "Pall Ring 25 mm (1\") PP", materialId = matPPId, dimensions = "25 x 25 x 1.2 mm", unitOfMeasure = "Cu. Meter", unitPrice = 24000.0),
                ProductVariantEntity(productId = p6Id, variantCode = "PALL-PP-50", variantName = "Pall Ring 50 mm (2\") PP", materialId = matPPId, dimensions = "50 x 50 x 1.5 mm", unitOfMeasure = "Cu. Meter", unitPrice = 19500.0)
            )
        )

        // PRODUCT 7: IMTP Tower Packing
        val p7Id = productDao.insert(
            ProductEntity(
                productCode = "RP-IMTP-001",
                name = "IMTP High Performance Metal Saddles",
                description = "Intalox Metal Tower Packing combines the low pressure drop of saddle geometries with the structural rigidity and high capacity of ring packing. Proven in refinery vacuum columns and gas sweetening.",
                categoryId = catIMTPId,
                defaultMaterialId = matSS316LId,
                baseUnit = "Cu. Meter"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p7Id, specKey = "Void Fraction", specValue = "97.5", specUnit = "%", displayOrder = 1),
                ProductSpecificationEntity(productId = p7Id, specKey = "Surface Area (#25)", specValue = "225", specUnit = "m²/m³", displayOrder = 2),
                ProductSpecificationEntity(productId = p7Id, specKey = "Packing Factor (#25)", specValue = "41", specUnit = "", displayOrder = 3),
                ProductSpecificationEntity(productId = p7Id, specKey = "HETP Efficiency", specValue = "Superior to standard pall rings by 30%", specUnit = "", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p7Id, variantCode = "IMTP-SS-25", variantName = "IMTP #25 (SS 316L)", materialId = matSS316LId, dimensions = "Size #25", unitOfMeasure = "Cu. Meter", unitPrice = 94000.0),
                ProductVariantEntity(productId = p7Id, variantCode = "IMTP-SS-40", variantName = "IMTP #40 (SS 316L)", materialId = matSS316LId, dimensions = "Size #40", unitOfMeasure = "Cu. Meter", unitPrice = 86000.0),
                ProductVariantEntity(productId = p7Id, variantCode = "IMTP-SS-50", variantName = "IMTP #50 (SS 316L)", materialId = matSS316LId, dimensions = "Size #50", unitOfMeasure = "Cu. Meter", unitPrice = 78000.0)
            )
        )

        // PRODUCT 8: Ceramic Saddle
        val p8Id = productDao.insert(
            ProductEntity(
                productCode = "RP-SADDLE-CER-001",
                name = "Ceramic Intalox Saddles Acid-Resistant Packing",
                description = "Chemical porcelain dense ceramic saddles with near-zero porosity. Insoluble in all mineral acids (except HF) and stable up to 900°C in thermal oxidizers, sulfuric acid towers, and chlorine drying columns.",
                categoryId = catSaddleId,
                defaultMaterialId = matCeramicId,
                baseUnit = "Cu. Meter"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p8Id, specKey = "Water Absorption", specValue = "< 0.5", specUnit = "%", displayOrder = 1),
                ProductSpecificationEntity(productId = p8Id, specKey = "Acid Resistance", specValue = "> 99.8", specUnit = "%", displayOrder = 2),
                ProductSpecificationEntity(productId = p8Id, specKey = "Bulk Density (25mm)", specValue = "650", specUnit = "kg/m³", displayOrder = 3),
                ProductSpecificationEntity(productId = p8Id, specKey = "Thermal Shock Limit", specValue = "900", specUnit = "°C", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p8Id, variantCode = "SADDLE-CER-25", variantName = "Ceramic Saddle 25 mm (1\")", materialId = matCeramicId, dimensions = "25 mm", unitOfMeasure = "Cu. Meter", unitPrice = 34500.0),
                ProductVariantEntity(productId = p8Id, variantCode = "SADDLE-CER-50", variantName = "Ceramic Saddle 50 mm (2\")", materialId = matCeramicId, dimensions = "50 mm", unitOfMeasure = "Cu. Meter", unitPrice = 29000.0)
            )
        )

        // PRODUCT 9: Tellerette Packing
        val p9Id = productDao.insert(
            ProductEntity(
                productCode = "RP-TELLERETTE-001",
                name = "Tellerette Tower Packing (PP / CPVC)",
                description = "Toroidal spiral helix ring design providing continuous liquid filament generation with zero stagnant pooling. High mass transfer efficiency for fume scrubbers, biofilters, and stripping towers.",
                categoryId = catTelleretteId,
                defaultMaterialId = matPPId,
                baseUnit = "Cu. Meter"
            )
        )
        specDao.insertAll(
            listOf(
                ProductSpecificationEntity(productId = p9Id, specKey = "Ring Diameter", specValue = "47", specUnit = "mm (No. 2R)", displayOrder = 1),
                ProductSpecificationEntity(productId = p9Id, specKey = "Void Fraction", specValue = "93", specUnit = "%", displayOrder = 2),
                ProductSpecificationEntity(productId = p9Id, specKey = "Surface Area", specValue = "125", specUnit = "m²/m³", displayOrder = 3),
                ProductSpecificationEntity(productId = p9Id, specKey = "Bulk Density", specValue = "72", specUnit = "kg/m³", displayOrder = 4)
            )
        )
        variantDao.insertAll(
            listOf(
                ProductVariantEntity(productId = p9Id, variantCode = "TELL-PP-2R", variantName = "Tellerette #2R Polypropylene (PP)", materialId = matPPId, dimensions = "Dia 47 mm", unitOfMeasure = "Cu. Meter", unitPrice = 32000.0),
                ProductVariantEntity(productId = p9Id, variantCode = "TELL-CPVC-2R", variantName = "Tellerette #2R High-Temp CPVC", materialId = matCPVCId, dimensions = "Dia 47 mm", unitOfMeasure = "Cu. Meter", unitPrice = 46000.0)
            )
        )
    }
}
