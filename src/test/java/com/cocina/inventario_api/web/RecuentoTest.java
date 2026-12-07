package com.cocina.inventario_api.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.cocina.inventario_api.BaseIntegracionTest;
import com.jayway.jsonpath.JsonPath;

/**
 * Tarea 4: recuentos.
 * Un recuento es una hoja de inventario: una cabecera (fecha y tipo) y muchas líneas
 * (producto y cantidad contada). Se guarda entera o no se guarda.
 */
class RecuentoTest extends BaseIntegracionTest {

	private long pollo;
	private long macarrones;

	@BeforeEach
	void prepararProductos() {
		jdbc.update("INSERT INTO zona (nombre) VALUES ('Cámara')");
		long zona = jdbc.queryForObject("SELECT id FROM zona WHERE nombre = 'Cámara'", Long.class);
		jdbc.update("INSERT INTO proveedor (nombre) VALUES ('Distribuciones Sur')");
		long proveedor = jdbc.queryForObject("SELECT id FROM proveedor WHERE nombre = 'Distribuciones Sur'", Long.class);
		pollo = crearProducto("Pechuga de pollo", zona, proveedor);
		macarrones = crearProducto("Macarrones", zona, proveedor);
	}

	private long crearProducto(String nombre, long zona, long proveedor) {
		jdbc.update("INSERT INTO producto (nombre, unidad, zona_id, proveedor_id, stock_minimo) VALUES (?, 'KG', ?, ?, 1)",
				nombre, zona, proveedor);
		return jdbc.queryForObject("SELECT id FROM producto WHERE nombre = ?", Long.class, nombre);
	}

	/** Envía un recuento con el JSON de sus líneas tal cual. */
	private ResultActions enviarRecuento(String fecha, String tipo, String lineasJson) throws Exception {
		return mvc.perform(post("/api/recuentos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"fecha":"%s","tipo":"%s","lineas":%s}""".formatted(fecha, tipo, lineasJson)));
	}

	private String linea(long productoId, String cantidad) {
		return """
				{"productoId":%d,"cantidad":%s}""".formatted(productoId, cantidad);
	}

	private int filas(String tabla) {
		return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
	}

	@Test
	void crearRecuentoConLineas() throws Exception {
		String respuesta = enviarRecuento("2026-11-30", "MENSUAL",
				"[" + linea(pollo, "2.500") + "," + linea(macarrones, "0.250") + "]")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.fecha").value("2026-11-30"))
				.andExpect(jsonPath("$.tipo").value("MENSUAL"))
				.andExpect(jsonPath("$.lineas.length()").value(2))
				.andReturn().getResponse().getContentAsString();

		// Y al pedirlo luego por su id, vuelven las mismas líneas desde la base de datos.
		long id = ((Number) JsonPath.read(respuesta, "$.id")).longValue();
		mvc.perform(get("/api/recuentos/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.lineas.length()").value(2))
				.andExpect(jsonPath("$.lineas[?(@.productoId == %d)].cantidad".formatted(macarrones)).value(0.25));
	}

	@Test
	void listarDevuelveCadaRecuentoConSusLineas() throws Exception {
		enviarRecuento("2026-10-31", "MENSUAL", "[" + linea(pollo, "3") + "," + linea(macarrones, "1") + "]")
				.andExpect(status().isCreated());
		enviarRecuento("2026-11-15", "RAPIDO", "[" + linea(pollo, "1.5") + "]")
				.andExpect(status().isCreated());

		mvc.perform(get("/api/recuentos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				// El más reciente primero.
				.andExpect(jsonPath("$[0].tipo").value("RAPIDO"))
				.andExpect(jsonPath("$[0].lineas.length()").value(1))
				.andExpect(jsonPath("$[1].lineas.length()").value(2));
	}

	@Test
	void productoRepetidoDevuelve400() throws Exception {
		// El mismo producto contado dos veces en la misma hoja: ¿cuál vale? Mejor rechazarlo.
		enviarRecuento("2026-11-30", "MENSUAL", "[" + linea(pollo, "1") + "," + linea(pollo, "2") + "]")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("El producto " + pollo + " aparece más de una vez"));
		assertThat(filas("recuento")).isZero();
	}

	@Test
	void cantidadNegativaDevuelve400() throws Exception {
		enviarRecuento("2026-11-30", "MENSUAL", "[" + linea(pollo, "-1") + "]")
				.andExpect(status().isBadRequest());
		assertThat(filas("recuento")).isZero();
	}

	@Test
	void productoInexistenteDevuelve400YNoGuardaNada() throws Exception {
		// La primera línea es buena y la segunda no. Si la cabecera o la primera línea
		// se quedaran guardadas, tendríamos media hoja de inventario: eso es lo que evita la transacción.
		enviarRecuento("2026-11-30", "MENSUAL", "[" + linea(pollo, "1") + "," + linea(9999, "2") + "]")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("No existe el producto 9999"));
		assertThat(filas("recuento")).isZero();
		assertThat(filas("linea_recuento")).isZero();
	}

	@Test
	void recuentoSinLineasDevuelve400() throws Exception {
		enviarRecuento("2026-11-30", "MENSUAL", "[]")
				.andExpect(status().isBadRequest());
		assertThat(filas("recuento")).isZero();
	}

	@Test
	void buscarRecuentoInexistenteDevuelve404() throws Exception {
		mvc.perform(get("/api/recuentos/9999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("No existe el recuento 9999"));
	}
}
