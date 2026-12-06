package com.lexnicholls.stitchlog.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lexnicholls.stitchlog.ui.screens.PartCounterScreen
import com.lexnicholls.stitchlog.ui.screens.PatternDetailScreen
import com.lexnicholls.stitchlog.ui.screens.PatternListScreen
import com.lexnicholls.stitchlog.ui.viewmodel.StitchLogViewModel

sealed class Screen(val route: String) {
    data object PatternList : Screen("pattern_list")
    data object PatternDetail : Screen("pattern_detail/{patternId}") {
        fun createRoute(patternId: Long) = "pattern_detail/$patternId"
    }
    data object PartCounter : Screen("part_counter/{partId}") {
        fun createRoute(partId: Long) = "part_counter/$partId"
    }
}

@Composable
fun StitchLogNavHost(
    viewModel: StitchLogViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.PatternList.route
    ) {
        composable(Screen.PatternList.route) {
            val patterns by remember(viewModel) { viewModel.allPatterns }.collectAsState()

            PatternListScreen(
                patterns = patterns,
                onPatternClick = { patternId ->
                    navController.navigate(Screen.PatternDetail.createRoute(patternId))
                },
                onCreatePattern = { name, youtubeUrl ->
                    viewModel.createPattern(name, youtubeUrl)
                }
            )
        }

        composable(
            route = Screen.PatternDetail.route,
            arguments = listOf(
                navArgument("patternId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val patternId = backStackEntry.arguments?.getLong("patternId") ?: -1L
            val patternFlow = remember(patternId, viewModel) {
                viewModel.getPattern(patternId)
            }
            val patternWithParts by patternFlow.collectAsState()

            PatternDetailScreen(
                patternWithParts = patternWithParts,
                onBackClick = { navController.popBackStack() },
                onPartClick = { partId ->
                    navController.navigate(Screen.PartCounter.createRoute(partId))
                }
            )
        }

        composable(
            route = Screen.PartCounter.route,
            arguments = listOf(
                navArgument("partId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val partId = backStackEntry.arguments?.getLong("partId") ?: -1L
            val partFlow = remember(partId, viewModel) {
                viewModel.getPartWithRounds(partId)
            }
            val partWithRounds by partFlow.collectAsState()

            PartCounterScreen(
                partWithRounds = partWithRounds,
                onBackClick = { navController.popBackStack() },
                onIncrementRound = {
                    partWithRounds?.let { viewModel.incrementRound(it) }
                },
                onDecrementRound = {
                    partWithRounds?.let { viewModel.decrementRound(it) }
                },
                onSelectRound = { roundIndex ->
                    viewModel.updatePartProgress(partId, roundIndex, subRound = 1)
                }
            )
        }
    }
}
