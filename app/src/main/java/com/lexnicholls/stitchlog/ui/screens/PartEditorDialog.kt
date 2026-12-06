package com.lexnicholls.stitchlog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onDismiss: () -> Unit,
    onSave: (title: String, baseNote: String?, footerNote: String?, rawRoundsText: String) -> Unit
) {
    val isEditing = initialPart != null

    var title by remember { mutableStateOf(initialPart?.title ?: "P${defaultOrderIndex + 1}: Nueva Parte") }
    var baseNote by remember { mutableStateOf(initialPart?.baseNote ?: "") }
    var footerNote by remember { mutableStateOf(initialPart?.footerNote ?: "") }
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
                text = if (isEditing) "Editar Parte" else "Agregar Parte",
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
                    label = { Text("Título de la parte (ej. P1: Cuerpo)") },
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
                            rawRoundsText.trim()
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
