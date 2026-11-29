package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class Publicacion(
    val id: Int,
    @field:SerializedName(value = "idProyecto", alternate = ["id_proyecto"])
    val idProyecto: Int,
    val titulo: String,
    val autor: String,
    val anio: Int,
    @field:SerializedName(value = "requiereToken", alternate = ["requiere_token"])
    val requiereToken: Boolean = true
)
