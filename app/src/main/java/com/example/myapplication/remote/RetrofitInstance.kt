package com.example.myapplication.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    const val BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/"
    const val INVESTIGADORES_URL = "https://x8ki-letl-twmt.n7.xano.io/api:18bhReO0/investigador"
    const val LINEAS_URL = "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/linea_investigacion"
    val LINEAS_URLS = listOf(
        LINEAS_URL,
        "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/linea",
        "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/lineas",
        "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/lineainvestigacion",
        "https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/linea_investigaciones"
    )
    const val PROYECTOS_URL = "https://x8ki-letl-twmt.n7.xano.io/api:cI2X62ni/proyecto"
    const val PUBLICACIONES_URL = "https://x8ki-letl-twmt.n7.xano.io/api:G-3F0xI0/publicacion"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
