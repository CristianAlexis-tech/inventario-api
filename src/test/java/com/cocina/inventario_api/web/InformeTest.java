package com.cocina.inventario_api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cocina.inventario_api.BaseIntegracionTest;

/** Tarea 6: informe de consumo mensual. */
class InformeTest extends BaseIntegracionTest {

	private long proveedor;
	private long pollo;
	private long arroz;

	@BeforeEach
	void preparar() {
		long zona = crearZona("Cámara");
		proveedor = crearProveedor("Carnes Luis");
		pollo = crearProducto("Pechuga de pollo", zona, proveedor, "1");
		arroz = crearProducto("Arroz", zona, proveedor, "1");
	}

	private void recuento(String fecha, String tipo, String lineas) throws Exception {
		postJson("/api/recuentos", """
				{"fecha":"%s","tipo":"%s","lineas":[%s]}""".formatted(fecha, tipo, lineas))
				.andExpect(status().isCreated());
	}

	private void compra(String fecha, long producto, String cantidad, String coste) throws Exception {
		postJson("/api/compras", """
				{"fecha":"%s","proveedorId":%d,"lineas":[{"productoId":%d,"cantidad":%s,"costeUnitario":%s}]}"""
				.formatted(fecha, proveedor, producto, cantidad, coste))
				.andExpect(status().isCreated());
	}

	private String linea(long producto, String cantidad) {
		return """
				{"productoId":%d,"cantidad":%s}""".formatted(producto, cantidad);
	}

	@Test
	void informeCompleto() throws Exception {
		compra("2026-10-05", pollo, "1", "4");                                   // octubre: cuenta para el gasto de octubre
		recuento("2026-10-31", "MENSUAL", linea(pollo, "10") + "," + linea(arroz, "5")); // inicial
		compra("2026-11-10", pollo, "5", "2");                                   // entre los dos recuentos
		recuento("2026-11-20", "RAPIDO", linea(pollo, "99"));                    // rápido: se ignora
		recuento("2026-11-30", "MENSUAL", linea(pollo, "3"));                    // final (el arroz no aparece → 0)

		mvc.perform(get("/api/informes/consumo").param("mes", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mes").value("2026-11"))
				.andExpect(jsonPath("$.hayDatos").value(true))
				// pollo: 10 + 5 − 3 = 12
				.andExpect(jsonPath("$.lineas[?(@.nombre == 'Pechuga de pollo')].consumo").value(12.0))
				// arroz: 5 + 0 − 0 = 5
				.andExpect(jsonPath("$.lineas[?(@.nombre == 'Arroz')].consumo").value(5.0))
				.andExpect(jsonPath("$.gasto").value(10.0))            // 5 × 2
				.andExpect(jsonPath("$.gastoMesAnterior").value(4.0)); // 1 × 4
	}

	@Test
	void mesSinRecuentosDevuelve200ConHayDatosFalse() throws Exception {
		mvc.perform(get("/api/informes/consumo").param("mes", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.hayDatos").value(false))
				.andExpect(jsonPath("$.lineas.length()").value(0));
	}

	@Test
	void mesConUnSoloRecuentoDevuelveHayDatosFalse() throws Exception {
		recuento("2026-11-30", "MENSUAL", linea(pollo, "3"));
		mvc.perform(get("/api/informes/consumo").param("mes", "2026-11"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.hayDatos").value(false));
	}

	@Test
	void mesConFormatoInvalidoDevuelve400() throws Exception {
		mvc.perform(get("/api/informes/consumo").param("mes", "noviembre"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").exists());
	}
}
