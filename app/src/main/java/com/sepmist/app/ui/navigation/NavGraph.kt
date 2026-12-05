package com.sepmist.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sepmist.app.AppContainer
import com.sepmist.app.ui.screens.admin.AdminDashboardScreen
import com.sepmist.app.ui.screens.admin.AddEditProductScreen
import com.sepmist.app.ui.screens.admin.BackupRestoreScreen
import com.sepmist.app.ui.screens.admin.CategoryManagementScreen
import com.sepmist.app.ui.screens.admin.CompanySettingsScreen
import com.sepmist.app.ui.screens.admin.MaterialManagementScreen
import com.sepmist.app.ui.screens.admin.PriceManagementScreen
import com.sepmist.app.ui.screens.admin.ProductManagementScreen
import com.sepmist.app.ui.screens.catalogue.CategoryListScreen
import com.sepmist.app.ui.screens.catalogue.ProductDetailScreen
import com.sepmist.app.ui.screens.catalogue.ProductListScreen
import com.sepmist.app.ui.screens.dashboard.DashboardScreen
import com.sepmist.app.ui.screens.field.DamageTroubleshootingScreen
import com.sepmist.app.ui.screens.field.SiteVisitScreen
import com.sepmist.app.ui.screens.quotation.CurrentBillScreen
import com.sepmist.app.ui.screens.quotation.QuotationHistoryScreen
import com.sepmist.app.ui.screens.quotation.QuotationPreviewScreen
import com.sepmist.app.ui.viewmodel.AdminViewModel
import com.sepmist.app.ui.viewmodel.CatalogueViewModel
import com.sepmist.app.ui.viewmodel.DashboardViewModel
import com.sepmist.app.ui.viewmodel.FieldViewModel
import com.sepmist.app.ui.viewmodel.QuotationViewModel
import com.sepmist.app.ui.viewmodel.SepMistViewModelFactory

@Composable
fun SepMistNavGraph(
    navController: NavHostController,
    container: AppContainer
) {
    val factory = SepMistViewModelFactory(container)

    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        // 1. DASHBOARD
        composable(Screen.Dashboard.route) {
            val vm: DashboardViewModel = viewModel(factory = factory)
            DashboardScreen(
                viewModel = vm,
                onNavigateToFinishedProducts = { navController.navigate(Screen.FinishedProducts.route) },
                onNavigateToDamageTroubleshooting = { navController.navigate(Screen.DamageTroubleshooting.route) },
                onNavigateToSiteVisit = { navController.navigate(Screen.SiteVisit.route) },
                onNavigateToCurrentBill = { navController.navigate(Screen.CurrentBill.route) },
                onNavigateToProductDetails = { pId -> navController.navigate(Screen.ProductDetails.createRoute(pId)) },
                onNavigateToQuotationPreview = { qId -> navController.navigate(Screen.QuotationPreview.createRoute(qId)) },
                onNavigateToQuotationHistory = { navController.navigate(Screen.QuotationHistory.route) },
                onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) }
            )
        }

        // 2. FINISHED PRODUCTS (Category Hierarchy)
        composable(Screen.FinishedProducts.route) {
            val vm: CatalogueViewModel = viewModel(factory = factory)
            CategoryListScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onCategorySelected = { catId, catName ->
                    navController.navigate(Screen.ProductListing.createRoute(catId, catName))
                },
                onViewAllProducts = {
                    navController.navigate(Screen.ProductListing.createRoute(null, "All Finished Products"))
                },
                onNavigateToCurrentBill = { navController.navigate(Screen.CurrentBill.route) }
            )
        }

        // 3. PRODUCT LISTING (Image-focused grid with filters & sorting)
        composable(
            route = Screen.ProductListing.route,
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = "Industrial Catalogue"
                }
            )
        ) { backStackEntry ->
            val vm: CatalogueViewModel = viewModel(factory = factory)
            val catId = backStackEntry.arguments?.getLong("categoryId")
            val title = backStackEntry.arguments?.getString("title")

            ProductListScreen(
                viewModel = vm,
                initialCategoryId = if (catId != null && catId > 0) catId else null,
                title = title,
                onNavigateBack = { navController.popBackStack() },
                onProductSelected = { pId -> navController.navigate(Screen.ProductDetails.createRoute(pId)) },
                onNavigateToCurrentBill = { navController.navigate(Screen.CurrentBill.route) }
            )
        }

        // 4. PRODUCT DETAILS
        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val vm: CatalogueViewModel = viewModel(factory = factory)
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L

            ProductDetailScreen(
                viewModel = vm,
                productId = productId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCurrentBill = { navController.navigate(Screen.CurrentBill.route) }
            )
        }

        // 5. CURRENT BILL / QUOTATION BUILDER
        composable(Screen.CurrentBill.route) {
            val vm: QuotationViewModel = viewModel(factory = factory)
            CurrentBillScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCatalogue = { navController.navigate(Screen.FinishedProducts.route) },
                onNavigateToPreview = { qId -> navController.navigate(Screen.QuotationPreview.createRoute(qId)) },
                onNavigateToHistory = { navController.navigate(Screen.QuotationHistory.route) }
            )
        }

        // 6. QUOTATION PREVIEW
        composable(
            route = Screen.QuotationPreview.route,
            arguments = listOf(
                navArgument("quotationId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val vm: QuotationViewModel = viewModel(factory = factory)
            val qId = backStackEntry.arguments?.getLong("quotationId") ?: 0L

            QuotationPreviewScreen(
                viewModel = vm,
                quotationId = qId,
                onNavigateBack = { navController.popBackStack() },
                onEditQuotation = { revisedId ->
                    navController.navigate(Screen.CurrentBill.route) {
                        popUpTo(Screen.Dashboard.route)
                    }
                }
            )
        }

        // 7. QUOTATION HISTORY
        composable(Screen.QuotationHistory.route) {
            val vm: QuotationViewModel = viewModel(factory = factory)
            QuotationHistoryScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onQuotationSelected = { qId -> navController.navigate(Screen.QuotationPreview.createRoute(qId)) }
            )
        }

        // 8. SITE VISIT
        composable(Screen.SiteVisit.route) {
            val vm: FieldViewModel = viewModel(factory = factory)
            SiteVisitScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onQuotationCreated = { qId ->
                    navController.navigate(Screen.CurrentBill.route)
                }
            )
        }

        // 9. DAMAGE & TROUBLESHOOTING
        composable(Screen.DamageTroubleshooting.route) {
            val vm: FieldViewModel = viewModel(factory = factory)
            DamageTroubleshootingScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCurrentBill = { navController.navigate(Screen.CurrentBill.route) }
            )
        }

        // 10. ADMIN DASHBOARD
        composable(Screen.AdminDashboard.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            AdminDashboardScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProductManagement = { navController.navigate(Screen.ProductManagement.route) },
                onNavigateToCategoryManagement = { navController.navigate(Screen.CategoryManagement.route) },
                onNavigateToMaterialManagement = { navController.navigate(Screen.MaterialManagement.route) },
                onNavigateToPriceManagement = { navController.navigate(Screen.PriceManagement.route) },
                onNavigateToCompanySettings = { navController.navigate(Screen.CompanySettings.route) },
                onNavigateToBackupRestore = { navController.navigate(Screen.BackupRestore.route) }
            )
        }

        // 11. PRODUCT MANAGEMENT
        composable(Screen.ProductManagement.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            ProductManagementScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onAddProduct = { navController.navigate(Screen.AddEditProduct.createRoute(null)) },
                onEditProduct = { pId -> navController.navigate(Screen.AddEditProduct.createRoute(pId)) }
            )
        }

        // 12. ADD / EDIT PRODUCT
        composable(
            route = Screen.AddEditProduct.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val vm: AdminViewModel = viewModel(factory = factory)
            val pId = backStackEntry.arguments?.getLong("productId")

            AddEditProductScreen(
                viewModel = vm,
                productId = if (pId != null && pId > 0) pId else null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 13. CATEGORY MANAGEMENT
        composable(Screen.CategoryManagement.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            CategoryManagementScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 14. MATERIAL MANAGEMENT
        composable(Screen.MaterialManagement.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            MaterialManagementScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 15. PRICE MANAGEMENT
        composable(Screen.PriceManagement.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            PriceManagementScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 16. COMPANY SETTINGS
        composable(Screen.CompanySettings.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            CompanySettingsScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 17. BACKUP AND RESTORE
        composable(Screen.BackupRestore.route) {
            val vm: AdminViewModel = viewModel(factory = factory)
            BackupRestoreScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
