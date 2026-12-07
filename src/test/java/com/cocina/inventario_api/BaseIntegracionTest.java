package com.cocina.inventario_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base de todos los tests de integración: arranca la aplicación completa
 * contra un MySQL real que levanta Testcontainers (necesita Docker Desktop abierto).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseIntegracionTest {

	/** Hace peticiones HTTP a la API sin arrancar un servidor de verdad. */
	@Autowired
	protected MockMvc mvc;

	/** Acceso directo a la base de datos para preparar datos o comprobarlos. */
	@Autowired
	protected JdbcTemplate jdbc;

	/**
	 * Antes de cada test se vacían las tablas, para que ningún test dependa
	 * de lo que dejó otro. El orden importa: primero las tablas hijas
	 * (las que tienen claves ajenas) y al final las padres.
	 */
	@BeforeEach
	void vaciarTablas() {
		jdbc.update("DELETE FROM linea_compra");
		jdbc.update("DELETE FROM compra");
		jdbc.update("DELETE FROM linea_recuento");
		jdbc.update("DELETE FROM recuento");
		jdbc.update("DELETE FROM producto");
		jdbc.update("DELETE FROM proveedor");
		jdbc.update("DELETE FROM zona");
	}

	// Ayudas para preparar datos con SQL directo (los nombres deben ser únicos dentro de cada test).

	protected long crearZona(String nombre) {
		jdbc.update("INSERT INTO zona (nombre) VALUES (?)", nombre);
		return jdbc.queryForObject("SELECT id FROM zona WHERE nombre = ?", Long.class, nombre);
	}

	protected long crearProveedor(String nombre) {
		jdbc.update("INSERT INTO proveedor (nombre) VALUES (?)", nombre);
		return jdbc.queryForObject("SELECT id FROM proveedor WHERE nombre = ?", Long.class, nombre);
	}

	protected long crearProducto(String nombre, long zonaId, long proveedorId, String stockMinimo) {
		jdbc.update("INSERT INTO producto (nombre, unidad, zona_id, proveedor_id, stock_minimo) VALUES (?, 'KG', ?, ?, ?)",
				nombre, zonaId, proveedorId, new BigDecimal(stockMinimo));
		return jdbc.queryForObject("SELECT id FROM producto WHERE nombre = ?", Long.class, nombre);
	}

	/** POST con cuerpo JSON. */
	protected ResultActions postJson(String url, String json) throws Exception {
		return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	protected int filas(String tabla) {
		return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
	}
}
