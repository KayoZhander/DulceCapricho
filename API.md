# API de productos – Dulce Capricho

Base: `http://localhost:8080`

## Puesta en marcha

1. MySQL corriendo. La base `dulcecapricho_productos` se crea sola (`createDatabaseIfNotExist=true`).
2. Credenciales por variables de entorno (por defecto `root` sin clave): `DB_USER`, `DB_PASSWORD`, `DB_URL`.
3. `./mvnw spring-boot:run`
4. Las tablas (`productos`, `promociones`, `promocion_producto`) se crean solas y, si `productos` está vacía,
   se cargan las 3 tortas iniciales (desactivar con `app.seed=false`).

Variables útiles: `APP_BASE_URL` (URL pública del backend, se usa para armar el link de las imágenes) y
`CORS_ORIGINS` (orígenes del front, por defecto `http://localhost:5173`).

## Productos

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/productos?categoria=Frutales` | Lista el catálogo (el filtro es opcional) |
| GET | `/api/productos/{id}` | Un producto |
| POST | `/api/productos` | Crea un producto → 201 |
| PUT | `/api/productos/{id}` | Modifica un producto |
| DELETE | `/api/productos/{id}` | Elimina el producto, su imagen y lo saca de las promociones → 204 |

Respuesta (los nombres calzan con `Torta.mjs`):

```json
{
  "id": 1, "nombre": "Torta Blueberry", "descripcion": "…", "precio": 15000,
  "categoria": "Frutales", "imagen": "http://localhost:8080/imagenes/3f2a….jpg",
  "descuento": 20, "precioFinal": 12000
}
```

`descuento` es el mayor % de las promociones vigentes hoy (0 si no hay) y `precioFinal` ya lo trae aplicado.

Cuerpo de POST/PUT: `nombre`, `descripcion`, `precio` (> 0), `categoria` (`Frutales` | `Especiales` | `Individuales`)
e `imagen` (opcional). En un PUT: `imagen` ausente/`null` = no tocar, `""` = quitar, texto = nuevo link.

## Imágenes (multipart/form-data, campo `archivo`)

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/productos/{id}/imagen` | Agrega la imagen (409 si ya tiene una) → 201 |
| PUT | `/api/productos/{id}/imagen` | Reemplaza la imagen y borra el archivo anterior |
| DELETE | `/api/productos/{id}/imagen` | Quita la imagen y borra el archivo (404 si no tenía) |

Las tres devuelven el producto actualizado. Se aceptan JPG, PNG, WEBP y GIF de hasta 5 MB
(se valida el contenido real del archivo). Se guardan en `uploads/imagenes/` y se sirven en `GET /imagenes/{archivo}`.

```bash
curl -X POST http://localhost:8080/api/productos/1/imagen -F "archivo=@torta.jpg"
```

## Promociones

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/promociones?vigentes=true` | Lista promociones con sus productos (`vigentes` es opcional) |
| GET | `/api/promociones/{id}` | Una promoción |
| POST | `/api/promociones` | Crea una promoción (puede traer `productos`) → 201 |
| PUT | `/api/promociones/{id}` | Modifica nombre y fechas |
| DELETE | `/api/promociones/{id}` | Elimina la promoción y sus filas de `promocion_producto` → 204 |
| POST | `/api/promociones/{id}/productos` | Agrega un producto con su descuento (409 si ya estaba) |
| PUT | `/api/promociones/{id}/productos/{idProducto}` | Cambia el descuento |
| DELETE | `/api/promociones/{id}/productos/{idProducto}` | Saca el producto de la promoción |

```json
POST /api/promociones
{
  "nombrePromocion": "Cyber Dulce",
  "fechaInicio": "2026-12-01T00:00:00",
  "fechaFin": "2026-12-07T23:59:59",
  "productos": [ { "idProducto": 1, "descuento": 20 }, { "idProducto": 3, "descuento": 10 } ]
}
```

Reglas: `descuento` entre 1 y 100; `fechaFin` posterior a `fechaInicio` (y futura al crear); un producto no puede
repetirse dentro de la misma promoción. Si un producto está en varias promociones vigentes, se aplica el mayor descuento.

## Errores

Formato `ProblemDetail`: `{ "status": 400, "detail": "…" }`; en validaciones incluye `"errores": { "campo": "mensaje" }`.
Códigos: 400 (datos inválidos), 404 (no existe), 409 (conflicto), 413 (imagen muy grande).
