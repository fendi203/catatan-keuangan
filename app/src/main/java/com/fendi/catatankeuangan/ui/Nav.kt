package com.fendi.catatankeuangan.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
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
        composable("home") {
            HomeScreen(
                vm = vm,
                onAdd = { nav.navigate("form?id=0") },
                onEdit = { id -> nav.navigate("form?id=$id") },
                onReport = { nav.navigate("report") },
            )
        }
        composable(
            "form?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L }),
        ) { entry ->
            TransactionFormScreen(
                vm = vm,
                id = entry.arguments?.getLong("id") ?: 0L,
                onDone = { nav.popBackStack() },
            )
        }
        composable("report") {
            ReportScreen(vm = vm, onBack = { nav.popBackStack() })
        }
    }
}
