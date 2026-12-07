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

import com.cocina.inventario_api.model.Zona;
import com.cocina.inventario_api.service.ZonaService;

import jakarta.validation.Valid;

/**
 * Endpoints de /api/zonas. Solo traduce HTTP ↔ Java: recibe el JSON,
 * llama al servicio y devuelve el resultado. Spring convierte Zona a JSON solo.
 */
@RestController
@RequestMapping("/api/zonas")
public class ZonaController {

	private final ZonaService servicio;

	public ZonaController(ZonaService servicio) {
		this.servicio = servicio;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED) // 201 en vez del 200 por defecto
	public Zona crear(@Valid @RequestBody ZonaPeticion peticion) {
		return servicio.crear(peticion.nombre());
	}

	@GetMapping
	public List<Zona> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public Zona buscar(@PathVariable long id) {
		return servicio.buscar(id);
	}

	@PutMapping("/{id}")
	public Zona actualizar(@PathVariable long id, @Valid @RequestBody ZonaPeticion peticion) {
		return servicio.actualizar(id, peticion.nombre());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT) // 204: hecho, y no hay nada que devolver
	public void borrar(@PathVariable long id) {
		servicio.borrar(id);
	}
}
