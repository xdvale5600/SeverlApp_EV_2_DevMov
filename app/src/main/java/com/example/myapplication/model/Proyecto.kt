package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class Proyecto(
    val id: Int,
    @field:SerializedName(value = "investigador_id", alternate = ["idInvestigador", "id_investigador"])
    val idInvestigador: Int,
    val titulo: String,
    val anio: Int,
    val estado: String
)
