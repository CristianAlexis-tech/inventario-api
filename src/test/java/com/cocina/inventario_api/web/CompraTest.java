package com.cocina.inventario_api.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import com.cocina.inventario_api.BaseIntegracionTest;
import com.jayway.jsonpath.JsonPath;

/** Tarea 5: compras (el albarán del proveedor). Mismo patrón que los recuentos, con coste. */
class CompraTest extends BaseIntegracionTest {

	private long proveedor;
	private long pollo;

	@BeforeEach
	void preparar() {
		long zona = crearZona("Cámara");
		proveedor = crearProveedor("Carnes Luis");
		pollo = crearProducto("Pechuga de pollo", zona, proveedor, "1");
	}

	private ResultActions enviarCompra(long proveedorId, String lineas) throws Exception {
		return postJson("/api/compras", """
				{"fecha":"2026-11-10","proveedorId":%d,"lineas":%s}""".formatted(proveedorId, lineas));
	}

	private String linea(long productoId, String cantidad, String coste) {
		return """
				[{"productoId":%d,"cantidad":%s,"costeUnitario":%s}]""".formatted(productoId, cantidad, coste);
	}

	@Test
	void crearCompraConCoste() throws Exception {
		String respuesta = enviarCompra(proveedor, linea(pollo, "5.000", "1.2500"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.proveedorId").value(proveedor))
				.andExpect(jsonPath("$.lineas[0].cantidad").value(5.0))
				.andExpect(jsonPath("$.lineas[0].costeUnitario").value(1.25))
				.andReturn().getResponse().getContentAsString();

		long id = ((Number) JsonPath.read(respuesta, "$.id")).longValue();
		mvc.perform(get("/api/compras/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fecha").value("2026-11-10"))
				.andExpect(jsonPath("$.lineas[0].costeUnitario").value(1.25));
	}

	@Test
	void cantidadCeroONegativaDevuelve400() throws Exception {
		enviarCompra(proveedor, linea(pollo, "0", "1")).andExpect(status().isBadRequest());
		enviarCompra(proveedor, linea(pollo, "-1", "1")).andExpect(status().isBadRequest());
	}

	@Test
	void costeNegativoDevuelve400() throws Exception {
		enviarCompra(proveedor, linea(pollo, "1", "-0.5")).andExpect(status().isBadRequest());
	}

	@Test
	void productoInexistenteDevuelve400YNoGuardaNada() throws Exception {
		enviarCompra(proveedor, linea(9999, "1", "1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("No existe el producto 9999"));
		assertThat(filas("compra")).isZero();
	}

	@Test
	void proveedorInexistenteDevuelve400() throws Exception {
		enviarCompra(9999, linea(pollo, "1", "1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("No existe el proveedor 9999"));
	}
}
