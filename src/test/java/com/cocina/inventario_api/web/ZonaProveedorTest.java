package com.cocina.inventario_api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.cocina.inventario_api.BaseIntegracionTest;

/**
 * Tarea 2: zonas y proveedores.
 * Cada test hace una petición HTTP a la API y comprueba el código de respuesta
 * y el JSON que devuelve, igual que lo haría la app Android.
 */
class ZonaProveedorTest extends BaseIntegracionTest {

	@Test
	void crearZonaDevuelve201YElNombre() throws Exception {
		mvc.perform(post("/api/zonas")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Rack"}"""))
				.andExpect(status().isCreated())              // 201: se ha creado algo nuevo
				.andExpect(jsonPath("$.id").isNumber())       // la base de datos le ha dado un id
				.andExpect(jsonPath("$.nombre").value("Rack"));
	}

	@Test
	void zonaSinNombreDevuelve400() throws Exception {
		mvc.perform(post("/api/zonas")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":""}"""))
				.andExpect(status().isBadRequest());          // 400: los datos enviados no valen
	}

	@Test
	void buscarZonaInexistenteDevuelve404() throws Exception {
		mvc.perform(get("/api/zonas/9999"))
				.andExpect(status().isNotFound())             // 404: no existe
				// Comprobamos también el mensaje: así sabemos que el 404 lo da
				// NUESTRO código y no Spring porque la ruta aún no existe.
				.andExpect(jsonPath("$.detail").value("No existe la zona 9999"));
	}

	@Test
	void borrarZonaConProductosDevuelve409() throws Exception {
		// Preparamos los datos con SQL directo: una zona con un producto dentro.
		jdbc.update("INSERT INTO zona (nombre) VALUES ('Cámara')");
		Long zonaId = jdbc.queryForObject("SELECT id FROM zona WHERE nombre = 'Cámara'", Long.class);
		jdbc.update("INSERT INTO proveedor (nombre) VALUES ('Carnes Luis')");
		Long proveedorId = jdbc.queryForObject("SELECT id FROM proveedor WHERE nombre = 'Carnes Luis'", Long.class);
		jdbc.update("INSERT INTO producto (nombre, unidad, zona_id, proveedor_id, stock_minimo) "
				+ "VALUES ('Pechuga de pollo', 'KG', ?, ?, 5)", zonaId, proveedorId);

		mvc.perform(delete("/api/zonas/{id}", zonaId))
				.andExpect(status().isConflict());            // 409: no se puede, hay productos que la usan
	}

	@Test
	void crearYListarProveedor() throws Exception {
		mvc.perform(post("/api/proveedores")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Frutas Pepe","contacto":"600000000"}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Frutas Pepe"));

		mvc.perform(get("/api/proveedores"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nombre").value("Frutas Pepe"))
				.andExpect(jsonPath("$[0].contacto").value("600000000"));
	}
}
