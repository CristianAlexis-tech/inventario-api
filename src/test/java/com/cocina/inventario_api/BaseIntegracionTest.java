package com.cocina.inventario_api;

import org.junit.jupiter.api.BeforeEach;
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
}
