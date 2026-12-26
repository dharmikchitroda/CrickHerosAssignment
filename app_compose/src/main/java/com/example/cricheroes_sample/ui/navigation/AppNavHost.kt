package com.example.cricheroes_sample.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.cricheroes_sample.ui.main.MainScreen
import com.example.cricheroes_sample.ui.matches.MatchDetailScreen
import com.example.cricheroes_sample.ui.splash.SplashScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Splash,
        modifier = modifier
    ) {
        composable<Routes.Splash> {
            SplashScreen() {
                navController.navigate(Routes.Main) {
                    popUpTo<Routes.Splash> { inclusive = true }
                }
            }
        }

        composable<Routes.Main> {
            MainScreen(
                onMatchClick = { matchId ->
                    navController.navigate(Routes.MatchDetail(matchId = matchId))
                }
            )
        }

        composable<Routes.MatchDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Routes.MatchDetail>()
            MatchDetailScreen(
                matchId = route.matchId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}