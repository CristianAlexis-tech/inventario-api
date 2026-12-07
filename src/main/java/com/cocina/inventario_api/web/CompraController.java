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

import com.cocina.inventario_api.model.Compra;
import com.cocina.inventario_api.service.CompraService;

import jakarta.validation.Valid;

/** Endpoints de /api/compras: crear y consultar. */
@RestController
@RequestMapping("/api/compras")
public class CompraController {

	private final CompraService servicio;

	public CompraController(CompraService servicio) {
		this.servicio = servicio;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Compra crear(@Valid @RequestBody CompraPeticion peticion) {
		return servicio.crear(peticion.aCompra());
	}

	@GetMapping
	public List<Compra> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public Compra buscar(@PathVariable long id) {
		return servicio.buscar(id);
	}
}
