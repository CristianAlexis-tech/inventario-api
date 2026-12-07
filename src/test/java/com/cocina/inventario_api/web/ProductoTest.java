package com.cocina.inventario_api.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.cocina.inventario_api.BaseIntegracionTest;

/**
 * Tarea 3: productos.
 * Un producto necesita una zona y un proveedor que existan, así que antes
 * de cada test se crean una zona y un proveedor de ejemplo.
 */
class ProductoTest extends BaseIntegracionTest {

	private long zonaId;
	private long proveedorId;

	/** Se ejecuta después del vaciarTablas() de la clase base: primero se limpia, luego se prepara. */
	@BeforeEach
	void prepararZonaYProveedor() {
		jdbc.update("INSERT INTO zona (nombre) VALUES ('Cámara')");
		zonaId = jdbc.queryForObject("SELECT id FROM zona WHERE nombre = 'Cámara'", Long.class);
		jdbc.update("INSERT INTO proveedor (nombre) VALUES ('Carnes Luis')");
		proveedorId = jdbc.queryForObject("SELECT id FROM proveedor WHERE nombre = 'Carnes Luis'", Long.class);
	}

	/** Construye el JSON de un producto. Así cada test solo cambia el dato que le interesa. */
	private String producto(String unidad, long zona, long proveedor, String stockMinimo) {
		return """
				{"nombre":"Pechuga de pollo","unidad":"%s","zonaId":%d,"proveedorId":%d,"stockMinimo":%s}"""
				.formatted(unidad, zona, proveedor, stockMinimo);
	}

	@Test
	void crearProductoValido() throws Exception {
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", zonaId, proveedorId, "2.500")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.nombre").value("Pechuga de pollo"))
				.andExpect(jsonPath("$.unidad").value("KG"))
				.andExpect(jsonPath("$.stockMinimo").value(2.5));
	}

	@Test
	void unidadDesconocidaDevuelve400() throws Exception {
		// Solo existen KG, LITRO y UNIDAD.
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("CAJAS", zonaId, proveedorId, "1")))
				.andExpect(status().isBadRequest());
	}

	@Test
	void stockMinimoNegativoDevuelve400() throws Exception {
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", zonaId, proveedorId, "-1")))
				.andExpect(status().isBadRequest());
	}

	@Test
	void zonaOProveedorInexistenteDevuelve400() throws Exception {
		// Sin comprobarlo en el servicio, MySQL rechazaría la clave ajena y saldría un 500.
		// Comprobamos el mensaje para asegurarnos de que el 400 lo da nuestra regla.
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", 9999, proveedorId, "1")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("No existe la zona 9999"));

		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", zonaId, 9999, "1")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("No existe el proveedor 9999"));
	}

	@Test
	void decimalesSeConservan() throws Exception {
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", zonaId, proveedorId, "0.250")))
				.andExpect(status().isCreated());

		// En la base de datos: 0.250 exacto, no 0.2499999 ni 0.
		BigDecimal guardado = jdbc.queryForObject(
				"SELECT stock_minimo FROM producto WHERE nombre = 'Pechuga de pollo'", BigDecimal.class);
		assertThat(guardado).isEqualByComparingTo("0.25");

		// Y al leerlo por la API, el mismo valor.
		Long id = jdbc.queryForObject("SELECT id FROM producto WHERE nombre = 'Pechuga de pollo'", Long.class);
		mvc.perform(get("/api/productos/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.stockMinimo").value(0.25));
	}

	@Test
	void masDeTresDecimalesDevuelve400() throws Exception {
		// La columna es DECIMAL(12,3): MySQL redondearía 0.2505 sin avisar. Mejor rechazarlo.
		mvc.perform(post("/api/productos")
						.contentType(MediaType.APPLICATION_JSON)
						.content(producto("KG", zonaId, proveedorId, "0.2505")))
				.andExpect(status().isBadRequest());
	}
}
