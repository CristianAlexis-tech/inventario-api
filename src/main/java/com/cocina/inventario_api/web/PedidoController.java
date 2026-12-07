package com.cocina.inventario_api.web;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cocina.inventario_api.model.PedidoProveedor;
import com.cocina.inventario_api.service.PedidoService;

/** GET /api/pedido-sugerido?factor=1.3 (factor opcional, 1.0 por defecto). */
@RestController
public class PedidoController {

	private final PedidoService servicio;

	public PedidoController(PedidoService servicio) {
		this.servicio = servicio;
	}

	@GetMapping("/api/pedido-sugerido")
	public List<PedidoProveedor> sugerir(@RequestParam(defaultValue = "1.0") BigDecimal factor) {
		return servicio.sugerir(factor);
	}
}
