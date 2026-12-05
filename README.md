# SepMist Industrial — Product Catalogue & Quotation Application

A native Android mobile application engineered for industrial manufacturing and engineering equipment companies. Built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room SQLite**, SepMist operates **100% offline-first**, enabling technical sales engineers and industrial specialists to browse catalogues, configure equipment variants, calculate quotations with exact decimal precision, generate professional GST-compliant PDF quotations, record field site surveys, diagnose equipment failures, and administer the entire product catalogue directly from Android devices.

---

## 1. Key Architectural Features

- **100% Offline-First Architecture**: Operates independently of any cloud backend, external API, or internet connection. All product specifications, categories, variants, unit rates, company profiles, quotations, and product photographs persist locally.
- **Enterprise Product Hierarchy**: Fully configurable hierarchical catalogue pre-seeded with:
  - **Demister Pads (Wire Mesh Type)**: SS 316L Metallic, SS 304, PP Non-Metallic, PVDF, Hastelloy C-276.
  - **Vane / Chevron Mist Eliminators**: Multi-pass SS 316L and Polypropylene high-velocity droplet separators.
  - **Random Packing**: Stainless steel Pall Rings (16mm, 25mm, 38mm, 50mm), IMTP (#25, #40, #50), Ceramic Intalox Saddles, and Tellerette Rings (#2R PP / CPVC).
  - **Mist Eliminator Accessories**: Hold-down grids, support beams, liquid distributors, and spray nozzles.
- **Exact Decimal-Safe Pricing Engine**:
  - Implemented strictly with `java.math.BigDecimal` and `RoundingMode.HALF_UP`.
  - Computes gross line amounts, item discounts, taxable values, GST splits (Intra-State CGST 9% + SGST 9% vs Inter-State IGST 18%), and grand totals.
  - Generates Indian legal quotation currency wording (e.g., *"INR Fifty-Seven Thousand Eight Hundred and Twenty Rupees Only"*).
  - Indian currency notation: `₹ 1,25,000.00`.
- **Historical Snapshot Preservation**: Quotation items store permanent snapshots of product names, codes, materials, technical specifications, and unit prices. Editing catalogue prices or archiving obsolete products never alters historical quotations.
- **On-Device PDF Document Generation**:
  - Uses native Android `PdfDocument` without cloud renderers or third-party paid libraries.
  - Renders company branding, GSTIN, PAN, client information, itemized specification tables, financial breakdowns, terms & conditions, and authorized signatory blocks.
  - Direct sharing via Android system share sheet (`Intent.ACTION_SEND` and `FileProvider`).
- **Local Media Management**:
  - Direct integration with Android Photo Picker (`ActivityResultContracts.PickVisualMedia`).
  - Automatic EXIF orientation normalization, thumbnail optimization, and storage in app-private internal storage (`files/product_images/`).
- **Local Catalogue Backup & Restore**:
  - Exports complete database records and all associated photography into a portable `.zip` backup package (`manifest.json`, `data.json`, `images/`).
  - Validates manifests and checks against ZipSlip vulnerabilities during restore.
- **Protected Administration Section**:
  - SHA-256 PIN authentication protects administrative workflows (default PIN: `1234`).
  - Manage categories, products, technical specifications, materials, unit rates, company branding, and quotation terms directly on the mobile device.

---

## 2. Technology Stack & Dependencies

| Component | Technology | Rationale |
| :--- | :--- | :--- |
| **Language** | Kotlin 2.0.21 | Type safety, coroutines, structured concurrency |
| **UI Toolkit** | Jetpack Compose (BOM 2024.09.00) | Declarative UI, state management, modern animations |
| **Design System** | Material 3 | Polished industrial typography, clean elevation, accessible contrast |
| **Local Database** | Room 2.6.1 (SQLite) | Strongly-typed local persistence with compile-time query verification |
| **Asynchronous Engine**| Coroutines & StateFlow | Reactive, non-blocking UI state updates |
| **Image Loading** | Coil 2.7.0 | Optimized local image caching and thumbnail rendering |
| **PDF Generation** | Native Android `PdfDocument` | Hardware-rendered, multi-page vector PDF generation |
| **Dependency Model** | `AppContainer` Architecture | Centralized, testable dependency injection without heavy code-gen overhead |
| **Minimum SDK** | Android 8.0 (API Level 26) | Broad compatibility across industrial and ruggedized field devices |
| **Target SDK** | Android 15 (API Level 35) | Modern Android security, photo picker, and edge-to-edge support |

---

## 3. Application Navigation Structure

The application provides 17 dedicated screens organized into functional workflows:

```mermaid
graph TD
    A[Dashboard Screen] --> B[Finished Products / Catalogue]
    A --> C[Current Bill / Quotation Builder]
    A --> D[Quotation History]
    A --> E[Site Visit Module]
    A --> F[Damage & Troubleshooting]
    A --> G[Admin Hub (PIN Protected)]

    B --> B1[Category Hierarchy Browser]
    B1 --> B2[Product Listing Screen]
    B2 --> B3[Product Details & Specs]
    B3 --> C

    C --> H[Quotation Preview & PDF Generator]
    H --> D

    E --> C
    F --> C

    G --> G1[Product Management]
    G --> G2[Category Management]
    G --> G3[Material Management]
    G --> G4[Price Matrix Management]
    G --> G5[Company Settings & Terms]
    G --> G6[Backup & Restore]
```

### Screen Directory:
1. **Dashboard** (`Screen.Dashboard`): Global search, 3 primary workflow cards, recent quotations, featured products, floating draft badge.
2. **Category List** (`Screen.CategoryList`): Visual category tree navigation (Demisters, Vane Separators, Random Packings).
3. **Product List** (`Screen.ProductList`): Image-focused product grid with material filtering, category pills, search, and sorting.
4. **Product Details** (`Screen.ProductDetail`): Multi-image carousel, engineering specs table, variant selection, quantity selector, and Add-to-Bill bar.
5. **Current Bill** (`Screen.CurrentBill`): Persistent draft quote, line-item quantity controls, discounts, customer info, and tax summary.
6. **Quotation Preview** (`Screen.QuotationPreview`): Full digital quotation document, PDF generation, and Android sharing.
7. **Quotation History** (`Screen.QuotationHistory`): Searchable list of past quotes with status filtering (`Draft`, `Finalized`, `Sent`, `Accepted`, `Rejected`, `Cancelled`).
8. **Damage / Troubleshooting** (`Screen.DamageTroubleshooting`): Failure mode logging, root cause analysis, photos, and replacement product quotation.
9. **Site Visit** (`Screen.SiteVisit`): Technical survey logger with site details, operating conditions, and one-tap conversion to active quote.
10. **Admin Dashboard** (`Screen.AdminDashboard`): Management hub protected by SHA-256 PIN authentication.
11. **Product Management** (`Screen.ProductManagement`): Catalogue management, search, archive/restore, and edit actions.
12. **Add / Edit Product** (`Screen.AddEditProduct`): Photo picker, specs builder, variant configuration, and pricing setup.
13. **Category Management** (`Screen.CategoryManagement`): Add/edit/reorder categories with parent-child nesting.
14. **Material Management** (`Screen.MaterialManagement`): Manage industrial alloys, polymers, and ceramics (SS 316L, Hastelloy, PP, PVDF, Ceramic).
15. **Price Management** (`Screen.PriceManagement`): Unit price matrix editor with instant preview.
16. **Company Settings** (`Screen.CompanySettings`): Company name, GSTIN, PAN, address, quotation terms, and admin PIN settings.
17. **Backup & Restore** (`Screen.BackupRestore`): Export/import ZIP archive containing database and images.

---

## 4. Financial Calculation Specification

All financial calculations follow the Indian Central and State Goods & Services Tax (GST) framework:

$$\text{Gross Line Amount} = \text{Unit Price} \times \text{Quantity}$$
$$\text{Taxable Line Amount} = \max(0, \text{Gross Line Amount} - \text{Discount})$$
$$\text{Quotation Subtotal} = \sum \text{Gross Line Amounts}$$
$$\text{Total Taxable Value} = \sum \text{Taxable Line Amounts}$$

### GST Distribution:
- **Intra-State Supply (Default)**:
  $$\text{CGST} = \text{Taxable Value} \times \frac{\text{GST Rate}}{2}$$
  $$\text{SGST} = \text{Total Tax} - \text{CGST}$$
- **Inter-State Supply**:
  $$\text{IGST} = \text{Taxable Value} \times \text{GST Rate}$$
  $$\text{CGST} = 0, \quad \text{SGST} = 0$$

All arithmetic uses `BigDecimal` with 2 decimal places and `RoundingMode.HALF_UP`.

---

## 5. Development & Build Setup

### Prerequisites
1. **Android Studio** (Koala / Ladybug or newer).
2. **JDK 17** (Use Android Studio's bundled JBR located at `C:\Program Files\Android\Android Studio\jbr` or equivalent).
3. **Android SDK Platform 35** and build tools.

### Building from Command Line (Windows PowerShell)

```powershell
# Set JAVA_HOME to Android Studio's bundled JBR
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# Build debug APK
.\gradlew.bat assembleDebug

# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build release APK
.\gradlew.bat assembleRelease
```

The compiled APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 6. Security Considerations for Offline Applications

- **Authentication**: Administrative features are protected by SHA-256 hashed PIN authentication stored in local DataStore.
- **Storage Isolation**: Product images and quotation PDFs reside inside the application's internal private storage directory (`Context.filesDir`), preventing unauthorized access from other standard Android applications without root privileges.
- **Export Integrity**: Backup archives are validated to ensure all paths are within target directories to prevent directory traversal / ZipSlip attacks.
- **Local Protection Boundary**: As an offline application, data security relies on the Android OS sandbox and physical device security (screen lock, full-disk encryption). For multi-device enterprise deployments, an encrypted synchronization layer can be connected to the repository abstractions.
