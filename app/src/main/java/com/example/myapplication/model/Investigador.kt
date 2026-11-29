package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class Investigador(
    val id: Int,
    @field:SerializedName(value = "idLinea", alternate = ["id_linea"])
    val idLinea: Int,
    val nombre: String,
    val especialidad: String
)
