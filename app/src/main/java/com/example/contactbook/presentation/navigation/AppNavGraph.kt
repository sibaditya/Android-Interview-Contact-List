package com.example.contactbook.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.contactbook.presentation.detail.ContactDetailRoute
import com.example.contactbook.presentation.list.ContactListRoute

object Routes {
    const val LIST = "contacts"
    const val DETAIL = "contacts/{contactId}"
    fun detail(id: Int) = "contacts/$id"
}

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ContactListRoute(
                onContactClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("contactId") { type = NavType.IntType })
        ) {
            ContactDetailRoute(onBack = { navController.popBackStack() })
        }
    }
}
