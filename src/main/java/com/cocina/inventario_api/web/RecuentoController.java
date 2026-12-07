package com.cocina.inventario_api.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.cocina.inventario_api.model.Recuento;
import com.cocina.inventario_api.service.RecuentoService;

import jakarta.validation.Valid;

/**
 * Endpoints de /api/recuentos. Solo crear y consultar: un recuento es un registro
 * de lo que se contó un día, así que no se modifica ni se borra desde la API.
 */
@RestController
@RequestMapping("/api/recuentos")
public class RecuentoController {

	private final RecuentoService servicio;

	public RecuentoController(RecuentoService servicio) {
		this.servicio = servicio;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Recuento crear(@Valid @RequestBody RecuentoPeticion peticion) {
		return servicio.crear(peticion.aRecuento());
	}

	@GetMapping
	public List<Recuento> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public Recuento buscar(@PathVariable long id) {
		return servicio.buscar(id);
	}
}
