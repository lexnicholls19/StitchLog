package com.lexnicholls.stitchlog.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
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
import coil.compose.AsyncImage
import com.lexnicholls.stitchlog.data.local.entities.UtilityEntity
import com.lexnicholls.stitchlog.ui.theme.DarkBackground
import com.lexnicholls.stitchlog.ui.theme.UtilitiesAccent
import com.lexnicholls.stitchlog.util.VideoDownloadHelper
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilitiesScreen(
    utilities: List<UtilityEntity>,
    onUtilityClick: (Long) -> Unit,
    onCreateUtility: (title: String, category: String?, sourceUrl: String?, localVideoPath: String?, notes: String?) -> Unit,
    onUpdateUtility: (UtilityEntity) -> Unit,
    onDeleteUtility: (UtilityEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var utilityToDelete by remember { mutableStateOf<UtilityEntity?>(null) }
    var utilityOptionsTarget by remember { mutableStateOf<UtilityEntity?>(null) }

    var isRedownloading by remember { mutableStateOf(false) }
    var redownloadProgressText by remember { mutableStateOf("") }
    var isUpdatingEngine by remember { mutableStateOf(false) }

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
                        colors = listOf(UtilitiesAccent.copy(alpha = 0.18f), Color.Transparent)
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
                            text = "Utilidades",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Videos y Guías Offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        enabled = !isUpdatingEngine,
                        onClick = {
                            scope.launch {
                                isUpdatingEngine = true
                                Toast.makeText(context, "Actualizando motor de descargas...", Toast.LENGTH_SHORT).show()
                                val success = VideoDownloadHelper.updateYtDlpIfNeeded(context, force = true)
                                isUpdatingEngine = false
                                if (success) {
                                    Toast.makeText(context, "Motor de descargas actualizado correctamente", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "No se pudo actualizar el motor de descargas", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        if (isUpdatingEngine) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar motor de descargas",
                                tint = UtilitiesAccent
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = UtilitiesAccent,
                    contentColor = Color.Black
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar utilidad"
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (utilities.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = UtilitiesAccent.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No tienes utilidades o videos guardados",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Toca + para descargar o agregar tu primera técnica",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(utilities, key = { it.id }) { utility ->
                            val localFile = utility.localVideoPath?.let { File(it) }
                            val isOfflineValid = localFile != null && localFile.exists() && localFile.length() > 0

                            UtilityCard(
                                utility = utility,
                                isOfflineValid = isOfflineValid,
                                onClick = {
                                    if (isOfflineValid) {
                                        onUtilityClick(utility.id)
                                    } else {
                                        utilityOptionsTarget = utility
                                    }
                                },
                                onDeleteClick = { utilityToDelete = utility }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddUtilityDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, category, sourceUrl, localVideoPath, notes ->
                onCreateUtility(title, category, sourceUrl, localVideoPath, notes)
                showAddDialog = false
            }
        )
    }

    // Non-offline Utility Options Dialog
    if (utilityOptionsTarget != null) {
        val target = utilityOptionsTarget!!
        AlertDialog(
            onDismissRequest = {
                if (!isRedownloading) utilityOptionsTarget = null
            },
            shape = RoundedCornerShape(16.dp),
            title = { Text(target.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Esta utilidad aún no tiene un video guardado offline.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (isRedownloading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text(
                                text = if (redownloadProgressText.isNotBlank()) redownloadProgressText else "Descargando...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        if (!target.sourceUrl.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    try {
                                        val trimmed = target.sourceUrl.trim()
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
                                Text("Abrir enlace externo")
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isRedownloading = true
                                        redownloadProgressText = "Iniciando descarga..."
                                        val result = VideoDownloadHelper.downloadVideo(
                                            context = context,
                                            url = target.sourceUrl,
                                            onProgress = { percent, _ ->
                                                redownloadProgressText = "Descargando: ${percent.toInt()}%"
                                            }
                                        )
                                        isRedownloading = false
                                        if (result.first != null) {
                                            onUpdateUtility(
                                                target.copy(
                                                    localVideoPath = result.first,
                                                    thumbnailPath = result.second
                                                )
                                            )
                                            Toast.makeText(context, "¡Video descargado offline!", Toast.LENGTH_SHORT).show()
                                            utilityOptionsTarget = null
                                        } else {
                                            Toast.makeText(context, "No se pudo descargar el video", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Descargar para ver offline")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (!isRedownloading) {
                    TextButton(onClick = { utilityOptionsTarget = null }) {
                        Text("Cerrar")
                    }
                }
            }
        )
    }

    if (utilityToDelete != null) {
        val target = utilityToDelete!!
        AlertDialog(
            onDismissRequest = { utilityToDelete = null },
            title = { Text("Eliminar Utilidad") },
            text = { Text("¿Estás seguro de que deseas eliminar esta utilidad y sus archivos de video guardados?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteUtility(target)
                        utilityToDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { utilityToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun UtilityCard(
    utility: UtilityEntity,
    isOfflineValid: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF182026)
        ),
        border = BorderStroke(1.dp, UtilitiesAccent.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                UtilitiesAccent.copy(alpha = 0.25f),
                                UtilitiesAccent.copy(alpha = 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!utility.thumbnailPath.isNullOrBlank()) {
                    AsyncImage(
                        model = utility.thumbnailPath,
                        contentDescription = utility.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Play icon overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = UtilitiesAccent,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = utility.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (isOfflineValid) {
                        Badge(containerColor = UtilitiesAccent) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DownloadDone,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = Color.Black
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }

                if (!utility.category.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = utility.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = UtilitiesAccent
                    )
                }

                if (!utility.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = utility.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar utilidad",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun AddUtilityDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, category: String?, sourceUrl: String?, localVideoPath: String?, notes: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Técnicas") }
    var urlInput by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var downloadedPath by remember { mutableStateOf<String?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgressText by remember { mutableStateOf("") }
    var isTitleError by remember { mutableStateOf(false) }

    // Video picker launcher
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val localResult = VideoDownloadHelper.copyLocalVideoToInternalStorage(context, uri)
            if (localResult.first != null) {
                downloadedPath = localResult.first
                Toast.makeText(context, "Video local cargado correctamente", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Error al copiar el video", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Nueva Utilidad / Video",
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
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Título (ej. Técnica de Bloqueo)") },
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
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría (ej. Técnicas, Puntos, Bloqueo)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Enlace (YouTube o Instagram)") },
                    placeholder = { Text("https://youtube.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isDownloading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(
                            text = if (downloadProgressText.isNotBlank()) downloadProgressText else "Descargando video...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (urlInput.isNotBlank()) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        isDownloading = true
                                        downloadProgressText = "Iniciando descarga..."
                                        val result = VideoDownloadHelper.downloadVideo(
                                            context = context,
                                            url = urlInput.trim(),
                                            onProgress = { percent, _ ->
                                                downloadProgressText = "Descargando: ${percent.toInt()}%"
                                            }
                                        )
                                        isDownloading = false
                                        if (result.first != null) {
                                            downloadedPath = result.first
                                            Toast.makeText(context, "¡Video descargado offline!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "No se pudo descargar. Se guardará el enlace.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Descargar", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                videoPickerLauncher.launch("video/*")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Video local", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (!downloadedPath.isNullOrBlank()) {
                    Text(
                        text = "✓ Video listo para ver offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de la guía (opcional)") },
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
                            category.trim().takeIf { it.isNotBlank() },
                            urlInput.trim().takeIf { it.isNotBlank() },
                            downloadedPath,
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
