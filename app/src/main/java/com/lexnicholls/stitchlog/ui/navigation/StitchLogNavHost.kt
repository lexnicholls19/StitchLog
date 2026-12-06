package com.lexnicholls.stitchlog.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.ui.screens.PartCounterScreen
import com.lexnicholls.stitchlog.ui.screens.PartEditorDialog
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

            var editingPart by remember { mutableStateOf<PatternPartEntity?>(null) }
            var showAddPartDialog by remember { mutableStateOf(false) }

            val activePartId = editingPart?.id ?: -1L
            val editingPartFlow = remember(activePartId, viewModel) {
                if (activePartId > 0) viewModel.getPartWithRounds(activePartId) else null
            }
            val editingPartWithRounds by (editingPartFlow?.collectAsState() ?: remember { mutableStateOf(null) })

            PatternDetailScreen(
                patternWithParts = patternWithParts,
                onBackClick = { navController.popBackStack() },
                onPartClick = { partId ->
                    navController.navigate(Screen.PartCounter.createRoute(partId))
                },
                onEditPattern = { updatedPattern ->
                    viewModel.updatePattern(updatedPattern)
                },
                onDeletePattern = { id ->
                    viewModel.deletePattern(id)
                    navController.popBackStack()
                },
                onAddPartClick = {
                    showAddPartDialog = true
                },
                onEditPartClick = { part ->
                    editingPart = part
                },
                onDeletePartClick = { partId ->
                    viewModel.deletePart(partId)
                }
            )

            if (showAddPartDialog && patternWithParts != null) {
                PartEditorDialog(
                    defaultOrderIndex = patternWithParts?.parts?.size ?: 0,
                    onDismiss = { showAddPartDialog = false },
                    onSave = { title, baseNote, footerNote, rawRoundsText ->
                        viewModel.createPartForPattern(
                            patternId = patternId,
                            orderIndex = patternWithParts?.parts?.size ?: 0,
                            title = title,
                            baseNote = baseNote,
                            footerNote = footerNote,
                            rawRoundsText = rawRoundsText
                        )
                        showAddPartDialog = false
                    }
                )
            }

            if (editingPart != null && editingPartWithRounds != null) {
                PartEditorDialog(
                    initialPart = editingPartWithRounds!!.part,
                    initialRounds = editingPartWithRounds!!.rounds,
                    onDismiss = { editingPart = null },
                    onSave = { title, baseNote, footerNote, rawRoundsText ->
                        val updatedPart = editingPartWithRounds!!.part.copy(
                            title = title,
                            baseNote = baseNote,
                            footerNote = footerNote
                        )
                        viewModel.savePartWithRounds(updatedPart, rawRoundsText)
                        editingPart = null
                    }
                )
            }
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
                },
                onSavePartWithRounds = { updatedPart, rawRoundsText ->
                    viewModel.savePartWithRounds(updatedPart, rawRoundsText)
                }
            )
        }
    }
}
