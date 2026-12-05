
package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.DetalleLineaScreen
import com.example.myapplication.ui.DetalleProyectoScreen
import com.example.myapplication.ui.PantallaIndicadores
import com.example.myapplication.ui.HomeScreen
import com.example.myapplication.ui.GestionDatosScreen
import com.example.myapplication.ui.MiEspacioScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onLineaClick = { idLinea ->
                    navController.navigate(Screen.DetalleLinea.createRoute(idLinea))
                },
                onProyectoClick = { idProyecto ->
                    navController.navigate(Screen.DetalleProyecto.createRoute(idProyecto))
                },
                onIndicadoresClick = {
                    navController.navigate(Screen.Indicadores.route)
                },
                onManageDataClick = {
                    navController.navigate(Screen.GestionDatos.route)
                },
                onMiEspacioClick = {
                    navController.navigate(Screen.MiEspacio.route)
                }
            )
        }

        composable(
            route = Screen.DetalleLinea.route,
            arguments = listOf(navArgument("idLinea") { type = NavType.IntType })
        ) { backStackEntry ->
            val idLinea = backStackEntry.arguments?.getInt("idLinea") ?: 0
            DetalleLineaScreen(
                idLinea = idLinea,
                onProyectoClick = { idProyecto ->
                    navController.navigate(Screen.DetalleProyecto.createRoute(idProyecto))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DetalleProyecto.route,
            arguments = listOf(navArgument("idProyecto") { type = NavType.IntType })
        ) { backStackEntry ->
            val idProyecto = backStackEntry.arguments?.getInt("idProyecto") ?: 0
            DetalleProyectoScreen(
                idProyecto = idProyecto,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Indicadores.route) {
            PantallaIndicadores(onBackClick = { navController.popBackStack() })
        }

        composable(route = Screen.GestionDatos.route) {
            GestionDatosScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = Screen.MiEspacio.route) {
            MiEspacioScreen(
                onBackClick = { navController.popBackStack() },
                onProyectoClick = { id -> navController.navigate(Screen.DetalleProyecto.createRoute(id)) }
            )
        }
    }
}
 