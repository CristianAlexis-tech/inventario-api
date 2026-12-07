# Inventario de cocina: API REST

API para llevar el inventario de la cocina de un restaurante: recuento mensual del stock, registro de compras, consumo y gasto de cada mes comparado con el anterior, y pedido sugerido a proveedores.

> **Proyecto de práctica** inspirado en mi experiencia trabajando en una cocina. Todos los datos son **simulados**; no hay ningún cliente real.

Es la **Fase 1** del proyecto: API y base de datos. Las siguientes son una app Android (Kotlin) que consume esta API y el despliegue con Docker en AWS.

## Tecnologías

- Java 21 y Spring Boot 4
- MySQL 8.4 en Docker y migraciones con Flyway
- Acceso a datos con **JDBC (`JdbcTemplate`), sin JPA**, en capas explícitas **Controller → Service → DAO**
- Tests de integración contra un MySQL real con **Testcontainers**, y tests unitarios de las fórmulas

## Cómo arrancarlo

Requisitos: Java 21 y Docker Desktop.

```powershell
docker compose up -d                                         # MySQL en el puerto 3307
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"  # API en http://localhost:8080 con la cocina de ejemplo
```

Con el perfil `demo`, Flyway carga una cocina de ejemplo: 3 zonas, 3 proveedores, 18 productos, compras de octubre y noviembre de 2026, y recuentos.

Tests (necesitan Docker abierto):

```powershell
.\mvnw.cmd test
```

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| GET, POST | `/api/zonas` | Listar y crear zonas (Cámara, Rack...) |
| GET, PUT, DELETE | `/api/zonas/{id}` | Ver, cambiar y borrar una zona (409 si tiene productos) |
| GET, POST | `/api/proveedores` | Listar y crear proveedores |
| GET, PUT, DELETE | `/api/proveedores/{id}` | Ver, cambiar y borrar un proveedor |
| GET, POST | `/api/productos` | Listar y crear productos |
| GET, PUT, DELETE | `/api/productos/{id}` | Ver, cambiar y borrar un producto |
| GET, POST | `/api/recuentos` | Listar y registrar recuentos (`MENSUAL` o `RAPIDO`) |
| GET | `/api/recuentos/{id}` | Ver un recuento con sus líneas |
| GET, POST | `/api/compras` | Listar y registrar compras (albaranes) |
| GET | `/api/compras/{id}` | Ver una compra con sus líneas |
| GET | `/api/informes/consumo?mes=2026-11` | Consumo por producto y gasto del mes, con el del mes anterior |
| GET | `/api/pedido-sugerido?factor=1.3` | Qué pedir a cada proveedor para llegar a mínimo × factor |

En [`peticiones.http`](peticiones.http) hay una petición de ejemplo para cada endpoint, que se puede ejecutar desde IntelliJ.

Los errores se devuelven en formato estándar [`ProblemDetail`](https://www.rfc-editor.org/rfc/rfc9457): `400` si los datos no son válidos, `404` si no existe y `409` si hay un conflicto con lo que ya está guardado.

## Cómo se calcula

- **Consumo de un producto en un mes** = cantidad del recuento mensual inicial (el último del mes anterior) + compras entre los dos recuentos − cantidad del recuento mensual final (el último del mes).
- **Gasto** = suma de cantidad × coste unitario de las compras del mes.
- **Pedido sugerido** = mínimo × factor − stock actual (nunca negativo). El stock actual es la última cantidad contada de cada producto, en cualquier tipo de recuento.

## Estructura

```
model/    records del dominio (Producto, Recuento, Compra...)
dao/      SQL con JdbcTemplate: una clase por entidad
service/  reglas de negocio, transacciones y fórmulas (Calculos)
web/      controladores REST, peticiones (DTO) y manejo de errores
```
