package com.cocina.inventario_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tarea 8: con el perfil "demo", Flyway carga también la cocina de ejemplo.
 * No hereda de BaseIntegracionTest porque esa clase vacía las tablas antes de cada test.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DemoTest {

	@Autowired
	MockMvc mvc;

	@Test
	void conElPerfilDemoHayDatosYInformeDeNoviembre() throws Exception {
		mvc.perform(get("/api/productos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(15)));

		mvc.perform(get("/api/informes/consumo").param("mes", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.hayDatos").value(true))
				// Pechuga de pollo: 10 + 30 − 6.5 = 33.5
				.andExpect(jsonPath("$.lineas[?(@.nombre == 'Pechuga de pollo')].consumo").value(33.5));
	}
}
