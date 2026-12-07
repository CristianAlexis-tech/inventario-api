package com.cocina.inventario_api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cocina.inventario_api.BaseIntegracionTest;

/** Tarea 7: pedido sugerido. */
class PedidoTest extends BaseIntegracionTest {

	private long pollo;
	private long lomo;
	private long patatas;

	@BeforeEach
	void preparar() {
		long zona = crearZona("Cámara");
		long carnes = crearProveedor("Carnes Luis");
		long frutas = crearProveedor("Frutas Pepe");
		pollo = crearProducto("Pechuga de pollo", zona, carnes, "10");
		lomo = crearProducto("Lomo de cerdo", zona, carnes, "2");
		patatas = crearProducto("Patatas", zona, frutas, "20");
	}

	private void recuento(String fecha, String tipo, String lineas) throws Exception {
		postJson("/api/recuentos", """
				{"fecha":"%s","tipo":"%s","lineas":[%s]}""".formatted(fecha, tipo, lineas))
				.andExpect(status().isCreated());
	}

	private String linea(long producto, String cantidad) {
		return """
				{"productoId":%d,"cantidad":%s}""".formatted(producto, cantidad);
	}

	@Test
	void agrupaPorProveedorYOmiteLoCubierto() throws Exception {
		recuento("2026-11-30", "MENSUAL", linea(pollo, "4") + "," + linea(lomo, "5") + "," + linea(patatas, "5"));

		mvc.perform(get("/api/pedido-sugerido").param("factor", "1.3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].proveedor").value("Carnes Luis"))
				.andExpect(jsonPath("$[0].lineas.length()").value(1))   // el lomo está cubierto: 2 × 1.3 = 2.6 ≤ 5
				.andExpect(jsonPath("$[0].lineas[0].nombre").value("Pechuga de pollo"))
				.andExpect(jsonPath("$[0].lineas[0].cantidadSugerida").value(9.0))  // 10 × 1.3 − 4
				.andExpect(jsonPath("$[1].proveedor").value("Frutas Pepe"))
				.andExpect(jsonPath("$[1].lineas[0].cantidadSugerida").value(21.0)); // 20 × 1.3 − 5
	}

	@Test
	void productoNuncaContadoTieneStockCeroYMarca() throws Exception {
		mvc.perform(get("/api/pedido-sugerido")) // factor por defecto: 1.0
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].lineas[?(@.nombre == 'Pechuga de pollo')].sinRecuento").value(true))
				.andExpect(jsonPath("$[0].lineas[?(@.nombre == 'Pechuga de pollo')].stockActual").value(0))
				.andExpect(jsonPath("$[0].lineas[?(@.nombre == 'Pechuga de pollo')].cantidadSugerida").value(10.0));
	}

	@Test
	void recuentoRapidoParcialNoPoneACeroLosDemas() throws Exception {
		// El rápido solo cuenta el pollo. Lomo y patatas conservan lo del mensual y están cubiertos.
		recuento("2026-11-30", "MENSUAL", linea(pollo, "20") + "," + linea(lomo, "5") + "," + linea(patatas, "30"));
		recuento("2026-12-01", "RAPIDO", linea(pollo, "4"));

		mvc.perform(get("/api/pedido-sugerido"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].lineas.length()").value(1))
				.andExpect(jsonPath("$[0].lineas[0].cantidadSugerida").value(6.0)); // 10 − 4
	}

	@Test
	void factorCeroONegativoDevuelve400() throws Exception {
		mvc.perform(get("/api/pedido-sugerido").param("factor", "0")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/pedido-sugerido").param("factor", "-1")).andExpect(status().isBadRequest());
	}
}
