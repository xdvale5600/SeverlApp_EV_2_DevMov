package com.example.myapplication

import com.example.myapplication.model.InvestigadorRequest
import com.example.myapplication.model.LineaInvestigacionRequest
import com.example.myapplication.model.ProyectoRequest
import com.example.myapplication.model.PublicacionRequest
import com.example.myapplication.remote.ApiService
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiServiceCrudTest {
    private lateinit var server: MockWebServer
    private lateinit var api: ApiService

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun investigatorSupportsCompleteCrud() = runBlocking {
        val json = """{"id":7,"id_linea":3,"nombre":"Ada","especialidad":"Ciencia"}"""
        enqueueCrudResponses(json)

        assertTrue(api.getInvestigadores(url("investigador")).isEmpty())
        assertEquals(7, api.getInvestigador(url("investigador/7")).id)
        api.createInvestigador(url("investigador"), InvestigadorRequest(3, "Ada", "Ciencia"))
        api.replaceInvestigador(url("investigador/7"), InvestigadorRequest(3, "Ada", "Ciencia"))
        api.patchInvestigador(url("investigador/7"), JsonObject().apply { addProperty("nombre", "Ada") })
        assertTrue(api.deleteInvestigador(url("investigador/7")).isSuccessful)

        assertCrudRequests(
            "investigador",
            """{"id_linea":3,"nombre":"Ada","especialidad":"Ciencia"}""",
            """{"nombre":"Ada"}"""
        )
    }

    @Test
    fun researchLineSupportsCompleteCrud() = runBlocking {
        val json = """{"id":8,"titulo":"Bosque","descripcion":"Investigación forestal"}"""
        enqueueCrudResponses(json)

        assertTrue(api.getLineas(url("linea_investigacion")).isEmpty())
        assertEquals(8, api.getLinea(url("linea_investigacion/8")).id)
        api.createLinea(url("linea_investigacion"), LineaInvestigacionRequest("Bosque", "Investigación forestal"))
        api.replaceLinea(
            url("linea_investigacion/8"),
            LineaInvestigacionRequest("Bosque", "Investigación forestal")
        )
        api.patchLinea(url("linea_investigacion/8"), JsonObject().apply { addProperty("titulo", "Bosque") })
        assertTrue(api.deleteLinea(url("linea_investigacion/8")).isSuccessful)

        assertCrudRequests(
            "linea_investigacion",
            """{"titulo":"Bosque","descripcion":"Investigación forestal"}""",
            """{"titulo":"Bosque"}"""
        )
    }

    @Test
    fun projectSupportsCompleteCrud() = runBlocking {
        val json = """{"id":9,"investigador_id":7,"titulo":"Bosque","anio":2025,"estado":"Activo"}"""
        enqueueCrudResponses(json)

        assertTrue(api.getProyectos(url("proyecto")).isEmpty())
        assertEquals(9, api.getProyecto(url("proyecto/9")).id)
        api.createProyecto(url("proyecto"), ProyectoRequest(7, "Bosque", 2025, "Activo"))
        api.replaceProyecto(url("proyecto/9"), ProyectoRequest(7, "Bosque", 2025, "Activo"))
        api.patchProyecto(url("proyecto/9"), JsonObject().apply { addProperty("estado", "Activo") })
        assertTrue(api.deleteProyecto(url("proyecto/9")).isSuccessful)

        assertCrudRequests(
            "proyecto",
            """{"investigador_id":7,"titulo":"Bosque","anio":2025,"estado":"Activo"}""",
            """{"estado":"Activo"}"""
        )
    }

    @Test
    fun publicationSupportsCompleteCrud() = runBlocking {
        val json =
            """{"id":10,"id_proyecto":9,"titulo":"Estudio","autor":"Ada","anio":2025,"requiere_token":false}"""
        enqueueCrudResponses(json)

        assertTrue(api.getPublicaciones(url("publicacion")).isEmpty())
        assertEquals(10, api.getPublicacion(url("publicacion/10")).id)
        api.createPublicacion(url("publicacion"), PublicacionRequest(9, "Estudio", "Ada", 2025, false))
        api.replacePublicacion(url("publicacion/10"), PublicacionRequest(9, "Estudio", "Ada", 2025, false))
        api.patchPublicacion(url("publicacion/10"), JsonObject().apply { addProperty("requiere_token", false) })
        assertTrue(api.deletePublicacion(url("publicacion/10")).isSuccessful)

        assertCrudRequests(
            "publicacion",
            """{"id_proyecto":9,"titulo":"Estudio","autor":"Ada","anio":2025,"requiere_token":false}""",
            """{"requiere_token":false}"""
        )
    }

    private fun enqueueCrudResponses(itemJson: String) {
        server.enqueue(jsonResponse("[]"))
        repeat(4) { server.enqueue(jsonResponse(itemJson)) }
        server.enqueue(MockResponse().setResponseCode(204))
    }

    private fun assertCrudRequests(collectionPath: String, expectedPostBody: String, expectedPatchBody: String) {
        assertRequest("GET", "/$collectionPath")
        assertRequest("GET", "/$collectionPath/${itemId(collectionPath)}")
        assertRequest("POST", "/$collectionPath", expectedPostBody)
        assertRequest("PUT", "/$collectionPath/${itemId(collectionPath)}", expectedPostBody)
        assertRequest("PATCH", "/$collectionPath/${itemId(collectionPath)}", expectedPatchBody)
        assertRequest("DELETE", "/$collectionPath/${itemId(collectionPath)}")
    }

    private fun itemId(collectionPath: String): Int = when (collectionPath) {
        "investigador" -> 7
        "linea_investigacion" -> 8
        "proyecto" -> 9
        else -> 10
    }

    private fun assertRequest(method: String, path: String, expectedJsonBody: String? = null) {
        val request: RecordedRequest = server.takeRequest()
        assertEquals(method, request.method)
        assertEquals(path, request.path)
        if (expectedJsonBody != null) {
            assertEquals(
                JsonParser.parseString(expectedJsonBody),
                JsonParser.parseString(request.body.readUtf8())
            )
        }
    }

    private fun jsonResponse(body: String): MockResponse =
        MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body)

    private fun url(path: String): String = server.url("/$path").toString()
}
