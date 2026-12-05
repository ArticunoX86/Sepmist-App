package com.sepmist.app.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object FinishedProducts : Screen("finished_products")
    object ProductCategories : Screen("product_categories")
    object ProductListing : Screen("product_listing?categoryId={categoryId}&title={title}") {
        fun createRoute(categoryId: Long? = null, title: String? = null): String {
            val catParam = if (categoryId != null && categoryId > 0) "categoryId=$categoryId" else ""
            val titleParam = if (!title.isNullOrBlank()) "title=${java.net.URLEncoder.encode(title, "UTF-8")}" else ""
            val params = listOf(catParam, titleParam).filter { it.isNotBlank() }.joinToString("&")
            return if (params.isNotBlank()) "product_listing?$params" else "product_listing"
        }
    }
    object ProductDetails : Screen("product_details/{productId}") {
        fun createRoute(productId: Long): String = "product_details/$productId"
    }
    object CurrentBill : Screen("current_bill")
    object QuotationPreview : Screen("quotation_preview/{quotationId}") {
        fun createRoute(quotationId: Long): String = "quotation_preview/$quotationId"
    }
    object QuotationHistory : Screen("quotation_history")
    object DamageTroubleshooting : Screen("damage_troubleshooting")
    object SiteVisit : Screen("site_visit")
    object AdminDashboard : Screen("admin_dashboard")
    object ProductManagement : Screen("product_management")
    object AddEditProduct : Screen("add_edit_product?productId={productId}") {
        fun createRoute(productId: Long? = null): String {
            return if (productId != null && productId > 0) "add_edit_product?productId=$productId" else "add_edit_product"
        }
    }
    object CategoryManagement : Screen("category_management")
    object MaterialManagement : Screen("material_management")
    object PriceManagement : Screen("price_management")
    object CompanySettings : Screen("company_settings")
    object BackupRestore : Screen("backup_restore")
}
