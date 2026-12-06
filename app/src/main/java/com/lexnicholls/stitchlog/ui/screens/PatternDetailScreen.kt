package com.lexnicholls.stitchlog.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.relations.PatternWithParts
import com.lexnicholls.stitchlog.util.MediaStorageHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternDetailScreen(
    patternWithParts: PatternWithParts?,
    onBackClick: () -> Unit,
    onPartClick: (Long) -> Unit,
    onEditPattern: (PatternEntity) -> Unit,
    onDeletePattern: (Long) -> Unit,
    onAddPartClick: (isExtra: Boolean) -> Unit,
    onEditPartClick: (PatternPartEntity) -> Unit,
    onDeletePartClick: (Long) -> Unit
) {
    val context = LocalContext.current

    var showEditPatternDialog by remember { mutableStateOf(false) }
    var showDeletePatternConfirm by remember { mutableStateOf(false) }
    var partToDeleteId by remember { mutableStateOf<Long?>(null) }

    var zoomImageInfo by remember { mutableStateOf<ZoomImageInfo?>(null) }

    // Launchers for photos
    val refPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && patternWithParts != null) {
            val currentPattern = patternWithParts.pattern
            MediaStorageHelper.deleteLocalMediaFile(currentPattern.referencePhotoUri)
            val newPath = MediaStorageHelper.saveImageToInternalStorage(context, uri)
            if (newPath != null) {
                onEditPattern(currentPattern.copy(referencePhotoUri = newPath))
            }
        }
    }

    val resultPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && patternWithParts != null) {
            val currentPattern = patternWithParts.pattern
            MediaStorageHelper.deleteLocalMediaFile(currentPattern.myResultPhotoUri)
            val newPath = MediaStorageHelper.saveImageToInternalStorage(context, uri)
            if (newPath != null) {
                onEditPattern(currentPattern.copy(myResultPhotoUri = newPath))
            }
        }
    }

    // Launcher for PDF
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && patternWithParts != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onEditPattern(patternWithParts.pattern.copy(pdfUri = uri.toString()))
        }
    }

    if (patternWithParts == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalle del Patrón") },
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

    val pattern = patternWithParts.pattern
    val allParts = patternWithParts.parts.sortedBy { it.orderIndex }
    val baseParts = allParts.filter { !it.isExtra }
    val extraParts = allParts.filter { it.isExtra }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pattern.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditPatternDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar patrón")
                    }
                    IconButton(onClick = { showDeletePatternConfirm = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar patrón",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photos Section (Side-by-side cards for Reference & Result)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Card: Reference Photo
                    PhotoCard(
                        title = "Referencia",
                        photoUri = pattern.referencePhotoUri,
                        modifier = Modifier.weight(1f),
                        onAddPhoto = {
                            refPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onPhotoClick = {
                            zoomImageInfo = ZoomImageInfo(
                                title = "Foto de Referencia",
                                photoUri = pattern.referencePhotoUri!!,
                                isReference = true
                            )
                        }
                    )

                    // Right Card: My Result Photo
                    PhotoCard(
                        title = "Mi Resultado",
                        photoUri = pattern.myResultPhotoUri,
                        modifier = Modifier.weight(1f),
                        onAddPhoto = {
                            resultPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onPhotoClick = {
                            zoomImageInfo = ZoomImageInfo(
                                title = "Foto de Mi Resultado",
                                photoUri = pattern.myResultPhotoUri!!,
                                isReference = false
                            )
                        }
                    )
                }
            }

            // Pattern Info Header (Notes & External Controls)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (!pattern.notes.isNullOrBlank()) {
                            Text(
                                text = "Notas del patrón:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pattern.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // External Links: YouTube / Instagram & PDF Controls
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!pattern.youtubeUrl.isNullOrBlank()) {
                                val urlLower = pattern.youtubeUrl.lowercase()
                                val (buttonText, containerColor, contentColor) = when {
                                    urlLower.contains("instagram.com") || urlLower.contains("instagr.am") -> Triple(
                                        "Ver tutorial en Instagram",
                                        MaterialTheme.colorScheme.tertiaryContainer,
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    urlLower.contains("youtube.com") || urlLower.contains("youtu.be") -> Triple(
                                        "Ver tutorial en YouTube",
                                        MaterialTheme.colorScheme.errorContainer,
                                        MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    else -> Triple(
                                        "Abrir enlace de referencia",
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                FilledTonalButton(
                                    onClick = {
                                        try {
                                            val trimmed = pattern.youtubeUrl.trim()
                                            val formattedUrl = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                                                "https://$trimmed"
                                            } else {
                                                trimmed
                                            }
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl))
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = containerColor,
                                        contentColor = contentColor
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(buttonText, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            // PDF Controls
                            if (pattern.pdfUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        pdfLauncher.launch(arrayOf("application/pdf"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Adjuntar PDF", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            try {
                                                val pdfUri = Uri.parse(pattern.pdfUri)
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(pdfUri, "application/pdf")
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(intent)
                                            } catch (_: ActivityNotFoundException) {
                                                Toast.makeText(
                                                    context,
                                                    "No hay aplicación instalada para ver archivos PDF",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "No se pudo abrir el PDF", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Abrir PDF", style = MaterialTheme.typography.labelMedium)
                                    }

                                    IconButton(
                                        onClick = {
                                            pdfLauncher.launch(arrayOf("application/pdf"))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Cambiar PDF",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            onEditPattern(pattern.copy(pdfUri = null))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Quitar PDF",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Base Parts Section Header + Add Part Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Partes del Patrón",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FilledTonalButton(
                        onClick = { onAddPartClick(false) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar Parte", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Base Parts List
            items(baseParts, key = { it.id }) { part ->
                PartItemCard(
                    part = part,
                    onClick = { onPartClick(part.id) },
                    onEditClick = { onEditPartClick(part) },
                    onDeleteClick = { partToDeleteId = part.id }
                )
            }

            // Optional Section: "Adicionales" (if pattern.hasExtras == true)
            if (pattern.hasExtras) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Adicionales",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "Accesorios y extras del patrón",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FilledTonalButton(
                            onClick = { onAddPartClick(true) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar Adicional", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (extraParts.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                text = "No hay adicionales guardados aún. Toca + Agregar Adicional para añadir accesorios.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(extraParts, key = { it.id }) { part ->
                        PartItemCard(
                            part = part,
                            onClick = { onPartClick(part.id) },
                            onEditClick = { onEditPartClick(part) },
                            onDeleteClick = { partToDeleteId = part.id }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showEditPatternDialog) {
        PatternEditorDialog(
            pattern = pattern,
            onDismiss = { showEditPatternDialog = false },
            onSave = { updated ->
                onEditPattern(updated)
                showEditPatternDialog = false
            }
        )
    }

    if (showDeletePatternConfirm) {
        AlertDialog(
            onDismissRequest = { showDeletePatternConfirm = false },
            title = { Text("Eliminar Patrón") },
            text = { Text("¿Estás seguro de que deseas eliminar este patrón? Se borrarán todas sus partes y vueltas.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePattern(pattern.id)
                        showDeletePatternConfirm = false
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePatternConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (partToDeleteId != null) {
        val partId = partToDeleteId!!
        AlertDialog(
            onDismissRequest = { partToDeleteId = null },
            title = { Text("Eliminar Parte") },
            text = { Text("¿Estás seguro de que deseas eliminar esta parte del patrón?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePartClick(partId)
                        partToDeleteId = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { partToDeleteId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Zoom Image Dialog
    if (zoomImageInfo != null) {
        val info = zoomImageInfo!!
        Dialog(onDismissRequest = { zoomImageInfo = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = info.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    AsyncImage(
                        model = info.photoUri,
                        contentDescription = info.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                zoomImageInfo = null
                                MediaStorageHelper.deleteLocalMediaFile(info.photoUri)
                                if (info.isReference) {
                                    onEditPattern(pattern.copy(referencePhotoUri = null))
                                } else {
                                    onEditPattern(pattern.copy(myResultPhotoUri = null))
                                }
                            }
                        ) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }

                        TextButton(
                            onClick = {
                                zoomImageInfo = null
                                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                if (info.isReference) {
                                    refPhotoLauncher.launch(request)
                                } else {
                                    resultPhotoLauncher.launch(request)
                                }
                            }
                        ) {
                            Text("Cambiar")
                        }

                        TextButton(onClick = { zoomImageInfo = null }) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }
    }
}

private data class ZoomImageInfo(
    val title: String,
    val photoUri: String,
    val isReference: Boolean
)

@Composable
private fun PhotoCard(
    title: String,
    photoUri: String?,
    modifier: Modifier = Modifier,
    onAddPhoto: () -> Unit,
    onPhotoClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable {
                if (photoUri.isNullOrBlank()) {
                    onAddPhoto()
                } else {
                    onPhotoClick()
                }
            },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        if (!photoUri.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Agregar foto",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PartItemCard(
    part: PatternPartEntity,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isExtra = part.isExtra
    val badgeBgColor = if (isExtra) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    val badgeTextColor = if (isExtra) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
    val badgeLabel = if (isExtra && !part.title.startsWith("A")) "A${part.orderIndex + 1}" else (part.orderIndex + 1).toString()

    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBgColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = part.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                if (!part.baseNote.isNullOrBlank()) {
                    Text(
                        text = part.baseNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Progreso: Vuelta ${part.currentRoundIndex + 1} (sub-vuelta ${part.currentSubRound})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isExtra) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }

            // 3-Dots Overflow Menu
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEditClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        onClick = {
                            showMenu = false
                            onDeleteClick()
                        }
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir contador",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
