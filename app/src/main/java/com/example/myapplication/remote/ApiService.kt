package com.example.myapplication.remote

import com.example.myapplication.model.Investigador
import com.example.myapplication.model.LineaInvestigacion
import com.example.myapplication.model.Proyecto
import com.example.myapplication.model.Publicacion
import retrofit2.http.GET
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun getLineas(@Url url: String): List<LineaInvestigacion>

    @GET
    suspend fun getInvestigadores(@Url url: String): List<Investigador>

    @GET
    suspend fun getProyectos(@Url url: String): List<Proyecto>

    @GET
    suspend fun getPublicaciones(@Url url: String): List<Publicacion>
}
