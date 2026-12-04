package com.example.myapplication.repository

import com.example.myapplication.remote.RetrofitInstance
import com.example.myapplication.model.LineaInvestigacion
import com.example.myapplication.model.Investigador
import com.example.myapplication.model.InvestigadorRequest
import com.example.myapplication.model.LineaInvestigacionRequest
import com.example.myapplication.model.Proyecto
import com.example.myapplication.model.ProyectoRequest
import com.example.myapplication.model.Publicacion
import com.example.myapplication.model.PublicacionRequest
import com.google.gson.JsonObject
import retrofit2.HttpException
import retrofit2.Response
import kotlinx.coroutines.CancellationException

data class ApiLoadResult(val errors: Map<String, String>) {
    val message: String?
        get() = errors.entries.takeIf { it.isNotEmpty() }?.joinToString("; ") { (resource, error) ->
            "$resource: $error"
        }
}

object Repository {

    @Volatile
    var lineas: List<LineaInvestigacion> = listOf(
        LineaInvestigacion(
            id = 1,
            titulo = "Bioproductos y Biorrefinería",
            descripcion = "Desarrollo de materiales sustentables, adhesivos verdes y compuestos de alto valor derivados de biomasa forestal."
        ),
        LineaInvestigacion(
            id = 2,
            titulo = "Edificación de Alto Rendimiento en Madera",
            descripcion = "Innovación en sistemas constructivos industrializados, Madera Contralaminada (CLT) y comportamiento estructural."
        ),
        LineaInvestigacion(
            id = 3,
            titulo = "Gestión e Inteligencia Forestal Sustentable",
            descripcion = "Monitoreo mediante sensores, modelamiento de crecimiento y optimización de la cadena de suministro forestal."
        )
    )
        private set

    @Volatile
    var investigadores: List<Investigador> = listOf(
        Investigador(id = 1, idLinea = 1, nombre = "Dra. Sofía Soto", especialidad = "Química de Polímeros y Lignina"),
        Investigador(id = 2, idLinea = 1, nombre = "Dr. Marcelo Tapia", especialidad = "Biomateriales e Nano-celulosa"),
        Investigador(id = 3, idLinea = 2, nombre = "Ing. Carlos Mendoza", especialidad = "Ingeniería Estructural y Paneles CLT"),
        Investigador(id = 4, idLinea = 2, nombre = "Dra. Valentina Rojas", especialidad = "Eficiencia Energética y Hábitat"),
        Investigador(id = 5, idLinea = 3, nombre = "Dr. Esteban Silva", especialidad = "Geoinformática y Biomasa Forestal")
    )
        private set

    @Volatile
    var proyectos: List<Proyecto> = listOf(
        Proyecto(id = 1, idInvestigador = 1, titulo = "Proyecto Alpha: Resinas Ecológicas libres de Formaldehído", anio = 2024, estado = "En Ejecución"),
        Proyecto(id = 2, idInvestigador = 2, titulo = "Aislamiento Térmico mediante Aerogeles de Celulosa", anio = 2023, estado = "Finalizado"),
        Proyecto(id = 3, idInvestigador = 3, titulo = "Sistema de Conexiones Sísmicas para Edificios de Madera en Altura", anio = 2024, estado = "En Ejecución"),
        Proyecto(id = 4, idInvestigador = 4, titulo = "Prototipo de Vivienda Social Sustentable de Huella Cero", anio = 2022, estado = "Finalizado"),
        Proyecto(id = 5, idInvestigador = 5, titulo = "Sistema EcoForest: Monitoreo Satelital de Captura de Carbono", anio = 2023, estado = "En Ejecución")
    )
        private set

    @Volatile
    var publicaciones: List<Publicacion> = listOf(
        Publicacion(id = 1, idProyecto = 1, titulo = "Informe Técnico: Evaluación de Resinas a Base de Lignina", autor = "Dra. Sofía Soto", anio = 2024, requiereToken = true),
        Publicacion(id = 2, idProyecto = 3, titulo = "Manual de Diseño Estructural en Madera Contralaminada (CLT)", autor = "Ing. Carlos Mendoza", anio = 2024, requiereToken = true),
        Publicacion(id = 3, idProyecto = 5, titulo = "Guía Metodológica de Estimación de Biomasa con Datos LIDAR", autor = "Dr. Esteban Silva", anio = 2023, requiereToken = false)
    )
        private set

    suspend fun cargarDesdeApi(): ApiLoadResult {
        val api = RetrofitInstance.api
        val errors = linkedMapOf<String, String>()

        try {
            investigadores = api.getInvestigadores(RetrofitInstance.INVESTIGADORES_URL)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            errors["Investigadores"] = error.message ?: "Error desconocido"
        }

        try {
            lineas = api.getLineas(RetrofitInstance.LINEAS_URL)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            errors["Líneas"] = error.message ?: "Error desconocido"
        }

        try {
            proyectos = api.getProyectos(RetrofitInstance.PROYECTOS_URL)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            errors["Proyectos"] = error.message ?: "Error desconocido"
        }

        try {
            publicaciones = api.getPublicaciones(RetrofitInstance.PUBLICACIONES_URL)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            errors["Publicaciones"] = error.message ?: "Error desconocido"
        }

        return ApiLoadResult(errors)
    }

    fun getLineaById(id: Int): LineaInvestigacion? = lineas.find { it.id == id }
    fun getInvestigadoresByLinea(idLinea: Int): List<Investigador> = investigadores.filter { it.idLinea == idLinea }
    fun getInvestigadorById(id: Int): Investigador? = investigadores.find { it.id == id }
    fun getProyectosByInvestigador(idInvestigador: Int): List<Proyecto> = proyectos.filter { it.idInvestigador == idInvestigador }
    fun getProyectoById(id: Int): Proyecto? = proyectos.find { it.id == id }
    fun getPublicacionesByProyecto(idProyecto: Int): List<Publicacion> = publicaciones.filter { it.idProyecto == idProyecto }

    suspend fun crearLinea(request: LineaInvestigacionRequest): LineaInvestigacion {
        val created = RetrofitInstance.api.createLinea(RetrofitInstance.LINEAS_URL, request)
        lineas = lineas + created
        return created
    }

    suspend fun obtenerLinea(id: Int): LineaInvestigacion =
        RetrofitInstance.api.getLinea(itemUrl(RetrofitInstance.LINEAS_URL, id))

    suspend fun reemplazarLinea(id: Int, request: LineaInvestigacionRequest): LineaInvestigacion {
        val updated = RetrofitInstance.api.replaceLinea(itemUrl(RetrofitInstance.LINEAS_URL, id), request)
        lineas = lineas.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun actualizarParcialmenteLinea(id: Int, fields: JsonObject): LineaInvestigacion {
        val updated = RetrofitInstance.api.patchLinea(itemUrl(RetrofitInstance.LINEAS_URL, id), fields)
        lineas = lineas.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun eliminarLinea(id: Int) {
        RetrofitInstance.api.deleteLinea(itemUrl(RetrofitInstance.LINEAS_URL, id)).requireSuccess()
        lineas = lineas.filterNot { it.id == id }
    }

    suspend fun crearInvestigador(request: InvestigadorRequest): Investigador {
        val created = RetrofitInstance.api.createInvestigador(RetrofitInstance.INVESTIGADORES_URL, request)
        investigadores = investigadores + created
        return created
    }

    suspend fun obtenerInvestigador(id: Int): Investigador =
        RetrofitInstance.api.getInvestigador(itemUrl(RetrofitInstance.INVESTIGADORES_URL, id))

    suspend fun reemplazarInvestigador(id: Int, request: InvestigadorRequest): Investigador {
        val updated = RetrofitInstance.api.replaceInvestigador(itemUrl(RetrofitInstance.INVESTIGADORES_URL, id), request)
        investigadores = investigadores.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun actualizarParcialmenteInvestigador(id: Int, fields: JsonObject): Investigador {
        val updated = RetrofitInstance.api.patchInvestigador(itemUrl(RetrofitInstance.INVESTIGADORES_URL, id), fields)
        investigadores = investigadores.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun eliminarInvestigador(id: Int) {
        RetrofitInstance.api.deleteInvestigador(itemUrl(RetrofitInstance.INVESTIGADORES_URL, id)).requireSuccess()
        investigadores = investigadores.filterNot { it.id == id }
    }

    suspend fun crearProyecto(request: ProyectoRequest): Proyecto {
        val created = RetrofitInstance.api.createProyecto(RetrofitInstance.PROYECTOS_URL, request)
        proyectos = proyectos + created
        return created
    }

    suspend fun obtenerProyecto(id: Int): Proyecto =
        RetrofitInstance.api.getProyecto(itemUrl(RetrofitInstance.PROYECTOS_URL, id))

    suspend fun reemplazarProyecto(id: Int, request: ProyectoRequest): Proyecto {
        val updated = RetrofitInstance.api.replaceProyecto(itemUrl(RetrofitInstance.PROYECTOS_URL, id), request)
        proyectos = proyectos.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun actualizarParcialmenteProyecto(id: Int, fields: JsonObject): Proyecto {
        val updated = RetrofitInstance.api.patchProyecto(itemUrl(RetrofitInstance.PROYECTOS_URL, id), fields)
        proyectos = proyectos.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun eliminarProyecto(id: Int) {
        RetrofitInstance.api.deleteProyecto(itemUrl(RetrofitInstance.PROYECTOS_URL, id)).requireSuccess()
        proyectos = proyectos.filterNot { it.id == id }
    }

    suspend fun crearPublicacion(request: PublicacionRequest): Publicacion {
        val created = RetrofitInstance.api.createPublicacion(RetrofitInstance.PUBLICACIONES_URL, request)
        publicaciones = publicaciones + created
        return created
    }

    suspend fun obtenerPublicacion(id: Int): Publicacion =
        RetrofitInstance.api.getPublicacion(itemUrl(RetrofitInstance.PUBLICACIONES_URL, id))

    suspend fun reemplazarPublicacion(id: Int, request: PublicacionRequest): Publicacion {
        val updated = RetrofitInstance.api.replacePublicacion(itemUrl(RetrofitInstance.PUBLICACIONES_URL, id), request)
        publicaciones = publicaciones.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun actualizarParcialmentePublicacion(id: Int, fields: JsonObject): Publicacion {
        val updated = RetrofitInstance.api.patchPublicacion(itemUrl(RetrofitInstance.PUBLICACIONES_URL, id), fields)
        publicaciones = publicaciones.replaceById(id, updated) { it.id }
        return updated
    }

    suspend fun eliminarPublicacion(id: Int) {
        RetrofitInstance.api.deletePublicacion(itemUrl(RetrofitInstance.PUBLICACIONES_URL, id)).requireSuccess()
        publicaciones = publicaciones.filterNot { it.id == id }
    }

    fun buscarProyectos(query: String): List<Proyecto> {
        val termino = query.trim()
        if (termino.isEmpty()) return proyectos

        return proyectos.filter {
            val investigador = getInvestigadorById(it.idInvestigador)
            val linea = investigador?.let { persona -> getLineaById(persona.idLinea) }

            listOf(
                it.titulo,
                it.anio.toString(),
                it.estado,
                investigador?.nombre,
                investigador?.especialidad,
                linea?.titulo,
                linea?.descripcion
            ).any { campo -> campo?.contains(termino, ignoreCase = true) == true }
        }
    }

    private fun itemUrl(collectionUrl: String, id: Int): String = "$collectionUrl/$id"

    private fun Response<Unit>.requireSuccess() {
        if (!isSuccessful) throw HttpException(this)
    }

    private inline fun <T, ID> List<T>.replaceById(id: ID, replacement: T, idOf: (T) -> ID): List<T> =
        filterNot { idOf(it) == id } + replacement
}