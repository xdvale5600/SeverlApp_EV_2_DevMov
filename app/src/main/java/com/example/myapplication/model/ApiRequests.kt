package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class LineaInvestigacionRequest(
    val titulo: String,
    val descripcion: String
)

data class InvestigadorRequest(
    @field:SerializedName("id_linea")
    val idLinea: Int,
    val nombre: String,
    val especialidad: String
)

data class ProyectoRequest(
    @field:SerializedName(value = "investigador_id", alternate = ["idInvestigador", "id_investigador"])
    val idInvestigador: Int,
    val titulo: String,
    val anio: Int,
    val estado: String
)

data class PublicacionRequest(
    @field:SerializedName("id_proyecto")
    val idProyecto: Int,
    val titulo: String,
    val autor: String,
    val anio: Int,
    @field:SerializedName("requiere_token")
    val requiereToken: Boolean
)
