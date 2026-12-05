package com.example.myapplication.model

data class Seguimiento(
    val proyectoIds: Set<Int> = emptySet(),
    val publicacionIds: Set<Int> = emptySet()
) {
    fun alternarProyecto(id: Int): Seguimiento = copy(
        proyectoIds = if (id in proyectoIds) proyectoIds - id else proyectoIds + id
    )

    fun alternarPublicacion(id: Int): Seguimiento = copy(
        publicacionIds = if (id in publicacionIds) publicacionIds - id else publicacionIds + id
    )
}

data class IndicadoresPersonales(
    val proyectosSeguidos: Int,
    val proyectosEnCurso: Int,
    val proyectosFinalizados: Int,
    val publicacionesGuardadas: Int
)

data class ResumenSeguimiento(
    val seguimiento: Seguimiento,
    val proyectos: List<Proyecto>,
    val publicaciones: List<Publicacion>,
    val publicacionesDestacadas: List<Publicacion>,
    val indicadores: IndicadoresPersonales
)

fun crearResumenSeguimiento(
    seguimiento: Seguimiento,
    proyectosDisponibles: List<Proyecto>,
    publicacionesDisponibles: List<Publicacion>
): ResumenSeguimiento {
    val proyectosSeguidos = proyectosDisponibles.filter { it.id in seguimiento.proyectoIds }
    val publicacionesGuardadas = publicacionesDisponibles.filter { it.id in seguimiento.publicacionIds }

    return ResumenSeguimiento(
        seguimiento = seguimiento,
        proyectos = proyectosSeguidos,
        publicaciones = publicacionesGuardadas,
        publicacionesDestacadas = publicacionesDisponibles.sortedWith(
            compareByDescending<Publicacion> { it.anio }.thenBy { it.titulo }
        ).take(3),
        indicadores = IndicadoresPersonales(
            proyectosSeguidos = proyectosSeguidos.size,
            proyectosEnCurso = proyectosSeguidos.count {
                it.estado.contains("ejec", ignoreCase = true) || it.estado.contains("curso", ignoreCase = true)
            },
            proyectosFinalizados = proyectosSeguidos.count { it.estado.contains("finaliz", ignoreCase = true) },
            publicacionesGuardadas = publicacionesGuardadas.size
        )
    )
}
