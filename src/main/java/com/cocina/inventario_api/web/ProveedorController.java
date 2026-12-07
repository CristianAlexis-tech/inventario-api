package com.cocina.inventario_api.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.cocina.inventario_api.model.Proveedor;
import com.cocina.inventario_api.service.ProveedorService;

import jakarta.validation.Valid;

/** Endpoints de /api/proveedores. Mismo patrón que ZonaController. */
@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

	private final ProveedorService servicio;

	public ProveedorController(ProveedorService servicio) {
		this.servicio = servicio;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Proveedor crear(@Valid @RequestBody ProveedorPeticion peticion) {
		return servicio.crear(peticion.nombre(), peticion.contacto());
	}

	@GetMapping
	public List<Proveedor> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public Proveedor buscar(@PathVariable long id) {
		return servicio.buscar(id);
	}

	@PutMapping("/{id}")
	public Proveedor actualizar(@PathVariable long id, @Valid @RequestBody ProveedorPeticion peticion) {
		return servicio.actualizar(id, peticion.nombre(), peticion.contacto());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void borrar(@PathVariable long id) {
		servicio.borrar(id);
	}
}
