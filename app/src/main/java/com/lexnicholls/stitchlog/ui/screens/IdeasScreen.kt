package com.lexnicholls.stitchlog.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.lexnicholls.stitchlog.data.local.entities.IdeaEntity
import com.lexnicholls.stitchlog.ui.theme.DarkBackground
import com.lexnicholls.stitchlog.ui.theme.IdeasAccent
import com.lexnicholls.stitchlog.util.MediaStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeasScreen(
    ideas: List<IdeaEntity>,
    onCreateIdea: (title: String, imagePath: String?, sourceUrl: String?, isPaid: Boolean, notes: String?) -> Unit,
    onUpdateIdea: (IdeaEntity) -> Unit,
    onDeleteIdea: (IdeaEntity) -> Unit,
    onConvertToPattern: (title: String, sourceUrl: String?, notes: String?, referencePhotoUri: String?) -> Unit
) {
    val context = LocalContext.current

    var selectedFilterIndex by remember { mutableIntStateOf(0) } // 0: Todas, 1: Gratis, 2: Paid
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedIdeaForDetail by remember { mutableStateOf<IdeaEntity?>(null) }
    var ideaToEdit by remember { mutableStateOf<IdeaEntity?>(null) }
    var ideaToDelete by remember { mutableStateOf<IdeaEntity?>(null) }

    val filteredIdeas = when (selectedFilterIndex) {
        1 -> ideas.filter { !it.isPaid }
        2 -> ideas.filter { it.isPaid }
        else -> ideas
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Ambient Top Glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(IdeasAccent.copy(alpha = 0.18f), Color.Transparent)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ideas y Proyectos",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Galería Inspiracional",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = IdeasAccent,
                    contentColor = Color.Black
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar idea"
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Filter Chips Header: Todas | Gratis | Paid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilterIndex == 0,
                        onClick = { selectedFilterIndex = 0 },
                        label = { Text("Todas") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IdeasAccent.copy(alpha = 0.22f),
                            selectedLabelColor = IdeasAccent
                        )
                    )
                    FilterChip(
                        selected = selectedFilterIndex == 1,
                        onClick = { selectedFilterIndex = 1 },
                        label = { Text("Gratis") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IdeasAccent.copy(alpha = 0.22f),
                            selectedLabelColor = IdeasAccent
                        )
                    )
                    FilterChip(
                        selected = selectedFilterIndex == 2,
                        onClick = { selectedFilterIndex = 2 },
                        label = { Text("Paid") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IdeasAccent.copy(alpha = 0.22f),
                            selectedLabelColor = IdeasAccent
                        )
                    )
                }

                if (filteredIdeas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = IdeasAccent.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No tienes ideas guardadas en esta categoría",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Toca + para agregar fotos de proyectos que quieras tejer",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                } else {
                    // Pinterest-Style Staggered Grid
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(filteredIdeas, key = { it.id }) { idea ->
                            IdeaStaggeredCard(
                                idea = idea,
                                onClick = { selectedIdeaForDetail = idea }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        IdeaEditorDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, imagePath, sourceUrl, isPaid, notes ->
                onCreateIdea(title, imagePath, sourceUrl, isPaid, notes)
                showAddDialog = false
            }
        )
    }

    if (ideaToEdit != null) {
        val target = ideaToEdit!!
        IdeaEditorDialog(
            initialIdea = target,
            onDismiss = { ideaToEdit = null },
            onSave = { title, imagePath, sourceUrl, isPaid, notes ->
                onUpdateIdea(
                    target.copy(
                        title = title,
                        imagePath = imagePath,
                        sourceUrl = sourceUrl,
                        isPaid = isPaid,
                        notes = notes
                    )
                )
                ideaToEdit = null
            }
        )
    }

    // Detail Dialog with Convert to Pattern action
    if (selectedIdeaForDetail != null) {
        val idea = selectedIdeaForDetail!!
        Dialog(onDismissRequest = { selectedIdeaForDetail = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = idea.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )

                        PaidBadge(isPaid = idea.isPaid)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!idea.imagePath.isNullOrBlank()) {
                        AsyncImage(
                            model = idea.imagePath,
                            contentDescription = idea.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (!idea.notes.isNullOrBlank()) {
                        Text(
                            text = idea.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Convert to Pattern Button
                    Button(
                        onClick = {
                            selectedIdeaForDetail = null
                            onConvertToPattern(
                                idea.title,
                                idea.sourceUrl,
                                idea.notes,
                                idea.imagePath
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pasar a Patrones", style = MaterialTheme.typography.labelMedium)
                    }

                    if (!idea.sourceUrl.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    val trimmed = idea.sourceUrl.trim()
                                    val formatted = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                                        "https://$trimmed"
                                    } else {
                                        trimmed
                                    }
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formatted))
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Abrir enlace", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                selectedIdeaForDetail = null
                                ideaToDelete = idea
                            }
                        ) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }

                        TextButton(
                            onClick = {
                                val target = idea
                                selectedIdeaForDetail = null
                                ideaToEdit = target
                            }
                        ) {
                            Text("Editar")
                        }

                        TextButton(onClick = { selectedIdeaForDetail = null }) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }
    }

    if (ideaToDelete != null) {
        val target = ideaToDelete!!
        AlertDialog(
            onDismissRequest = { ideaToDelete = null },
            title = { Text("Eliminar Idea") },
            text = { Text("¿Estás seguro de que deseas eliminar esta idea de tu galería?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteIdea(target)
                        ideaToDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { ideaToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun IdeaStaggeredCard(
    idea: IdeaEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF182026)
        ),
        border = BorderStroke(1.dp, IdeasAccent.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (!idea.imagePath.isNullOrBlank()) {
                    AsyncImage(
                        model = idea.imagePath,
                        contentDescription = idea.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        IdeasAccent.copy(alpha = 0.25f),
                                        IdeasAccent.copy(alpha = 0.08f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = IdeasAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Badge top corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    PaidBadge(isPaid = idea.isPaid)
                }
            }

            Text(
                text = idea.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun PaidBadge(isPaid: Boolean) {
    val bg = if (isPaid) Color(0xFFF59E0B) else Color(0xFF10B981)
    val textColor = if (isPaid) Color.Black else Color.White
    val textLabel = if (isPaid) "PAID" else "GRATIS"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Text(
            text = textLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaEditorDialog(
    initialIdea: IdeaEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, imagePath: String?, sourceUrl: String?, isPaid: Boolean, notes: String?) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(initialIdea?.title ?: "") }
    var sourceUrl by remember { mutableStateOf(initialIdea?.sourceUrl ?: "") }
    var notes by remember { mutableStateOf(initialIdea?.notes ?: "") }
    var isPaid by remember { mutableStateOf(initialIdea?.isPaid ?: false) }
    var imagePath by remember { mutableStateOf(initialIdea?.imagePath) }

    var isTitleError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localPath = MediaStorageHelper.saveImageToInternalStorage(context, uri)
            if (localPath != null) {
                imagePath = localPath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = if (initialIdea != null) "Editar Idea" else "Nueva Idea",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Image preview & selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!imagePath.isNullOrBlank()) {
                        AsyncImage(
                            model = imagePath,
                            contentDescription = "Foto de la idea",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Agregar foto",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Título de la idea") },
                    isError = isTitleError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isTitleError) {
                    Text(
                        text = "El título es obligatorio",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = sourceUrl,
                    onValueChange = { sourceUrl = it },
                    label = { Text("Enlace (opcional, YouTube/Instagram/Web)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Gratis / Paid Segmented Buttons
                Text(
                    text = "Tipo de acceso:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isPaid,
                        onClick = { isPaid = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Gratis")
                    }
                    SegmentedButton(
                        selected = isPaid,
                        onClick = { isPaid = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Paid")
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        isTitleError = true
                    } else {
                        onSave(
                            title.trim(),
                            imagePath,
                            sourceUrl.trim().takeIf { it.isNotBlank() },
                            isPaid,
                            notes.trim().takeIf { it.isNotBlank() }
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
