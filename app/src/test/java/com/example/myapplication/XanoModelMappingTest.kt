package com.example.myapplication

import com.example.myapplication.model.Investigador
import com.example.myapplication.model.Proyecto
import com.example.myapplication.model.Publicacion
import com.example.myapplication.remote.RetrofitInstance
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class XanoModelMappingTest {
    private val gson = Gson()

    @Test
    fun mapsSnakeCaseRelationshipFields() {
        val investigador = gson.fromJson(
            """{"id":7,"id_linea":3,"nombre":"Ada","especialidad":"Ciencia"}""",
            Investigador::class.java
        )
        val proyecto = gson.fromJson(
            """{"id":9,"id_investigador":7,"titulo":"Bosque","anio":2025,"estado":"Activo"}""",
            Proyecto::class.java
        )
        val publicacion = gson.fromJson(
            """{"id":11,"id_proyecto":9,"titulo":"Estudio","autor":"Ada","anio":2025,"requiere_token":false}""",
            Publicacion::class.java
        )

        assertEquals(3, investigador.idLinea)
        assertEquals(7, proyecto.idInvestigador)
        assertEquals(9, publicacion.idProyecto)
        assertFalse(publicacion.requiereToken)
    }

    @Test
    fun keepsMappingExistingCamelCaseRelationshipFields() {
        val investigador = gson.fromJson(
            """{"id":7,"idLinea":3,"nombre":"Ada","especialidad":"Ciencia"}""",
            Investigador::class.java
        )

        assertEquals(3, investigador.idLinea)
    }

    @Test
    fun usesConfiguredXanoLineCollectionRoute() {
        assertEquals(
            "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/item",
            RetrofitInstance.LINEAS_URL
        )
    }
}
