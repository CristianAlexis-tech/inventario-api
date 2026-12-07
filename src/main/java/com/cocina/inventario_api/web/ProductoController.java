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

import com.cocina.inventario_api.model.Producto;
import com.cocina.inventario_api.service.ProductoService;

import jakarta.validation.Valid;

/** Endpoints de /api/productos. Mismo patrón que ZonaController. */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final ProductoService servicio;

	public ProductoController(ProductoService servicio) {
		this.servicio = servicio;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Producto crear(@Valid @RequestBody ProductoPeticion peticion) {
		return servicio.crear(peticion.aProducto(0));
	}

	@GetMapping
	public List<Producto> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public Producto buscar(@PathVariable long id) {
		return servicio.buscar(id);
	}

	@PutMapping("/{id}")
	public Producto actualizar(@PathVariable long id, @Valid @RequestBody ProductoPeticion peticion) {
		return servicio.actualizar(id, peticion.aProducto(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void borrar(@PathVariable long id) {
		servicio.borrar(id);
	}
}
