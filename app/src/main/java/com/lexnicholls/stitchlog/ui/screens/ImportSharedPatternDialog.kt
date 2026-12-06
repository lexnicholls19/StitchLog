package com.lexnicholls.stitchlog.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lexnicholls.stitchlog.util.LinkMetadataFetcher
import com.lexnicholls.stitchlog.util.MediaStorageHelper
import com.lexnicholls.stitchlog.util.VideoDownloadHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportSharedPatternDialog(
    sharedText: String?,
    sharedImageUri: Uri?,
    onDismiss: () -> Unit,
    onSavePattern: (name: String, youtubeUrl: String?, notes: String?, referencePhotoUri: String?, hasExtras: Boolean) -> Unit,
    onSaveUtility: (title: String, category: String?, sourceUrl: String?, localVideoPath: String?, notes: String?) -> Unit,
    onSaveReference: (name: String, url: String, notes: String?) -> Unit,
    onSaveIdea: (title: String, imagePath: String?, sourceUrl: String?, isPaid: Boolean, notes: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Patrones, 1: Ideas, 2: Referencias, 3: Utilidades

    var isLoading by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("Nuevo Patrón") }
    var category by remember { mutableStateOf("Técnicas") }
    var youtubeUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var detectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var hasExtras by remember { mutableStateOf(false) }
    var isPaid by remember { mutableStateOf(false) }

    var isCheckingVideo by remember { mutableStateOf(false) }
    var isVideoAvailable by remember { mutableStateOf(true) }

    var isDownloadingUtility by remember { mutableStateOf(false) }
    var downloadProgressText by remember { mutableStateOf("") }

    var isNameError by remember { mutableStateOf(false) }

    LaunchedEffect(sharedText, sharedImageUri) {
        isLoading = true
        if (sharedImageUri != null) {
            detectedPhotoUri = sharedImageUri.toString()
            name = "Nuevo Patrón"
            isLoading = false
        } else if (!sharedText.isNullOrBlank()) {
            val preview = LinkMetadataFetcher.fetchLinkPreview(sharedText)
            youtubeUrl = preview.url ?: sharedText.trim()
            if (!preview.title.isNullOrBlank()) {
                name = preview.title
            }
            if (!preview.imageUrl.isNullOrBlank()) {
                detectedPhotoUri = preview.imageUrl
            }
            isLoading = false
        } else {
            isLoading = false
        }
    }

    LaunchedEffect(youtubeUrl, selectedTabIndex) {
        if (selectedTabIndex == 3 && youtubeUrl.isNotBlank()) {
            isCheckingVideo = true
            isVideoAvailable = VideoDownloadHelper.isDownloadableVideo(context, youtubeUrl.trim())
            isCheckingVideo = false
        } else {
            isVideoAvailable = true
            isCheckingVideo = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Guardar Contenido Compartido",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            // FilterChips row for destination selector: Patrón | Idea | Ref. | Video
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    label = { Text("Patrón", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    label = { Text("Idea", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    label = { Text("Ref.", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    label = { Text("Video", maxLines = 1, softWrap = false) }
                )
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Analizando contenido...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (selectedTabIndex == 0) {
                    // MODE 0: PATRONES
                    if (!detectedPhotoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = detectedPhotoUri,
                            contentDescription = "Vista previa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Nombre del patrón") },
                        isError = isNameError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isNameError) {
                        Text(
                            text = "El nombre es obligatorio",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Enlace (YouTube o Instagram)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas del patrón (opcional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Adicionales",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Activa para agregar extras como suéteres o accesorios",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = hasExtras,
                            onCheckedChange = { hasExtras = it }
                        )
                    }
                } else if (selectedTabIndex == 1) {
                    // MODE 1: IDEAS
                    if (!detectedPhotoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = detectedPhotoUri,
                            contentDescription = "Foto de la idea",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Título de la idea") },
                        isError = isNameError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Enlace (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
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
                } else if (selectedTabIndex == 2) {
                    // MODE 2: REFERENCIAS
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Nombre del canal o página") },
                        isError = isNameError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Enlace del canal / página") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas (opcional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // MODE 3: UTILIDADES (VIDEO)
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (it.isNotBlank()) isNameError = false
                        },
                        label = { Text("Título de la utilidad") },
                        isError = isNameError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Categoría (opcional, ej. Técnicas)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Enlace del video") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isCheckingVideo) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                            Text(
                                text = "Verificando si es video...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else if (!isVideoAvailable && youtubeUrl.isNotBlank()) {
                        Text(
                            text = "Solo imágenes detectadas (se guardará el enlace sin descargar video)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

                    if (isDownloadingUtility) {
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
                    }
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = !isDownloadingUtility,
                    onClick = onDismiss
                ) {
                    Text("Cancelar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (!isLoading) {
                    when (selectedTabIndex) {
                        0 -> {
                            Button(
                                onClick = {
                                    if (name.isBlank()) {
                                        isNameError = true
                                    } else {
                                        scope.launch {
                                            var finalLocalPhotoPath: String? = null
                                            if (!detectedPhotoUri.isNullOrBlank()) {
                                                if (detectedPhotoUri!!.startsWith("http://") || detectedPhotoUri!!.startsWith("https://")) {
                                                    finalLocalPhotoPath = MediaStorageHelper.downloadImageToLocal(context, detectedPhotoUri!!)
                                                } else if (sharedImageUri != null) {
                                                    finalLocalPhotoPath = MediaStorageHelper.saveImageToInternalStorage(context, sharedImageUri)
                                                }
                                            }

                                            onSavePattern(
                                                name.trim(),
                                                youtubeUrl.trim().takeIf { it.isNotBlank() },
                                                notes.trim().takeIf { it.isNotBlank() },
                                                finalLocalPhotoPath,
                                                hasExtras
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text("Guardar Patrón")
                            }
                        }
                        1 -> {
                            Button(
                                onClick = {
                                    if (name.isBlank()) {
                                        isNameError = true
                                    } else {
                                        scope.launch {
                                            var finalLocalPhotoPath: String? = null
                                            if (!detectedPhotoUri.isNullOrBlank()) {
                                                if (detectedPhotoUri!!.startsWith("http://") || detectedPhotoUri!!.startsWith("https://")) {
                                                    finalLocalPhotoPath = MediaStorageHelper.downloadImageToLocal(context, detectedPhotoUri!!)
                                                } else if (sharedImageUri != null) {
                                                    finalLocalPhotoPath = MediaStorageHelper.saveImageToInternalStorage(context, sharedImageUri)
                                                }
                                            }

                                            onSaveIdea(
                                                name.trim(),
                                                finalLocalPhotoPath,
                                                youtubeUrl.trim().takeIf { it.isNotBlank() },
                                                isPaid,
                                                notes.trim().takeIf { it.isNotBlank() }
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text("Guardar Idea")
                            }
                        }
                        2 -> {
                            Button(
                                onClick = {
                                    if (name.isBlank()) {
                                        isNameError = true
                                    } else {
                                        onSaveReference(
                                            name.trim(),
                                            youtubeUrl.trim(),
                                            notes.trim().takeIf { it.isNotBlank() }
                                        )
                                    }
                                }
                            ) {
                                Text("Guardar Referencia")
                            }
                        }
                        else -> {
                            Button(
                                enabled = !isDownloadingUtility && !isCheckingVideo,
                                onClick = {
                                    if (name.isBlank()) {
                                        isNameError = true
                                    } else {
                                        scope.launch {
                                            var localPath: String? = null
                                            if (youtubeUrl.isNotBlank() && isVideoAvailable) {
                                                isDownloadingUtility = true
                                                downloadProgressText = "Iniciando descarga..."

                                                val downloadResult = VideoDownloadHelper.downloadVideo(
                                                    context = context,
                                                    url = youtubeUrl.trim(),
                                                    onProgress = { percent, _ ->
                                                        downloadProgressText = "Descargando: ${percent.toInt()}%"
                                                    }
                                                )
                                                localPath = downloadResult.first
                                                isDownloadingUtility = false
                                            }

                                            if (localPath == null && youtubeUrl.isNotBlank() && isVideoAvailable) {
                                                val isInstagram = youtubeUrl.contains("instagram.com") || youtubeUrl.contains("instagr.am")
                                                val toastMsg = if (isInstagram) {
                                                    "Instagram bloqueó la descarga o requiere inicio de sesión. Se guardó el enlace."
                                                } else {
                                                    "No se pudo descargar el video offline. Se guardó el enlace para reintentar luego."
                                                }
                                                Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
                                            }

                                            onSaveUtility(
                                                name.trim(),
                                                category.trim().takeIf { it.isNotBlank() },
                                                youtubeUrl.trim().takeIf { it.isNotBlank() },
                                                localPath,
                                                notes.trim().takeIf { it.isNotBlank() }
                                            )
                                        }
                                    }
                                }
                            ) {
                                if (isVideoAvailable && youtubeUrl.isNotBlank()) {
                                    Icon(Icons.Default.Download, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Descargar y Guardar")
                                } else {
                                    Icon(Icons.Default.Save, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Guardar Utilidad")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
