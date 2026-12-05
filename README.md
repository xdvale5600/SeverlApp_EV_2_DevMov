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
| Líneas de investigación | `https://x8ki-letl-twmt.n7.xano.io/api:QaWORvEw/item` |
| Proyectos | `https://x8ki-letl-twmt.n7.xano.io/api:cI2X62ni/proyecto` |
| Publicaciones | `https://x8ki-letl-twmt.n7.xano.io/api:G-3F0xI0/publicacion` |

La app conserva sus datos de ejemplo si una consulta falla. Las relaciones aceptan nombres camelCase o snake_case (por ejemplo, `idLinea` o `id_linea`); las colecciones deben responder con arreglos JSON compatibles con los modelos de `app/src/main/java/com/example/myapplication/model/`.

`ApiService` y `Repository` ofrecen GET de colección y por ID, POST, PUT, PATCH y DELETE para las cuatro colecciones. Los métodos de escritura del repositorio actualizan las listas locales después de respuestas exitosas; PATCH recibe un `JsonObject` con los campos que se modificarán (usa los nombres snake_case de Xano). Las pruebas `ApiServiceCrudTest` verifican verbos, rutas, cuerpos y respuestas usando MockWebServer, sin modificar datos reales.

La pantalla "Administrar datos", disponible desde el inicio, expone estas operaciones con formularios para las cuatro colecciones.

La app también incluye "Mi espacio": cada usuario puede seguir proyectos y guardar publicaciones. La selección se persiste localmente en el dispositivo y alimenta un panel personal con proyectos activos/finalizados, publicaciones guardadas y las tres publicaciones más recientes disponibles.

## Estado de integración verificado

Las rutas `/investigador`, `/publicacion`, `/item` (líneas de investigación) y `/proyecto` responden `200 OK` con arreglos JSON. Los proyectos de Xano usan `investigador_id` para su relación; el modelo Android acepta ese nombre junto con las variantes camelCase y snake_case usadas por los datos de demostración. La app muestra errores por recurso sin descartar los datos locales de respaldo.
