package com.lavita03.lendtrack.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lavita03.lendtrack.ui.screens.DashboardScreen
import com.lavita03.lendtrack.ui.screens.HistoryScreen
import com.lavita03.lendtrack.ui.screens.LoanDetailScreen
import com.lavita03.lendtrack.ui.screens.LoanFormScreen
import com.lavita03.lendtrack.ui.screens.LoanListScreen
import com.lavita03.lendtrack.ui.screens.SplashScreen
import com.lavita03.lendtrack.viewmodel.LoanViewModel

/** Daftar route (alamat) setiap layar. */
object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val LIST = "list"
    const val HISTORY = "history"
    const val FORM = "form?loanId={loanId}"
    const val DETAIL = "detail/{loanId}"

    fun form(loanId: Int = -1) = "form?loanId=$loanId"  // -1 = tambah baru
    fun detail(loanId: Int) = "detail/$loanId"
}

/** NavGraph: mengatur perpindahan antar 6 layar. */
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    // Satu ViewModel dipakai bersama oleh semua layar
    val loanViewModel: LoanViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(loanViewModel, navController)
        }

        composable(Routes.LIST) {
            LoanListScreen(loanViewModel, navController)
        }

        composable(Routes.HISTORY) {
            HistoryScreen(loanViewModel, navController)
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("loanId") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val loanId = backStackEntry.arguments?.getInt("loanId") ?: -1
            LoanFormScreen(
                viewModel = loanViewModel,
                loanId = loanId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("loanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val loanId = backStackEntry.arguments?.getInt("loanId") ?: -1
            LoanDetailScreen(
                viewModel = loanViewModel,
                loanId = loanId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.form(loanId)) }
            )
        }
    }
}
