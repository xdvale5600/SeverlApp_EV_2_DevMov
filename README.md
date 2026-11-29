# SeverlApp_EV_2_DevMov

App Android (Kotlin, Jetpack Compose, Retrofit) conectada a Xano. El API REST local en `backend/` (Node.js + Express) se conserva para demos independientes.

## API local de demo

```
cd backend
npm install
npm start
```

Corre en `http://localhost:3000/api`; los datos iniciales están en `backend/data/seed.json`. La app Android no usa este servidor como fuente de datos.

## App Android

`app/` consulta estos endpoints públicos de Xano desde `remote/RetrofitInstance.kt`:

| Recurso | Endpoint GET |
| --- | --- |
| Investigadores | `https://x8ki-letl-twmt.n7.xano.io/api:18bhReO0/investigador` |
| Líneas de investigación | `https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/linea_investigacion` |
| Proyectos | `https://x8ki-letl-twmt.n7.xano.io/api:cI2X62ni/proyecto` |
| Publicaciones | `https://x8ki-letl-twmt.n7.xano.io/api:G-3F0xI0/publicacion` |

La app conserva sus datos de ejemplo si una consulta falla. Las relaciones aceptan nombres camelCase o snake_case (por ejemplo, `idLinea` o `id_linea`); las colecciones deben responder con arreglos JSON compatibles con los modelos de `app/src/main/java/com/example/myapplication/model/`.

## Estado de integración verificado

Las rutas `/investigador` y `/publicacion` respondieron `200 OK` con arreglos JSON en las pruebas directas. `/linea_investigacion` respondió `404 Not Found`; el modelo intenta rutas alternativas conocidas para esta colección, pero ninguna debe considerarse confirmada hasta recibir `200 OK`. `/proyecto` respondió `500` con `ERROR_FATAL: Invalid name`, por lo que requiere corrección en Xano antes de que la app pueda cargar proyectos.
