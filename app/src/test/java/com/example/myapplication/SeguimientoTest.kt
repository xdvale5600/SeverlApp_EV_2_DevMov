package com.example.myapplication

import com.example.myapplication.model.IndicadoresPersonales
import com.example.myapplication.model.Proyecto
import com.example.myapplication.model.Publicacion
import com.example.myapplication.model.Seguimiento
import com.example.myapplication.model.crearResumenSeguimiento
import org.junit.Assert.assertEquals
import org.junit.Test

class SeguimientoTest {
    @Test
    fun togglingProjectAndPublicationPreservesOtherSelections() {
        val initial = Seguimiento(proyectoIds = setOf(1), publicacionIds = setOf(8))

        val added = initial.alternarProyecto(2).alternarPublicacion(9)
        val removed = added.alternarProyecto(1).alternarPublicacion(8)

        assertEquals(setOf(1, 2), added.proyectoIds)
        assertEquals(setOf(8, 9), added.publicacionIds)
        assertEquals(setOf(2), removed.proyectoIds)
        assertEquals(setOf(9), removed.publicacionIds)
    }

    @Test
    fun personalIndicatorsAndHighlightsUseFollowedProjectsAndNewestPublications() {
        val projects = listOf(
            Proyecto(1, 1, "En curso", 2024, "En Ejecución"),
            Proyecto(2, 1, "Finalizado", 2023, "Finalizado"),
            Proyecto(3, 1, "No seguido", 2025, "En Ejecución")
        )
        val publications = listOf(
            Publicacion(10, 1, "Antigua", "Autor", 2022, false),
            Publicacion(11, 1, "Nueva", "Autor", 2025, false),
            Publicacion(12, 1, "Intermedia", "Autor", 2024, true)
        )

        val summary = crearResumenSeguimiento(
            Seguimiento(proyectoIds = setOf(1, 2), publicacionIds = setOf(12)),
            projects,
            publications
        )

        assertEquals(
            IndicadoresPersonales(
                proyectosSeguidos = 2,
                proyectosEnCurso = 1,
                proyectosFinalizados = 1,
                publicacionesGuardadas = 1
            ),
            summary.indicadores
        )
        assertEquals(listOf(11, 12, 10), summary.publicacionesDestacadas.map { it.id })
        assertEquals(listOf(12), summary.publicaciones.map { it.id })
    }
}
