package com.cocina.inventario_api.web;

import java.time.YearMonth;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cocina.inventario_api.model.InformeConsumo;
import com.cocina.inventario_api.service.InformeService;

/** GET /api/informes/consumo?mes=2026-11 */
@RestController
public class InformeController {

	private final InformeService servicio;

	public InformeController(InformeService servicio) {
		this.servicio = servicio;
	}

	/** Spring convierte "2026-11" en YearMonth; si no puede (p. ej. "noviembre"), responde 400. */
	@GetMapping("/api/informes/consumo")
	public InformeConsumo consumo(@RequestParam YearMonth mes) {
		return servicio.consumoDelMes(mes);
	}
}
