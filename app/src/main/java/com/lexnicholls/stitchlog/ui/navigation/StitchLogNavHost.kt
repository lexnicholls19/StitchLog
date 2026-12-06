package com.lexnicholls.stitchlog.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lexnicholls.stitchlog.SharedContent
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.UtilityEntity
import com.lexnicholls.stitchlog.ui.screens.IdeasScreen
import com.lexnicholls.stitchlog.ui.screens.ImportSharedPatternDialog
import com.lexnicholls.stitchlog.ui.screens.PartCounterScreen
import com.lexnicholls.stitchlog.ui.screens.PartEditorDialog
import com.lexnicholls.stitchlog.ui.screens.PatternDetailScreen
import com.lexnicholls.stitchlog.ui.screens.PatternListScreen
import com.lexnicholls.stitchlog.ui.screens.ReferencesScreen
import com.lexnicholls.stitchlog.ui.screens.UtilitiesScreen
import com.lexnicholls.stitchlog.ui.screens.VideoPlayerScreen
import com.lexnicholls.stitchlog.ui.theme.IdeasAccent
import com.lexnicholls.stitchlog.ui.theme.PatternsAccent
import com.lexnicholls.stitchlog.ui.theme.ReferencesAccent
import com.lexnicholls.stitchlog.ui.theme.UtilitiesAccent
import com.lexnicholls.stitchlog.ui.viewmodel.StitchLogViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    data object PatternList : Screen("pattern_list")
    data object Ideas : Screen("ideas")
    data object References : Screen("references")
    data object Utilities : Screen("utilities")
    data object PatternDetail : Screen("pattern_detail/{patternId}") {
        fun createRoute(patternId: Long) = "pattern_detail/$patternId"
    }
    data object PartCounter : Screen("part_counter/{partId}") {
        fun createRoute(partId: Long) = "part_counter/$partId"
    }
    data object VideoPlayer : Screen("video_player/{utilityId}") {
        fun createRoute(utilityId: Long) = "video_player/$utilityId"
    }
}

@Composable
fun StitchLogNavHost(
    viewModel: StitchLogViewModel,
    sharedContent: SharedContent? = null,
    onClearSharedContent: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isRootScreen = currentRoute == Screen.PatternList.route ||
            currentRoute == Screen.Ideas.route ||
            currentRoute == Screen.References.route ||
            currentRoute == Screen.Utilities.route

    if (sharedContent != null) {
        ImportSharedPatternDialog(
            sharedText = sharedContent.text,
            sharedImageUri = sharedContent.imageUri,
            onDismiss = onClearSharedContent,
            onSavePattern = { name, youtubeUrl, notes, referencePhotoUri, hasExtras ->
                scope.launch {
                    val newPatternId = viewModel.createPatternWithDetails(
                        name = name,
                        youtubeUrl = youtubeUrl,
                        notes = notes,
                        referencePhotoUri = referencePhotoUri,
                        hasExtras = hasExtras
                    )
                    onClearSharedContent()
                    navController.navigate(Screen.PatternDetail.createRoute(newPatternId))
                }
            },
            onSaveUtility = { title, category, sourceUrl, localVideoPath, notes ->
                scope.launch {
                    val newUtilityId = viewModel.insertUtility(
                        UtilityEntity(
                            title = title,
                            category = category,
                            sourceUrl = sourceUrl,
                            localVideoPath = localVideoPath,
                            notes = notes
                        )
                    )
                    onClearSharedContent()
                    navController.navigate(Screen.VideoPlayer.createRoute(newUtilityId))
                }
            },
            onSaveReference = { name, url, notes ->
                viewModel.insertReference(name, url, notes)
                onClearSharedContent()
                navController.navigate(Screen.References.route)
            },
            onSaveIdea = { title, imagePath, sourceUrl, isPaid, notes ->
                viewModel.insertIdea(title, imagePath, sourceUrl, isPaid, notes)
                onClearSharedContent()
                navController.navigate(Screen.Ideas.route)
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            if (isRootScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
                ) {
                    val patternsSelected = currentRoute == Screen.PatternList.route
                    val ideasSelected = currentRoute == Screen.Ideas.route
                    val referencesSelected = currentRoute == Screen.References.route
                    val utilitiesSelected = currentRoute == Screen.Utilities.route

                    NavigationBarItem(
                        selected = patternsSelected,
                        onClick = {
                            if (!patternsSelected) {
                                navController.navigate(Screen.PatternList.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                        label = { Text("Patrones") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PatternsAccent,
                            selectedTextColor = PatternsAccent,
                            indicatorColor = PatternsAccent.copy(alpha = 0.18f)
                        )
                    )
                    NavigationBarItem(
                        selected = ideasSelected,
                        onClick = {
                            if (!ideasSelected) {
                                navController.navigate(Screen.Ideas.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Lightbulb, contentDescription = null) },
                        label = { Text("Ideas") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = IdeasAccent,
                            selectedTextColor = IdeasAccent,
                            indicatorColor = IdeasAccent.copy(alpha = 0.18f)
                        )
                    )
                    NavigationBarItem(
                        selected = referencesSelected,
                        onClick = {
                            if (!referencesSelected) {
                                navController.navigate(Screen.References.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                        label = { Text("Referencias") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ReferencesAccent,
                            selectedTextColor = ReferencesAccent,
                            indicatorColor = ReferencesAccent.copy(alpha = 0.18f)
                        )
                    )
                    NavigationBarItem(
                        selected = utilitiesSelected,
                        onClick = {
                            if (!utilitiesSelected) {
                                navController.navigate(Screen.Utilities.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Movie, contentDescription = null) },
                        label = { Text("Utilidades") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = UtilitiesAccent,
                            selectedTextColor = UtilitiesAccent,
                            indicatorColor = UtilitiesAccent.copy(alpha = 0.18f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.PatternList.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Screen.PatternList.route) {
                val patterns by remember(viewModel) { viewModel.allPatterns }.collectAsState()

                PatternListScreen(
                    patterns = patterns,
                    onPatternClick = { patternId ->
                        navController.navigate(Screen.PatternDetail.createRoute(patternId))
                    },
                    onCreatePattern = { name, youtubeUrl, hasExtras ->
                        viewModel.createPattern(name, youtubeUrl, hasExtras)
                    }
                )
            }

            composable(Screen.Ideas.route) {
                val ideas by remember(viewModel) { viewModel.allIdeas }.collectAsState()

                IdeasScreen(
                    ideas = ideas,
                    onCreateIdea = { title, imagePath, sourceUrl, isPaid, notes ->
                        viewModel.insertIdea(title, imagePath, sourceUrl, isPaid, notes)
                    },
                    onUpdateIdea = { idea ->
                        viewModel.updateIdea(idea)
                    },
                    onDeleteIdea = { idea ->
                        viewModel.deleteIdea(idea)
                    },
                    onConvertToPattern = { title, sourceUrl, notes, referencePhoto ->
                        scope.launch {
                            val patternId = viewModel.createPatternWithDetails(
                                name = title,
                                youtubeUrl = sourceUrl,
                                notes = notes,
                                referencePhotoUri = referencePhoto,
                                hasExtras = false
                            )
                            navController.navigate(Screen.PatternDetail.createRoute(patternId))
                        }
                    }
                )
            }

            composable(Screen.References.route) {
                val references by remember(viewModel) { viewModel.allReferences }.collectAsState()

                ReferencesScreen(
                    references = references,
                    onCreateReference = { name, url, notes ->
                        viewModel.insertReference(name, url, notes)
                    },
                    onUpdateReference = { reference ->
                        viewModel.updateReference(reference)
                    },
                    onDeleteReference = { id ->
                        viewModel.deleteReference(id)
                    }
                )
            }

            composable(Screen.Utilities.route) {
                val utilities by remember(viewModel) { viewModel.allUtilities }.collectAsState()

                UtilitiesScreen(
                    utilities = utilities,
                    onUtilityClick = { utilityId ->
                        navController.navigate(Screen.VideoPlayer.createRoute(utilityId))
                    },
                    onCreateUtility = { title, category, sourceUrl, localVideoPath, notes ->
                        scope.launch {
                            viewModel.insertUtility(
                                UtilityEntity(
                                    title = title,
                                    category = category,
                                    sourceUrl = sourceUrl,
                                    localVideoPath = localVideoPath,
                                    notes = notes
                                )
                            )
                        }
                    },
                    onUpdateUtility = { utility ->
                        viewModel.updateUtility(utility)
                    },
                    onDeleteUtility = { utility ->
                        viewModel.deleteUtility(utility)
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
                var isExtraForNewPart by remember { mutableStateOf(false) }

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
                    onAddPartClick = { isExtra ->
                        isExtraForNewPart = isExtra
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
                    val currentParts = patternWithParts!!.parts
                    PartEditorDialog(
                        defaultOrderIndex = if (isExtraForNewPart) currentParts.count { it.isExtra } else currentParts.count { !it.isExtra },
                        defaultIsExtra = isExtraForNewPart,
                        showExtraToggle = patternWithParts?.pattern?.hasExtras ?: false,
                        onDismiss = { showAddPartDialog = false },
                        onSave = { title, baseNote, footerNote, rawRoundsText, isExtra ->
                            viewModel.createPartForPattern(
                                patternId = patternId,
                                orderIndex = if (isExtra) currentParts.count { it.isExtra } else currentParts.count { !it.isExtra },
                                title = title,
                                baseNote = baseNote,
                                footerNote = footerNote,
                                rawRoundsText = rawRoundsText,
                                isExtra = isExtra
                            )
                            showAddPartDialog = false
                        }
                    )
                }

                if (editingPart != null && editingPartWithRounds != null) {
                    PartEditorDialog(
                        initialPart = editingPartWithRounds!!.part,
                        initialRounds = editingPartWithRounds!!.rounds,
                        showExtraToggle = patternWithParts?.pattern?.hasExtras ?: false,
                        onDismiss = { editingPart = null },
                        onSave = { title, baseNote, footerNote, rawRoundsText, isExtra ->
                            val updatedPart = editingPartWithRounds!!.part.copy(
                                title = title,
                                baseNote = baseNote,
                                footerNote = footerNote,
                                isExtra = isExtra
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

            composable(
                route = Screen.VideoPlayer.route,
                arguments = listOf(
                    navArgument("utilityId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val utilityId = backStackEntry.arguments?.getLong("utilityId") ?: -1L
                val utilityFlow = remember(utilityId, viewModel) {
                    viewModel.getUtility(utilityId)
                }
                val utility by utilityFlow.collectAsState()

                VideoPlayerScreen(
                    utility = utility,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
