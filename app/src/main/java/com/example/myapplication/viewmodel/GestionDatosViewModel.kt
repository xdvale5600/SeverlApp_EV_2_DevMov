package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.InvestigadorRequest
import com.example.myapplication.model.LineaInvestigacionRequest
import com.example.myapplication.model.ProyectoRequest
import com.example.myapplication.model.PublicacionRequest
import com.example.myapplication.repository.Repository
import com.google.gson.JsonObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class RecursoCrud(val label: String) {
    LINEAS("Líneas"),
    INVESTIGADORES("Investigadores"),
    PROYECTOS("Proyectos"),
    PUBLICACIONES("Publicaciones")
}

data class RegistroCrud(
    val id: Int,
    val title: String,
    val detail: String
)

data class GestionDatosUiState(
    val recurso: RecursoCrud = RecursoCrud.LINEAS,
    val registros: List<RegistroCrud> = emptyList(),
    val cargando: Boolean = false,
    val editingId: Int? = null,
    val formValues: List<String> = emptyList(),
    val originalValues: List<String> = emptyList(),
    val patchMode: Boolean = false,
    val deleteId: Int? = null,
    val error: String? = null
)

class GestionDatosViewModel : ViewModel() {
    var uiState by mutableStateOf(GestionDatosUiState())
        private set

    init {
        refreshLocalRecords()
    }

    fun selectResource(resource: RecursoCrud) {
        uiState = GestionDatosUiState(recurso = resource)
        refreshLocalRecords()
    }

    fun reloadFromApi() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            try {
                val loaded = Repository.cargarDesdeApi()
                refreshLocalRecords()
                uiState = uiState.copy(
                    cargando = false,
                    error = if (loaded) null else "No se pudo cargar ningún recurso desde Xano."
                )
            } catch (error: IOException) {
                uiState = uiState.copy(cargando = false, error = error.message ?: "No se pudo conectar con Xano.")
            } catch (error: HttpException) {
                uiState = uiState.copy(cargando = false, error = error.message())
            } catch (error: CancellationException) {
                throw error
            }
        }
    }

    fun startCreate() {
        uiState = uiState.copy(
            editingId = null,
            formValues = emptyValues(uiState.recurso),
            originalValues = emptyValues(uiState.recurso),
            patchMode = false,
            error = null
        )
    }

    fun startEdit(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            try {
                val values = when (uiState.recurso) {
                    RecursoCrud.LINEAS -> Repository.obtenerLinea(id).let {
                        listOf(it.titulo, it.descripcion)
                    }
                    RecursoCrud.INVESTIGADORES -> Repository.obtenerInvestigador(id).let {
                        listOf(it.idLinea.toString(), it.nombre, it.especialidad)
                    }
                    RecursoCrud.PROYECTOS -> Repository.obtenerProyecto(id).let {
                        listOf(it.idInvestigador.toString(), it.titulo, it.anio.toString(), it.estado)
                    }
                    RecursoCrud.PUBLICACIONES -> Repository.obtenerPublicacion(id).let {
                        listOf(it.idProyecto.toString(), it.titulo, it.autor, it.anio.toString(), it.requiereToken.toString())
                    }
                }
                uiState = uiState.copy(
                    cargando = false,
                    editingId = id,
                    formValues = values,
                    originalValues = values,
                    patchMode = false
                )
            } catch (error: IOException) {
                uiState = uiState.copy(cargando = false, error = error.message ?: "No se pudo conectar con Xano.")
            } catch (error: HttpException) {
                uiState = uiState.copy(cargando = false, error = error.message())
            } catch (error: CancellationException) {
                throw error
            }
        }
    }

    fun onFieldChanged(index: Int, value: String) {
        uiState = uiState.copy(formValues = uiState.formValues.updated(index, value), error = null)
    }

    fun setPatchMode(enabled: Boolean) {
        uiState = uiState.copy(patchMode = enabled)
    }

    fun dismissEditor() {
        uiState = uiState.copy(editingId = null, formValues = emptyList(), originalValues = emptyList(), error = null)
    }

    fun requestDelete(id: Int) {
        uiState = uiState.copy(deleteId = id, error = null)
    }

    fun dismissDelete() {
        uiState = uiState.copy(deleteId = null)
    }

    fun confirmDelete() {
        val id = uiState.deleteId ?: return
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            try {
                when (uiState.recurso) {
                    RecursoCrud.LINEAS -> Repository.eliminarLinea(id)
                    RecursoCrud.INVESTIGADORES -> Repository.eliminarInvestigador(id)
                    RecursoCrud.PROYECTOS -> Repository.eliminarProyecto(id)
                    RecursoCrud.PUBLICACIONES -> Repository.eliminarPublicacion(id)
                }
                uiState = uiState.copy(deleteId = null)
                refreshLocalRecords()
            } catch (error: IOException) {
                uiState = uiState.copy(error = error.message ?: "No se pudo conectar con Xano.")
            } catch (error: HttpException) {
                uiState = uiState.copy(error = error.message())
            } catch (error: CancellationException) {
                throw error
            } finally {
                uiState = uiState.copy(cargando = false)
            }
        }
    }

    fun save() {
        val state = uiState
        val values = state.formValues
        val validationError = validate(state.recurso, values)
        if (validationError != null) {
            uiState = uiState.copy(error = validationError)
            return
        }
        if (state.editingId != null && state.patchMode && state.formValues == state.originalValues) {
            uiState = uiState.copy(error = "No hay campos modificados para enviar.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            try {
                when (state.recurso) {
                    RecursoCrud.LINEAS -> {
                        val request = LineaInvestigacionRequest(values[0].trim(), values[1].trim())
                        when {
                            state.editingId == null -> Repository.crearLinea(request)
                            state.patchMode -> Repository.actualizarParcialmenteLinea(
                                state.editingId,
                                patchFields(state.recurso, values, state.originalValues)
                            )
                            else -> Repository.reemplazarLinea(state.editingId, request)
                        }
                    }
                    RecursoCrud.INVESTIGADORES -> {
                        val request = InvestigadorRequest(values[0].toInt(), values[1].trim(), values[2].trim())
                        when {
                            state.editingId == null -> Repository.crearInvestigador(request)
                            state.patchMode -> Repository.actualizarParcialmenteInvestigador(
                                state.editingId,
                                patchFields(state.recurso, values, state.originalValues)
                            )
                            else -> Repository.reemplazarInvestigador(state.editingId, request)
                        }
                    }
                    RecursoCrud.PROYECTOS -> {
                        val request = ProyectoRequest(values[0].toInt(), values[1].trim(), values[2].toInt(), values[3].trim())
                        when {
                            state.editingId == null -> Repository.crearProyecto(request)
                            state.patchMode -> Repository.actualizarParcialmenteProyecto(
                                state.editingId,
                                patchFields(state.recurso, values, state.originalValues)
                            )
                            else -> Repository.reemplazarProyecto(state.editingId, request)
                        }
                    }
                    RecursoCrud.PUBLICACIONES -> {
                        val request = PublicacionRequest(
                            values[0].toInt(),
                            values[1].trim(),
                            values[2].trim(),
                            values[3].toInt(),
                            values[4].toBooleanStrict()
                        )
                        when {
                            state.editingId == null -> Repository.crearPublicacion(request)
                            state.patchMode -> Repository.actualizarParcialmentePublicacion(
                                state.editingId,
                                patchFields(state.recurso, values, state.originalValues)
                            )
                            else -> Repository.reemplazarPublicacion(state.editingId, request)
                        }
                    }
                }
                dismissEditor()
                refreshLocalRecords()
            } catch (error: IOException) {
                uiState = uiState.copy(error = error.message ?: "No se pudo conectar con Xano.")
            } catch (error: HttpException) {
                uiState = uiState.copy(error = error.message())
            } catch (error: CancellationException) {
                throw error
            } finally {
                uiState = uiState.copy(cargando = false)
            }
        }
    }

    private fun refreshLocalRecords() {
        val records = when (uiState.recurso) {
            RecursoCrud.LINEAS -> Repository.lineas.map { RegistroCrud(it.id, it.titulo, it.descripcion) }
            RecursoCrud.INVESTIGADORES -> Repository.investigadores.map {
                RegistroCrud(it.id, it.nombre, "${it.especialidad} · Línea ${it.idLinea}")
            }
            RecursoCrud.PROYECTOS -> Repository.proyectos.map {
                RegistroCrud(it.id, it.titulo, "${it.anio} · ${it.estado}")
            }
            RecursoCrud.PUBLICACIONES -> Repository.publicaciones.map {
                RegistroCrud(it.id, it.titulo, "${it.autor} · ${it.anio}")
            }
        }
        uiState = uiState.copy(registros = records)
    }

    private fun emptyValues(resource: RecursoCrud): List<String> = when (resource) {
        RecursoCrud.LINEAS -> listOf("", "")
        RecursoCrud.INVESTIGADORES -> listOf("", "", "")
        RecursoCrud.PROYECTOS -> listOf("", "", "", "")
        RecursoCrud.PUBLICACIONES -> listOf("", "", "", "", "true")
    }

    private fun validate(resource: RecursoCrud, values: List<String>): String? {
        val requiredValues = values.filterIndexed { index, _ ->
            resource != RecursoCrud.PUBLICACIONES || index != 4
        }
        if (requiredValues.any(String::isBlank)) {
            return "Completa todos los campos."
        }
        val numericIndices = when (resource) {
            RecursoCrud.LINEAS -> emptyList()
            RecursoCrud.INVESTIGADORES -> listOf(0)
            RecursoCrud.PROYECTOS -> listOf(0, 2)
            RecursoCrud.PUBLICACIONES -> listOf(0, 3)
        }
        if (numericIndices.any { values[it].toIntOrNull() == null }) {
            return "Los identificadores y el año deben ser números enteros."
        }
        return null
    }

    private fun patchFields(resource: RecursoCrud, values: List<String>, originals: List<String>): JsonObject {
        val json = JsonObject()
        val keys = when (resource) {
            RecursoCrud.LINEAS -> listOf("titulo", "descripcion")
            RecursoCrud.INVESTIGADORES -> listOf("id_linea", "nombre", "especialidad")
            RecursoCrud.PROYECTOS -> listOf("id_investigador", "titulo", "anio", "estado")
            RecursoCrud.PUBLICACIONES -> listOf("id_proyecto", "titulo", "autor", "anio", "requiere_token")
        }
        values.forEachIndexed { index, value ->
            if (value != originals[index]) {
                when {
                    resource == RecursoCrud.PUBLICACIONES && index == 4 ->
                        json.addProperty(keys[index], value.toBooleanStrict())
                    index in when (resource) {
                        RecursoCrud.LINEAS -> emptyList()
                        RecursoCrud.INVESTIGADORES -> listOf(0)
                        RecursoCrud.PROYECTOS -> listOf(0, 2)
                        RecursoCrud.PUBLICACIONES -> listOf(0, 3)
                    } -> json.addProperty(keys[index], value.toInt())
                    else -> json.addProperty(keys[index], value.trim())
                }
            }
        }
        return json
    }

    private fun List<String>.updated(index: Int, value: String): List<String> =
        mapIndexed { current, old -> if (current == index) value else old }
}
