package com.lexnicholls.stitchlog.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
import com.lexnicholls.stitchlog.data.local.relations.PartWithRounds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartCounterScreen(
    partWithRounds: PartWithRounds?,
    onBackClick: () -> Unit,
    onIncrementRound: () -> Unit,
    onDecrementRound: () -> Unit,
    onSelectRound: (roundIndex: Int) -> Unit,
    onSavePartWithRounds: (PatternPartEntity, String) -> Unit
) {
    var showEditPartDialog by remember { mutableStateOf(false) }

    if (partWithRounds == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Contador de Vueltas") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    val part = partWithRounds.part
    val rounds = partWithRounds.rounds.sortedBy { it.orderIndex }
    val currentRoundIndex = part.currentRoundIndex.coerceIn(0, (rounds.size - 1).coerceAtLeast(0))
    val currentSubRound = part.currentSubRound
    val listState = rememberLazyListState()

    // Scroll to active round when it changes
    LaunchedEffect(currentRoundIndex) {
        if (rounds.isNotEmpty()) {
            listState.animateScrollToItem((currentRoundIndex + 1).coerceIn(0, rounds.size))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(part.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditPartDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar parte")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (rounds.isNotEmpty()) {
                val activeRound = rounds.getOrNull(currentRoundIndex)
                BottomCounterBar(
                    activeRound = activeRound,
                    currentRoundIndex = currentRoundIndex,
                    currentSubRound = currentSubRound,
                    totalRounds = rounds.size,
                    onDecrement = onDecrementRound,
                    onIncrement = onIncrementRound
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Info Card (Base Note / Footer Note)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (!part.baseNote.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = part.baseNote,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        if (!part.footerNote.isNullOrBlank()) {
                            if (!part.baseNote.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                text = "Nota final: ${part.footerNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Notebook Flat Rounds List
            itemsIndexed(rounds, key = { _, round -> round.id }) { index, round ->
                val isActive = index == currentRoundIndex
                val isCompleted = index < currentRoundIndex

                RoundRowItem(
                    round = round,
                    isActive = isActive,
                    isCompleted = isCompleted,
                    currentSubRound = if (isActive) currentSubRound else 1,
                    onClick = { onSelectRound(index) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showEditPartDialog) {
        PartEditorDialog(
            initialPart = part,
            initialRounds = rounds,
            defaultOrderIndex = part.orderIndex,
            onDismiss = { showEditPartDialog = false },
            onSave = { title, baseNote, footerNote, rawRoundsText, isExtra ->
                val updatedPart = part.copy(
                    title = title,
                    baseNote = baseNote,
                    footerNote = footerNote,
                    isExtra = isExtra
                )
                onSavePartWithRounds(updatedPart, rawRoundsText)
                showEditPartDialog = false
            }
        )
    }
}

@Composable
fun RoundRowItem(
    round: PatternRoundEntity,
    isActive: Boolean,
    isCompleted: Boolean,
    currentSubRound: Int,
    onClick: () -> Unit
) {
    val rowBackgroundColor by animateColorAsState(
        targetValue = when {
            isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else -> androidx.compose.ui.graphics.Color.Transparent
        },
        label = "rowBg"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBackgroundColor)
                .alpha(if (isCompleted) 0.5f else 1.0f)
                .clickable { onClick() }
                .padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left turquoise indicator bar if active
            if (isActive) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(36.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            // Round Badge / Label
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isCompleted -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(width = 54.dp, height = 32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completada",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = round.roundLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = round.instruction,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (round.repeatCount > 1) {
                        Badge(
                            containerColor = if (isActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                        ) {
                            Text(
                                text = "${round.repeatCount}x",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                if (!round.stitchCount.isNullOrBlank() || !round.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!round.stitchCount.isNullOrBlank()) {
                            Text(
                                text = round.stitchCount,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (!round.note.isNullOrBlank()) {
                            Text(
                                text = "💡 ${round.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Sub-round indicator for active multi-repeat rounds
                if (isActive && round.repeatCount > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Progreso: Vuelta $currentSubRound de ${round.repeatCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            thickness = 0.8.dp
        )
    }
}

@Composable
fun BottomCounterBar(
    activeRound: PatternRoundEntity?,
    currentRoundIndex: Int,
    currentSubRound: Int,
    totalRounds: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Decrement (-) Button
            Button(
                onClick = onDecrement,
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Vuelta anterior",
                    modifier = Modifier.size(28.dp)
                )
            }

            // Center Status Info
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                if (activeRound != null) {
                    Text(
                        text = activeRound.roundLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (activeRound.repeatCount > 1) {
                        Text(
                            text = "Vuelta $currentSubRound / ${activeRound.repeatCount}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 16.sp
                            )
                        )
                    } else {
                        Text(
                            text = "Fila ${currentRoundIndex + 1} de $totalRounds",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(text = "Completado")
                }
            }

            // Increment (+) Button
            Button(
                onClick = onIncrement,
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Siguiente vuelta",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
