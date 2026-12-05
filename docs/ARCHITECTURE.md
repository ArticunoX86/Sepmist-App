# SepMist Industrial Application Architecture

## 1. System Overview

SepMist is structured according to **Clean Architecture** and **Unidirectional Data Flow (UDF)** principles, designed specifically for an offline-first industrial enterprise use case.

```
+--------------------------------------------------------------------+
|                           PRESENTATION                             |
|      Jetpack Compose Screens & Reusable Components (Material 3)    |
|                                ^                                   |
|                         UI State / Events                          |
|                                v                                   |
|                 ViewModels (StateFlow / UDF)                       |
+--------------------------------------------------------------------+
                                 |
                                 v
+--------------------------------------------------------------------+
|                              DOMAIN                                |
|  - Financial & GST Calculation Engine (BigDecimal, HALF_UP)        |
|  - PDF Generation Engine (Native Android PdfDocument)              |
|  - Backup / Restore Engine (ZIP Archive & Manifest Serialization)  |
|  - Domain Models & Aggregates (ProductWithDetails, PricingBreakdown)|
+--------------------------------------------------------------------+
                                 |
                                 v
+--------------------------------------------------------------------+
|                               DATA                                 |
|  Repositories:                                                     |
|  - CatalogueRepository                                             |
|  - QuotationRepository                                             |
|  - FieldRepository (Site Visits & Damage Troubleshooting)          |
|  - AdminRepository & SettingsRepository                            |
|  - LocalImageStorage (App-private internal filesDir)               |
+--------------------------------------------------------------------+
                                 |
                                 v
+--------------------------------------------------------------------+
|                            PERSISTENCE                             |
|  - Room SQLite Database (11 Entities & DAOs)                       |
|  - AndroidX DataStore (Preferences & Authentication PIN Hashing)   |
|  - App-Private Internal Storage (/files/product_images/)           |
+--------------------------------------------------------------------+
```

---

## 2. Dependency Injection Pattern: AppContainer

To avoid annotation-processing overhead and ensure instant cold starts, the application uses an **AppContainer Pattern** (`AppContainer.kt`).
The single instance is initialized in `SepMistApplication` and exposed to all Compose ViewModels via `SepMistViewModelFactory`.

### Benefits:
1. **Zero Runtime Reflection**: Unlike older reflection-heavy DI frameworks, initialization is immediate.
2. **Deterministic Lifecycle**: All DAOs and repositories share a single SQLite database instance.
3. **Easy Testability**: In unit tests, repository interfaces can be replaced with mock or in-memory implementations.

---

## 3. Local Persistence & Room Data Model

The application uses **Room 2.6.1** with SQLite, comprising 11 relational entities with foreign keys and cascade rules:

1. `CategoryEntity`: Hierarchical category tree supporting unlimited subcategories (`parentCategoryId`).
2. `MaterialEntity`: Master material catalog with groups (`SS/Metallic`, `PP/Non-Metallic`, `Ceramic`).
3. `ProductEntity`: Core product definitions with active/archive status.
4. `ProductVariantEntity`: Specific combinations of material, size, dimensions, and unit rates.
5. `ProductImageEntity`: Local relative file paths and display orders for multi-image galleries.
6. `ProductSpecificationEntity`: Key-value technical engineering attributes (surface area, void fraction, etc.).
7. `QuotationEntity`: Quotation headers with client metadata, GST type, status, and financial totals.
8. `QuotationItemEntity`: Line items storing immutable historical price, material, and specification snapshots.
9. `SiteVisitEntity`: Field survey records linked to quotation drafts.
10. `DamageRecordEntity`: Failure inspection reports and replacement recommendations.
11. `CompanySettingsEntity`: Company branding, GSTIN, PAN, address, terms, and tax configurations.

---

## 4. Snapshot Integrity & Historical Auditing

When a quotation is created, item information is saved as **snapshots**:
- `productNameSnapshot`
- `productCodeSnapshot`
- `variantDescriptionSnapshot`
- `materialSnapshot`
- `specificationSnapshot`
- `unitPriceSnapshot`
- `taxRateSnapshot`

### Why this is critical:
If an administrator updates the price of SS 316L Demister Pads from ₹12,500 to ₹14,000 next month, previously generated and sent quotations retain the original ₹12,500 rate. Archiving obsolete products also preserves all historical quotation records.

---

## 5. Offline Media Pipeline

```mermaid
sequenceDiagram
    participant Admin as User/Admin
    participant UI as AddEditProductScreen
    participant Picker as Android Photo Picker
    participant Storage as LocalImageStorage
    participant DB as Room Database

    Admin->>UI: Tap "Add Image"
    UI->>Picker: Launch PickVisualMediaContract
    Picker-->>UI: Return Uri
    UI->>Storage: saveImageFromUri(Uri)
    Storage->>Storage: Decode, Exif Rotation, Subsample & Compress
    Storage->>Storage: Save to /files/product_images/img_UUID.webp
    Storage-->>UI: Return relative path
    UI->>DB: Insert ProductImageEntity(path)
    DB-->>UI: Reactive Flow updates UI via Coil
```

---

## 6. PDF Generation Architecture

The PDF generation module (`QuotationPdfGenerator.kt`) uses native Android hardware-accelerated `android.graphics.pdf.PdfDocument`.
- Standard A4 page dimensions (595 x 842 pt).
- Multi-page pagination engine with automated header repetition.
- Native Canvas rendering for high-resolution vector text and crisp borders.
- FileProvider-secured URI generation for instant sharing through WhatsApp, Gmail, or Bluetooth.
