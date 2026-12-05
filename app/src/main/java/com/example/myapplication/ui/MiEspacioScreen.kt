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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Publicacion
import com.example.myapplication.model.Proyecto
import com.example.myapplication.viewmodel.SeguimientoViewModel

@Composable
fun MiEspacioScreen(
    onBackClick: () -> Unit,
    onProyectoClick: (Int) -> Unit,
    viewModel: SeguimientoViewModel = viewModel()
) {
    val resumen = viewModel.resumen
    val indicadores = resumen.indicadores

    LaunchedEffect(Unit) { viewModel.actualizar() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(onClick = onBackClick) { Text("← Volver") }
            Text("Mi espacio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Tu panel personal de proyectos y publicaciones guardados en este dispositivo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IndicadorPersonalCard(
                    label = "En seguimiento",
                    value = indicadores.proyectosSeguidos,
                    modifier = Modifier.weight(1f)
                )
                IndicadorPersonalCard(
                    label = "En curso",
                    value = indicadores.proyectosEnCurso,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IndicadorPersonalCard(
                    label = "Finalizados",
                    value = indicadores.proyectosFinalizados,
                    modifier = Modifier.weight(1f)
                )
                IndicadorPersonalCard(
                    label = "Publicaciones",
                    value = indicadores.publicacionesGuardadas,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text("Mis proyectos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        if (resumen.proyectos.isEmpty()) {
            item {
                Text(
                    "Todavía no sigues proyectos. Usa “Seguir proyecto” desde el inicio para crear tu lista.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(resumen.proyectos, key = { "tracked-project-${it.id}" }) { proyecto ->
                ProyectoEnSeguimientoCard(proyecto, onClick = { onProyectoClick(proyecto.id) }) {
                    viewModel.alternarProyecto(proyecto.id)
                }
            }
        }

        item {
            Text("Publicaciones destacadas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("Las más recientes disponibles", style = MaterialTheme.typography.bodySmall)
        }
        if (resumen.publicacionesDestacadas.isEmpty()) {
            item { Text("No hay publicaciones disponibles todavía.") }
        } else {
            items(resumen.publicacionesDestacadas, key = { "featured-publication-${it.id}" }) { publicacion ->
                PublicacionSeguimientoCard(
                    publicacion = publicacion,
                    guardada = publicacion.id in resumen.seguimiento.publicacionIds,
                    onToggle = { viewModel.alternarPublicacion(publicacion.id) }
                )
            }
        }

        if (resumen.publicaciones.isNotEmpty()) {
            item {
                Text("Mis publicaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            items(resumen.publicaciones, key = { "saved-publication-${it.id}" }) { publicacion ->
                PublicacionSeguimientoCard(
                    publicacion = publicacion,
                    guardada = true,
                    onToggle = { viewModel.alternarPublicacion(publicacion.id) }
                )
            }
        }
    }
}

@Composable
private fun IndicadorPersonalCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ProyectoEnSeguimientoCard(proyecto: Proyecto, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(proyecto.titulo, fontWeight = FontWeight.SemiBold)
            }
            Text("${proyecto.anio} · ${proyecto.estado}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            val progreso = when {
                proyecto.estado.contains("finaliz", ignoreCase = true) -> 1f
                proyecto.estado.contains("ejec", ignoreCase = true) ||
                    proyecto.estado.contains("curso", ignoreCase = true) -> 0.5f
                else -> 0.1f
            }
            LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = onRemove) { Text("Dejar de seguir") }
        }
    }
}

@Composable
private fun PublicacionSeguimientoCard(
    publicacion: Publicacion,
    guardada: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(publicacion.titulo, fontWeight = FontWeight.SemiBold)
            Text("${publicacion.autor} · ${publicacion.anio}", style = MaterialTheme.typography.bodySmall)
            Text(
                if (publicacion.requiereToken) "Requiere E-Token" else "Acceso libre",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            TextButton(onClick = onToggle) {
                Text(if (guardada) "Quitar de guardadas" else "Guardar publicación")
            }
        }
    }
}
