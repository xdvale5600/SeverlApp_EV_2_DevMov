package com.example.myapplication.remote

import com.google.gson.JsonObject
import com.example.myapplication.model.Investigador
import com.example.myapplication.model.InvestigadorRequest
import com.example.myapplication.model.LineaInvestigacion
import com.example.myapplication.model.LineaInvestigacionRequest
import com.example.myapplication.model.Proyecto
import com.example.myapplication.model.ProyectoRequest
import com.example.myapplication.model.Publicacion
import com.example.myapplication.model.PublicacionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

interface ApiService {
    @GET
    suspend fun getLineas(@Url url: String): List<LineaInvestigacion>

    @GET
    suspend fun getLinea(@Url url: String): LineaInvestigacion

    @POST
    suspend fun createLinea(
        @Url url: String,
        @Body body: LineaInvestigacionRequest
    ): LineaInvestigacion

    @PUT
    suspend fun replaceLinea(
        @Url url: String,
        @Body body: LineaInvestigacionRequest
    ): LineaInvestigacion

    @PATCH
    suspend fun patchLinea(
        @Url url: String,
        @Body fields: JsonObject
    ): LineaInvestigacion

    @DELETE
    suspend fun deleteLinea(@Url url: String): Response<Unit>

    @GET
    suspend fun getInvestigadores(@Url url: String): List<Investigador>

    @GET
    suspend fun getInvestigador(@Url url: String): Investigador

    @POST
    suspend fun createInvestigador(
        @Url url: String,
        @Body body: InvestigadorRequest
    ): Investigador

    @PUT
    suspend fun replaceInvestigador(
        @Url url: String,
        @Body body: InvestigadorRequest
    ): Investigador

    @PATCH
    suspend fun patchInvestigador(
        @Url url: String,
        @Body fields: JsonObject
    ): Investigador

    @DELETE
    suspend fun deleteInvestigador(@Url url: String): Response<Unit>

    @GET
    suspend fun getProyectos(@Url url: String): List<Proyecto>

    @GET
    suspend fun getProyecto(@Url url: String): Proyecto

    @POST
    suspend fun createProyecto(
        @Url url: String,
        @Body body: ProyectoRequest
    ): Proyecto

    @PUT
    suspend fun replaceProyecto(
        @Url url: String,
        @Body body: ProyectoRequest
    ): Proyecto

    @PATCH
    suspend fun patchProyecto(
        @Url url: String,
        @Body fields: JsonObject
    ): Proyecto

    @DELETE
    suspend fun deleteProyecto(@Url url: String): Response<Unit>

    @GET
    suspend fun getPublicaciones(@Url url: String): List<Publicacion>

    @GET
    suspend fun getPublicacion(@Url url: String): Publicacion

    @POST
    suspend fun createPublicacion(
        @Url url: String,
        @Body body: PublicacionRequest
    ): Publicacion

    @PUT
    suspend fun replacePublicacion(
        @Url url: String,
        @Body body: PublicacionRequest
    ): Publicacion

    @PATCH
    suspend fun patchPublicacion(
        @Url url: String,
        @Body fields: JsonObject
    ): Publicacion

    @DELETE
    suspend fun deletePublicacion(@Url url: String): Response<Unit>
}
