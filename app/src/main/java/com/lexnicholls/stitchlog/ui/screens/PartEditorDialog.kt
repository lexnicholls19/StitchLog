package com.lexnicholls.stitchlog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
import com.lexnicholls.stitchlog.util.RoundTextParser

@Composable
fun PartEditorDialog(
    initialPart: PatternPartEntity? = null,
    initialRounds: List<PatternRoundEntity> = emptyList(),
    defaultOrderIndex: Int = 0,
    defaultIsExtra: Boolean = false,
    showExtraToggle: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (title: String, baseNote: String?, footerNote: String?, rawRoundsText: String, isExtra: Boolean) -> Unit
) {
    val isEditing = initialPart != null

    val defaultTitlePrefix = if (defaultIsExtra) "A${defaultOrderIndex + 1}" else "P${defaultOrderIndex + 1}"
    var title by remember { mutableStateOf(initialPart?.title ?: "$defaultTitlePrefix: ${if (defaultIsExtra) "Adicional" else "Nueva Parte"}") }
    var baseNote by remember { mutableStateOf(initialPart?.baseNote ?: "") }
    var footerNote by remember { mutableStateOf(initialPart?.footerNote ?: "") }
    var isExtra by remember { mutableStateOf(initialPart?.isExtra ?: defaultIsExtra) }
    var rawRoundsText by remember {
        mutableStateOf(
            if (initialRounds.isNotEmpty()) {
                RoundTextParser.formatRoundsToText(initialRounds)
            } else {
                ""
            }
        )
    }

    var isTitleError by remember { mutableStateOf(false) }

    val parsedCount by remember {
        derivedStateOf {
            RoundTextParser.parseRounds(rawRoundsText, 0L).size
        }
    }

    val placeholderText = """
        R1: 6pb en AM (6)
        R2: 6 aum (12)
        R3-5: 12pb (12) - Rellenar
    """.trimIndent()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = if (isEditing) "Editar Parte" else if (isExtra) "Agregar Adicional" else "Agregar Parte",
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
                    label = { Text("Título (ej. ${if (isExtra) "A1: Sombrerito" else "P1: Cuerpo"})") },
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
                    value = baseNote,
                    onValueChange = { baseNote = it },
                    label = { Text("Nota de base (opcional, ej. BASE 7 Chains)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = footerNote,
                    onValueChange = { footerNote = it },
                    label = { Text("Nota al pie (opcional, ej. Rematar)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showExtraToggle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Es un adicional",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pertenece a la sección de accesorios o extras",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = isExtra,
                            onCheckedChange = { isExtra = it }
                        )
                    }
                }

                Column {
                    OutlinedTextField(
                        value = rawRoundsText,
                        onValueChange = { rawRoundsText = it },
                        label = { Text("Vueltas (una por línea)") },
                        placeholder = { Text(placeholderText) },
                        minLines = 5,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "$parsedCount ${if (parsedCount == 1) "fila detectada" else "filas detectadas"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (parsedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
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
                            baseNote.trim().takeIf { it.isNotBlank() },
                            footerNote.trim().takeIf { it.isNotBlank() },
                            rawRoundsText.trim(),
                            isExtra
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
