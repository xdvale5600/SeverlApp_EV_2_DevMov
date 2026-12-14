package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.model.ResumenSeguimiento
import com.example.myapplication.model.Seguimiento
import com.example.myapplication.model.crearResumenSeguimiento
import com.example.myapplication.repository.Repository
import androidx.core.content.edit

private const val PREFERENCIAS_SEGUIMIENTO = "seguimiento_personal"
private const val CLAVE_PROYECTOS = "proyectos_seguidos"
private const val CLAVE_PUBLICACIONES = "publicaciones_guardadas"

class SeguimientoViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencias = application.getSharedPreferences(PREFERENCIAS_SEGUIMIENTO, Application.MODE_PRIVATE)

    var resumen by mutableStateOf(leerResumen())
        private set

    fun actualizar() {
        resumen = leerResumen()
    }

    fun alternarProyecto(id: Int) {
        guardar(resumen.seguimiento.alternarProyecto(id))
    }

    fun alternarPublicacion(id: Int) {
        guardar(resumen.seguimiento.alternarPublicacion(id))
    }

    private fun guardar(seguimiento: Seguimiento) {
        preferencias.edit {
            putStringSet(CLAVE_PROYECTOS, seguimiento.proyectoIds.map(Int::toString).toSet())
                .putStringSet(
                    CLAVE_PUBLICACIONES,
                    seguimiento.publicacionIds.map(Int::toString).toSet()
                )
        }
        resumen = crearResumenSeguimiento(seguimiento, Repository.proyectos, Repository.publicaciones)
    }

    private fun leerResumen(): ResumenSeguimiento {
        val seguimiento = Seguimiento(
            proyectoIds = preferencias.getStringSet(CLAVE_PROYECTOS, emptySet()).orEmpty().mapNotNull(String::toIntOrNull).toSet(),
            publicacionIds = preferencias.getStringSet(CLAVE_PUBLICACIONES, emptySet()).orEmpty().mapNotNull(String::toIntOrNull).toSet()
        )
        return crearResumenSeguimiento(seguimiento, Repository.proyectos, Repository.publicaciones)
    }
}
