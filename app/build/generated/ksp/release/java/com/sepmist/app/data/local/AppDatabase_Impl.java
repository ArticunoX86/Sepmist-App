package com.sepmist.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.sepmist.app.data.local.dao.CategoryDao;
import com.sepmist.app.data.local.dao.CategoryDao_Impl;
import com.sepmist.app.data.local.dao.CompanySettingsDao;
import com.sepmist.app.data.local.dao.CompanySettingsDao_Impl;
import com.sepmist.app.data.local.dao.DamageRecordDao;
import com.sepmist.app.data.local.dao.DamageRecordDao_Impl;
import com.sepmist.app.data.local.dao.MaterialDao;
import com.sepmist.app.data.local.dao.MaterialDao_Impl;
import com.sepmist.app.data.local.dao.ProductDao;
import com.sepmist.app.data.local.dao.ProductDao_Impl;
import com.sepmist.app.data.local.dao.ProductImageDao;
import com.sepmist.app.data.local.dao.ProductImageDao_Impl;
import com.sepmist.app.data.local.dao.QuotationDao;
import com.sepmist.app.data.local.dao.QuotationDao_Impl;
import com.sepmist.app.data.local.dao.SiteVisitDao;
import com.sepmist.app.data.local.dao.SiteVisitDao_Impl;
import com.sepmist.app.data.local.dao.SpecificationDao;
import com.sepmist.app.data.local.dao.SpecificationDao_Impl;
import com.sepmist.app.data.local.dao.VariantDao;
import com.sepmist.app.data.local.dao.VariantDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile CategoryDao _categoryDao;

  private volatile MaterialDao _materialDao;

  private volatile ProductDao _productDao;

  private volatile VariantDao _variantDao;

  private volatile ProductImageDao _productImageDao;

  private volatile SpecificationDao _specificationDao;

  private volatile QuotationDao _quotationDao;

  private volatile SiteVisitDao _siteVisitDao;

  private volatile DamageRecordDao _damageRecordDao;

  private volatile CompanySettingsDao _companySettingsDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `parentCategoryId` INTEGER, `imagePath` TEXT, `displayOrder` INTEGER NOT NULL, `activeStatus` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_parentCategoryId` ON `categories` (`parentCategoryId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_code` ON `categories` (`code`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `materials` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `materialGroup` TEXT NOT NULL, `grade` TEXT NOT NULL, `description` TEXT NOT NULL, `activeStatus` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_materials_name` ON `materials` (`name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productCode` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `defaultMaterialId` INTEGER, `baseUnit` TEXT NOT NULL, `activeStatus` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_categoryId` ON `products` (`categoryId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_products_productCode` ON `products` (`productCode`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `product_variants` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER NOT NULL, `variantCode` TEXT NOT NULL, `variantName` TEXT NOT NULL, `materialId` INTEGER NOT NULL, `dimensions` TEXT NOT NULL, `unitOfMeasure` TEXT NOT NULL, `unitPrice` REAL NOT NULL, `isCustomConfigurable` INTEGER NOT NULL, `activeStatus` INTEGER NOT NULL, FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`materialId`) REFERENCES `materials`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_variants_productId` ON `product_variants` (`productId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_variants_materialId` ON `product_variants` (`materialId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_product_variants_variantCode` ON `product_variants` (`variantCode`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `product_images` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER NOT NULL, `localRelativePath` TEXT NOT NULL, `imageRole` TEXT NOT NULL, `displayOrder` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_images_productId` ON `product_images` (`productId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `product_specifications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER NOT NULL, `specKey` TEXT NOT NULL, `specValue` TEXT NOT NULL, `specUnit` TEXT NOT NULL, `displayOrder` INTEGER NOT NULL, FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_specifications_productId` ON `product_specifications` (`productId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `quotations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `quotationNumber` TEXT NOT NULL, `clientName` TEXT NOT NULL, `clientCompany` TEXT NOT NULL, `clientEmail` TEXT NOT NULL, `clientPhone` TEXT NOT NULL, `siteAddress` TEXT NOT NULL, `siteVisitId` INTEGER, `status` TEXT NOT NULL, `subtotal` REAL NOT NULL, `discountTotal` REAL NOT NULL, `taxableValue` REAL NOT NULL, `taxRate` REAL NOT NULL, `taxTotal` REAL NOT NULL, `grandTotal` REAL NOT NULL, `currency` TEXT NOT NULL, `notes` TEXT NOT NULL, `termsAndConditions` TEXT NOT NULL, `revision` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `finalizedAt` INTEGER)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_quotations_quotationNumber` ON `quotations` (`quotationNumber`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotations_status` ON `quotations` (`status`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `quotation_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `quotationId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `variantId` INTEGER, `productCodeSnapshot` TEXT NOT NULL, `productNameSnapshot` TEXT NOT NULL, `variantDescriptionSnapshot` TEXT NOT NULL, `materialSnapshot` TEXT NOT NULL, `specificationSnapshot` TEXT NOT NULL, `unitSnapshot` TEXT NOT NULL, `unitPriceSnapshot` REAL NOT NULL, `quantity` REAL NOT NULL, `discountAmount` REAL NOT NULL, `taxRateSnapshot` REAL NOT NULL, `taxAmount` REAL NOT NULL, `lineTotal` REAL NOT NULL, FOREIGN KEY(`quotationId`) REFERENCES `quotations`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_items_quotationId` ON `quotation_items` (`quotationId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotation_items_productId` ON `quotation_items` (`productId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `site_visits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `siteName` TEXT NOT NULL, `customerName` TEXT NOT NULL, `address` TEXT NOT NULL, `contactPerson` TEXT NOT NULL, `phone` TEXT NOT NULL, `visitDate` INTEGER NOT NULL, `engineerName` TEXT NOT NULL, `technicalObservations` TEXT NOT NULL, `operatingConditions` TEXT NOT NULL, `requiredProductsSummary` TEXT NOT NULL, `notes` TEXT NOT NULL, `quotationId` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_site_visits_createdAt` ON `site_visits` (`createdAt`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `damage_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER, `clientOrSiteName` TEXT NOT NULL, `operatingEnvironment` TEXT NOT NULL, `issueDescription` TEXT NOT NULL, `rootCauseAnalysis` TEXT NOT NULL, `imageRelativePaths` TEXT NOT NULL, `recommendedReplacementProductId` INTEGER, `recommendedReplacementVariantId` INTEGER, `resolutionNotes` TEXT NOT NULL, `quotationId` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_damage_records_productId` ON `damage_records` (`productId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_damage_records_createdAt` ON `damage_records` (`createdAt`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `company_settings` (`id` INTEGER NOT NULL, `companyName` TEXT NOT NULL, `tagLine` TEXT NOT NULL, `logoRelativePath` TEXT, `address` TEXT NOT NULL, `gstin` TEXT NOT NULL, `pan` TEXT NOT NULL, `email` TEXT NOT NULL, `phone` TEXT NOT NULL, `website` TEXT NOT NULL, `defaultTaxRate` REAL NOT NULL, `currencySymbol` TEXT NOT NULL, `quotationPrefix` TEXT NOT NULL, `standardTerms` TEXT NOT NULL, `adminPinHash` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'be8006bfa929d13d340d463c38aed426')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `categories`");
        db.execSQL("DROP TABLE IF EXISTS `materials`");
        db.execSQL("DROP TABLE IF EXISTS `products`");
        db.execSQL("DROP TABLE IF EXISTS `product_variants`");
        db.execSQL("DROP TABLE IF EXISTS `product_images`");
        db.execSQL("DROP TABLE IF EXISTS `product_specifications`");
        db.execSQL("DROP TABLE IF EXISTS `quotations`");
        db.execSQL("DROP TABLE IF EXISTS `quotation_items`");
        db.execSQL("DROP TABLE IF EXISTS `site_visits`");
        db.execSQL("DROP TABLE IF EXISTS `damage_records`");
        db.execSQL("DROP TABLE IF EXISTS `company_settings`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsCategories = new HashMap<String, TableInfo.Column>(8);
        _columnsCategories.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("parentCategoryId", new TableInfo.Column("parentCategoryId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("imagePath", new TableInfo.Column("imagePath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("displayOrder", new TableInfo.Column("displayOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("activeStatus", new TableInfo.Column("activeStatus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategories = new HashSet<TableInfo.Index>(2);
        _indicesCategories.add(new TableInfo.Index("index_categories_parentCategoryId", false, Arrays.asList("parentCategoryId"), Arrays.asList("ASC")));
        _indicesCategories.add(new TableInfo.Index("index_categories_code", true, Arrays.asList("code"), Arrays.asList("ASC")));
        final TableInfo _infoCategories = new TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories);
        final TableInfo _existingCategories = TableInfo.read(db, "categories");
        if (!_infoCategories.equals(_existingCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "categories(com.sepmist.app.data.local.entity.CategoryEntity).\n"
                  + " Expected:\n" + _infoCategories + "\n"
                  + " Found:\n" + _existingCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsMaterials = new HashMap<String, TableInfo.Column>(6);
        _columnsMaterials.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMaterials.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMaterials.put("materialGroup", new TableInfo.Column("materialGroup", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMaterials.put("grade", new TableInfo.Column("grade", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMaterials.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMaterials.put("activeStatus", new TableInfo.Column("activeStatus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMaterials = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMaterials = new HashSet<TableInfo.Index>(1);
        _indicesMaterials.add(new TableInfo.Index("index_materials_name", true, Arrays.asList("name"), Arrays.asList("ASC")));
        final TableInfo _infoMaterials = new TableInfo("materials", _columnsMaterials, _foreignKeysMaterials, _indicesMaterials);
        final TableInfo _existingMaterials = TableInfo.read(db, "materials");
        if (!_infoMaterials.equals(_existingMaterials)) {
          return new RoomOpenHelper.ValidationResult(false, "materials(com.sepmist.app.data.local.entity.MaterialEntity).\n"
                  + " Expected:\n" + _infoMaterials + "\n"
                  + " Found:\n" + _existingMaterials);
        }
        final HashMap<String, TableInfo.Column> _columnsProducts = new HashMap<String, TableInfo.Column>(10);
        _columnsProducts.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("productCode", new TableInfo.Column("productCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("categoryId", new TableInfo.Column("categoryId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("defaultMaterialId", new TableInfo.Column("defaultMaterialId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("baseUnit", new TableInfo.Column("baseUnit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("activeStatus", new TableInfo.Column("activeStatus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProducts = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysProducts.add(new TableInfo.ForeignKey("categories", "RESTRICT", "NO ACTION", Arrays.asList("categoryId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesProducts = new HashSet<TableInfo.Index>(2);
        _indicesProducts.add(new TableInfo.Index("index_products_categoryId", false, Arrays.asList("categoryId"), Arrays.asList("ASC")));
        _indicesProducts.add(new TableInfo.Index("index_products_productCode", true, Arrays.asList("productCode"), Arrays.asList("ASC")));
        final TableInfo _infoProducts = new TableInfo("products", _columnsProducts, _foreignKeysProducts, _indicesProducts);
        final TableInfo _existingProducts = TableInfo.read(db, "products");
        if (!_infoProducts.equals(_existingProducts)) {
          return new RoomOpenHelper.ValidationResult(false, "products(com.sepmist.app.data.local.entity.ProductEntity).\n"
                  + " Expected:\n" + _infoProducts + "\n"
                  + " Found:\n" + _existingProducts);
        }
        final HashMap<String, TableInfo.Column> _columnsProductVariants = new HashMap<String, TableInfo.Column>(10);
        _columnsProductVariants.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("variantCode", new TableInfo.Column("variantCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("variantName", new TableInfo.Column("variantName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("materialId", new TableInfo.Column("materialId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("dimensions", new TableInfo.Column("dimensions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("unitOfMeasure", new TableInfo.Column("unitOfMeasure", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("unitPrice", new TableInfo.Column("unitPrice", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("isCustomConfigurable", new TableInfo.Column("isCustomConfigurable", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductVariants.put("activeStatus", new TableInfo.Column("activeStatus", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProductVariants = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysProductVariants.add(new TableInfo.ForeignKey("products", "CASCADE", "NO ACTION", Arrays.asList("productId"), Arrays.asList("id")));
        _foreignKeysProductVariants.add(new TableInfo.ForeignKey("materials", "RESTRICT", "NO ACTION", Arrays.asList("materialId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesProductVariants = new HashSet<TableInfo.Index>(3);
        _indicesProductVariants.add(new TableInfo.Index("index_product_variants_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesProductVariants.add(new TableInfo.Index("index_product_variants_materialId", false, Arrays.asList("materialId"), Arrays.asList("ASC")));
        _indicesProductVariants.add(new TableInfo.Index("index_product_variants_variantCode", true, Arrays.asList("variantCode"), Arrays.asList("ASC")));
        final TableInfo _infoProductVariants = new TableInfo("product_variants", _columnsProductVariants, _foreignKeysProductVariants, _indicesProductVariants);
        final TableInfo _existingProductVariants = TableInfo.read(db, "product_variants");
        if (!_infoProductVariants.equals(_existingProductVariants)) {
          return new RoomOpenHelper.ValidationResult(false, "product_variants(com.sepmist.app.data.local.entity.ProductVariantEntity).\n"
                  + " Expected:\n" + _infoProductVariants + "\n"
                  + " Found:\n" + _existingProductVariants);
        }
        final HashMap<String, TableInfo.Column> _columnsProductImages = new HashMap<String, TableInfo.Column>(6);
        _columnsProductImages.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductImages.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductImages.put("localRelativePath", new TableInfo.Column("localRelativePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductImages.put("imageRole", new TableInfo.Column("imageRole", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductImages.put("displayOrder", new TableInfo.Column("displayOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductImages.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProductImages = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysProductImages.add(new TableInfo.ForeignKey("products", "CASCADE", "NO ACTION", Arrays.asList("productId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesProductImages = new HashSet<TableInfo.Index>(1);
        _indicesProductImages.add(new TableInfo.Index("index_product_images_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        final TableInfo _infoProductImages = new TableInfo("product_images", _columnsProductImages, _foreignKeysProductImages, _indicesProductImages);
        final TableInfo _existingProductImages = TableInfo.read(db, "product_images");
        if (!_infoProductImages.equals(_existingProductImages)) {
          return new RoomOpenHelper.ValidationResult(false, "product_images(com.sepmist.app.data.local.entity.ProductImageEntity).\n"
                  + " Expected:\n" + _infoProductImages + "\n"
                  + " Found:\n" + _existingProductImages);
        }
        final HashMap<String, TableInfo.Column> _columnsProductSpecifications = new HashMap<String, TableInfo.Column>(6);
        _columnsProductSpecifications.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductSpecifications.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductSpecifications.put("specKey", new TableInfo.Column("specKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductSpecifications.put("specValue", new TableInfo.Column("specValue", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductSpecifications.put("specUnit", new TableInfo.Column("specUnit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductSpecifications.put("displayOrder", new TableInfo.Column("displayOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProductSpecifications = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysProductSpecifications.add(new TableInfo.ForeignKey("products", "CASCADE", "NO ACTION", Arrays.asList("productId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesProductSpecifications = new HashSet<TableInfo.Index>(1);
        _indicesProductSpecifications.add(new TableInfo.Index("index_product_specifications_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        final TableInfo _infoProductSpecifications = new TableInfo("product_specifications", _columnsProductSpecifications, _foreignKeysProductSpecifications, _indicesProductSpecifications);
        final TableInfo _existingProductSpecifications = TableInfo.read(db, "product_specifications");
        if (!_infoProductSpecifications.equals(_existingProductSpecifications)) {
          return new RoomOpenHelper.ValidationResult(false, "product_specifications(com.sepmist.app.data.local.entity.ProductSpecificationEntity).\n"
                  + " Expected:\n" + _infoProductSpecifications + "\n"
                  + " Found:\n" + _existingProductSpecifications);
        }
        final HashMap<String, TableInfo.Column> _columnsQuotations = new HashMap<String, TableInfo.Column>(22);
        _columnsQuotations.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("quotationNumber", new TableInfo.Column("quotationNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("clientName", new TableInfo.Column("clientName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("clientCompany", new TableInfo.Column("clientCompany", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("clientEmail", new TableInfo.Column("clientEmail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("clientPhone", new TableInfo.Column("clientPhone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("siteAddress", new TableInfo.Column("siteAddress", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("siteVisitId", new TableInfo.Column("siteVisitId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("subtotal", new TableInfo.Column("subtotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("discountTotal", new TableInfo.Column("discountTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("taxableValue", new TableInfo.Column("taxableValue", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("taxRate", new TableInfo.Column("taxRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("taxTotal", new TableInfo.Column("taxTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("grandTotal", new TableInfo.Column("grandTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("currency", new TableInfo.Column("currency", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("termsAndConditions", new TableInfo.Column("termsAndConditions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("revision", new TableInfo.Column("revision", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotations.put("finalizedAt", new TableInfo.Column("finalizedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQuotations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesQuotations = new HashSet<TableInfo.Index>(2);
        _indicesQuotations.add(new TableInfo.Index("index_quotations_quotationNumber", true, Arrays.asList("quotationNumber"), Arrays.asList("ASC")));
        _indicesQuotations.add(new TableInfo.Index("index_quotations_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        final TableInfo _infoQuotations = new TableInfo("quotations", _columnsQuotations, _foreignKeysQuotations, _indicesQuotations);
        final TableInfo _existingQuotations = TableInfo.read(db, "quotations");
        if (!_infoQuotations.equals(_existingQuotations)) {
          return new RoomOpenHelper.ValidationResult(false, "quotations(com.sepmist.app.data.local.entity.QuotationEntity).\n"
                  + " Expected:\n" + _infoQuotations + "\n"
                  + " Found:\n" + _existingQuotations);
        }
        final HashMap<String, TableInfo.Column> _columnsQuotationItems = new HashMap<String, TableInfo.Column>(16);
        _columnsQuotationItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("quotationId", new TableInfo.Column("quotationId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("variantId", new TableInfo.Column("variantId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("productCodeSnapshot", new TableInfo.Column("productCodeSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("productNameSnapshot", new TableInfo.Column("productNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("variantDescriptionSnapshot", new TableInfo.Column("variantDescriptionSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("materialSnapshot", new TableInfo.Column("materialSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("specificationSnapshot", new TableInfo.Column("specificationSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("unitSnapshot", new TableInfo.Column("unitSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("unitPriceSnapshot", new TableInfo.Column("unitPriceSnapshot", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("quantity", new TableInfo.Column("quantity", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("discountAmount", new TableInfo.Column("discountAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("taxRateSnapshot", new TableInfo.Column("taxRateSnapshot", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("taxAmount", new TableInfo.Column("taxAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotationItems.put("lineTotal", new TableInfo.Column("lineTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQuotationItems = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysQuotationItems.add(new TableInfo.ForeignKey("quotations", "CASCADE", "NO ACTION", Arrays.asList("quotationId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesQuotationItems = new HashSet<TableInfo.Index>(2);
        _indicesQuotationItems.add(new TableInfo.Index("index_quotation_items_quotationId", false, Arrays.asList("quotationId"), Arrays.asList("ASC")));
        _indicesQuotationItems.add(new TableInfo.Index("index_quotation_items_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        final TableInfo _infoQuotationItems = new TableInfo("quotation_items", _columnsQuotationItems, _foreignKeysQuotationItems, _indicesQuotationItems);
        final TableInfo _existingQuotationItems = TableInfo.read(db, "quotation_items");
        if (!_infoQuotationItems.equals(_existingQuotationItems)) {
          return new RoomOpenHelper.ValidationResult(false, "quotation_items(com.sepmist.app.data.local.entity.QuotationItemEntity).\n"
                  + " Expected:\n" + _infoQuotationItems + "\n"
                  + " Found:\n" + _existingQuotationItems);
        }
        final HashMap<String, TableInfo.Column> _columnsSiteVisits = new HashMap<String, TableInfo.Column>(14);
        _columnsSiteVisits.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("siteName", new TableInfo.Column("siteName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("customerName", new TableInfo.Column("customerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("contactPerson", new TableInfo.Column("contactPerson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("visitDate", new TableInfo.Column("visitDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("engineerName", new TableInfo.Column("engineerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("technicalObservations", new TableInfo.Column("technicalObservations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("operatingConditions", new TableInfo.Column("operatingConditions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("requiredProductsSummary", new TableInfo.Column("requiredProductsSummary", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("quotationId", new TableInfo.Column("quotationId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSiteVisits.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSiteVisits = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSiteVisits = new HashSet<TableInfo.Index>(1);
        _indicesSiteVisits.add(new TableInfo.Index("index_site_visits_createdAt", false, Arrays.asList("createdAt"), Arrays.asList("ASC")));
        final TableInfo _infoSiteVisits = new TableInfo("site_visits", _columnsSiteVisits, _foreignKeysSiteVisits, _indicesSiteVisits);
        final TableInfo _existingSiteVisits = TableInfo.read(db, "site_visits");
        if (!_infoSiteVisits.equals(_existingSiteVisits)) {
          return new RoomOpenHelper.ValidationResult(false, "site_visits(com.sepmist.app.data.local.entity.SiteVisitEntity).\n"
                  + " Expected:\n" + _infoSiteVisits + "\n"
                  + " Found:\n" + _existingSiteVisits);
        }
        final HashMap<String, TableInfo.Column> _columnsDamageRecords = new HashMap<String, TableInfo.Column>(12);
        _columnsDamageRecords.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("productId", new TableInfo.Column("productId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("clientOrSiteName", new TableInfo.Column("clientOrSiteName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("operatingEnvironment", new TableInfo.Column("operatingEnvironment", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("issueDescription", new TableInfo.Column("issueDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("rootCauseAnalysis", new TableInfo.Column("rootCauseAnalysis", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("imageRelativePaths", new TableInfo.Column("imageRelativePaths", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("recommendedReplacementProductId", new TableInfo.Column("recommendedReplacementProductId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("recommendedReplacementVariantId", new TableInfo.Column("recommendedReplacementVariantId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("resolutionNotes", new TableInfo.Column("resolutionNotes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("quotationId", new TableInfo.Column("quotationId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDamageRecords.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDamageRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDamageRecords = new HashSet<TableInfo.Index>(2);
        _indicesDamageRecords.add(new TableInfo.Index("index_damage_records_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesDamageRecords.add(new TableInfo.Index("index_damage_records_createdAt", false, Arrays.asList("createdAt"), Arrays.asList("ASC")));
        final TableInfo _infoDamageRecords = new TableInfo("damage_records", _columnsDamageRecords, _foreignKeysDamageRecords, _indicesDamageRecords);
        final TableInfo _existingDamageRecords = TableInfo.read(db, "damage_records");
        if (!_infoDamageRecords.equals(_existingDamageRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "damage_records(com.sepmist.app.data.local.entity.DamageRecordEntity).\n"
                  + " Expected:\n" + _infoDamageRecords + "\n"
                  + " Found:\n" + _existingDamageRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsCompanySettings = new HashMap<String, TableInfo.Column>(15);
        _columnsCompanySettings.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("companyName", new TableInfo.Column("companyName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("tagLine", new TableInfo.Column("tagLine", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("logoRelativePath", new TableInfo.Column("logoRelativePath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("gstin", new TableInfo.Column("gstin", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("pan", new TableInfo.Column("pan", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("email", new TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("website", new TableInfo.Column("website", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("defaultTaxRate", new TableInfo.Column("defaultTaxRate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("currencySymbol", new TableInfo.Column("currencySymbol", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("quotationPrefix", new TableInfo.Column("quotationPrefix", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("standardTerms", new TableInfo.Column("standardTerms", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompanySettings.put("adminPinHash", new TableInfo.Column("adminPinHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCompanySettings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCompanySettings = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCompanySettings = new TableInfo("company_settings", _columnsCompanySettings, _foreignKeysCompanySettings, _indicesCompanySettings);
        final TableInfo _existingCompanySettings = TableInfo.read(db, "company_settings");
        if (!_infoCompanySettings.equals(_existingCompanySettings)) {
          return new RoomOpenHelper.ValidationResult(false, "company_settings(com.sepmist.app.data.local.entity.CompanySettingsEntity).\n"
                  + " Expected:\n" + _infoCompanySettings + "\n"
                  + " Found:\n" + _existingCompanySettings);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "be8006bfa929d13d340d463c38aed426", "fa36cce8022a37f75d6a1ebf49021daa");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "categories","materials","products","product_variants","product_images","product_specifications","quotations","quotation_items","site_visits","damage_records","company_settings");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `categories`");
      _db.execSQL("DELETE FROM `materials`");
      _db.execSQL("DELETE FROM `products`");
      _db.execSQL("DELETE FROM `product_variants`");
      _db.execSQL("DELETE FROM `product_images`");
      _db.execSQL("DELETE FROM `product_specifications`");
      _db.execSQL("DELETE FROM `quotations`");
      _db.execSQL("DELETE FROM `quotation_items`");
      _db.execSQL("DELETE FROM `site_visits`");
      _db.execSQL("DELETE FROM `damage_records`");
      _db.execSQL("DELETE FROM `company_settings`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CategoryDao.class, CategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MaterialDao.class, MaterialDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProductDao.class, ProductDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VariantDao.class, VariantDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProductImageDao.class, ProductImageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SpecificationDao.class, SpecificationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(QuotationDao.class, QuotationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SiteVisitDao.class, SiteVisitDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DamageRecordDao.class, DamageRecordDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CompanySettingsDao.class, CompanySettingsDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CategoryDao categoryDao() {
    if (_categoryDao != null) {
      return _categoryDao;
    } else {
      synchronized(this) {
        if(_categoryDao == null) {
          _categoryDao = new CategoryDao_Impl(this);
        }
        return _categoryDao;
      }
    }
  }

  @Override
  public MaterialDao materialDao() {
    if (_materialDao != null) {
      return _materialDao;
    } else {
      synchronized(this) {
        if(_materialDao == null) {
          _materialDao = new MaterialDao_Impl(this);
        }
        return _materialDao;
      }
    }
  }

  @Override
  public ProductDao productDao() {
    if (_productDao != null) {
      return _productDao;
    } else {
      synchronized(this) {
        if(_productDao == null) {
          _productDao = new ProductDao_Impl(this);
        }
        return _productDao;
      }
    }
  }

  @Override
  public VariantDao variantDao() {
    if (_variantDao != null) {
      return _variantDao;
    } else {
      synchronized(this) {
        if(_variantDao == null) {
          _variantDao = new VariantDao_Impl(this);
        }
        return _variantDao;
      }
    }
  }

  @Override
  public ProductImageDao productImageDao() {
    if (_productImageDao != null) {
      return _productImageDao;
    } else {
      synchronized(this) {
        if(_productImageDao == null) {
          _productImageDao = new ProductImageDao_Impl(this);
        }
        return _productImageDao;
      }
    }
  }

  @Override
  public SpecificationDao specificationDao() {
    if (_specificationDao != null) {
      return _specificationDao;
    } else {
      synchronized(this) {
        if(_specificationDao == null) {
          _specificationDao = new SpecificationDao_Impl(this);
        }
        return _specificationDao;
      }
    }
  }

  @Override
  public QuotationDao quotationDao() {
    if (_quotationDao != null) {
      return _quotationDao;
    } else {
      synchronized(this) {
        if(_quotationDao == null) {
          _quotationDao = new QuotationDao_Impl(this);
        }
        return _quotationDao;
      }
    }
  }

  @Override
  public SiteVisitDao siteVisitDao() {
    if (_siteVisitDao != null) {
      return _siteVisitDao;
    } else {
      synchronized(this) {
        if(_siteVisitDao == null) {
          _siteVisitDao = new SiteVisitDao_Impl(this);
        }
        return _siteVisitDao;
      }
    }
  }

  @Override
  public DamageRecordDao damageRecordDao() {
    if (_damageRecordDao != null) {
      return _damageRecordDao;
    } else {
      synchronized(this) {
        if(_damageRecordDao == null) {
          _damageRecordDao = new DamageRecordDao_Impl(this);
        }
        return _damageRecordDao;
      }
    }
  }

  @Override
  public CompanySettingsDao companySettingsDao() {
    if (_companySettingsDao != null) {
      return _companySettingsDao;
    } else {
      synchronized(this) {
        if(_companySettingsDao == null) {
          _companySettingsDao = new CompanySettingsDao_Impl(this);
        }
        return _companySettingsDao;
      }
    }
  }
}
