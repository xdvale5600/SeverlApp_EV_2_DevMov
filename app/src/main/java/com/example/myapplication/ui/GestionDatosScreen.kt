package com.example.myapplication.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.viewmodel.GestionDatosViewModel
import com.example.myapplication.viewmodel.RecursoCrud

@Composable
fun GestionDatosScreen(
    onBackClick: () -> Unit,
    viewModel: GestionDatosViewModel = viewModel()
) {
    val state = viewModel.uiState
    val fields = when (state.recurso) {
        RecursoCrud.LINEAS -> listOf("Título", "Descripción")
        RecursoCrud.INVESTIGADORES -> listOf("ID de línea", "Nombre", "Especialidad")
        RecursoCrud.PROYECTOS -> listOf("ID de investigador", "Título", "Año", "Estado")
        RecursoCrud.PUBLICACIONES -> listOf("ID de proyecto", "Título", "Autor", "Año", "Requiere E-Token")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBackClick) { Text("← Volver") }
        Text(
            text = "Administrar datos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecursoCrud.values().forEach { resource ->
                FilterChip(
                    selected = state.recurso == resource,
                    onClick = { viewModel.selectResource(resource) },
                    label = { Text(resource.label) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::startCreate, enabled = !state.cargando) {
                Text("Crear")
            }
            OutlinedButton(onClick = viewModel::reloadFromApi, enabled = !state.cargando) {
                Text(if (state.cargando) "Cargando..." else "Recargar")
            }
        }
        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.registros, key = { "${state.recurso.name}-${it.id}" }) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(record.title, fontWeight = FontWeight.SemiBold)
                        Text(record.detail, style = MaterialTheme.typography.bodySmall)
                        Text("ID: ${record.id}", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = { viewModel.startEdit(record.id) },
                                enabled = !state.cargando
                            ) { Text("Editar") }
                            TextButton(
                                onClick = { viewModel.requestDelete(record.id) },
                                enabled = !state.cargando
                            ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }

    if (state.editingId != null || state.formValues.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = viewModel::dismissEditor,
            title = { Text(if (state.editingId == null) "Crear ${state.recurso.label.lowercase()}" else "Editar registro") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fields.forEachIndexed { index, label ->
                        if (state.recurso == RecursoCrud.PUBLICACIONES && index == 4) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = state.formValues[index].toBoolean(),
                                    onCheckedChange = { viewModel.onFieldChanged(index, it.toString()) }
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = state.formValues[index],
                                onValueChange = { viewModel.onFieldChanged(index, it) },
                                label = { Text(label) },
                                singleLine = index != 1 || state.recurso != RecursoCrud.LINEAS,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (state.editingId != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = state.patchMode,
                                onCheckedChange = viewModel::setPatchMode
                            )
                            Text("Enviar solo campos cambiados (PATCH)")
                        }
                    }
                    state.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::save, enabled = !state.cargando) {
                    Text(if (state.editingId == null) "Crear" else if (state.patchMode) "Actualizar (PATCH)" else "Reemplazar (PUT)")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissEditor) { Text("Cancelar") }
            }
        )
    }

    state.deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDelete,
            title = { Text("Eliminar registro") },
            text = { Text("¿Seguro que quieres eliminar el registro $id?") },
            confirmButton = {
                Button(onClick = viewModel::confirmDelete, enabled = !state.cargando) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDelete) { Text("Cancelar") }
            }
        )
    }
}
