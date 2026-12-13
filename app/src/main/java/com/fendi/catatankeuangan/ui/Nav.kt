package com.fendi.catatankeuangan.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNav() {
    val nav = rememberNavController()
    // Satu ViewModel dipakai bersama oleh semua layar.
    val vm: FinanceViewModel = viewModel()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") { entry ->
            HomeScreen(
                vm = vm,
                onAdd = { if (entry.isResumed()) nav.navigate("form?id=0") },
                onEdit = { id -> if (entry.isResumed()) nav.navigate("form?id=$id") },
                onReport = {
                    if (entry.isResumed()) {
                        vm.resetReportMonth()
                        nav.navigate("report")
                    }
                },
            )
        }
        composable(
            "form?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L }),
        ) { entry ->
            TransactionFormScreen(
                vm = vm,
                id = entry.arguments?.getLong("id") ?: 0L,
                onDone = { if (entry.isResumed()) nav.popBackStack() },
            )
        }
        composable("report") { entry ->
            ReportScreen(vm = vm, onBack = { if (entry.isResumed()) nav.popBackStack() })
        }
    }
}

/** Abaikan ketukan ganda saat layar sedang beranimasi keluar/masuk. */
private fun NavBackStackEntry.isResumed() = lifecycle.currentState == Lifecycle.State.RESUMED
