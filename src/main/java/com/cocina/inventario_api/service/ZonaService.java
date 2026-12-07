package com.cocina.inventario_api.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.cocina.inventario_api.dao.ZonaDao;
import com.cocina.inventario_api.model.Zona;

/**
 * Reglas de negocio de las zonas. Usa el DAO para los datos y traduce
 * los problemas a excepciones con significado (404, 409).
 */
@Service
public class ZonaService {

	private final ZonaDao dao;

	public ZonaService(ZonaDao dao) {
		this.dao = dao;
	}

	public Zona crear(String nombre) {
		try {
			return dao.insertar(nombre.trim());
		} catch (DuplicateKeyException e) {
			// La columna nombre es UNIQUE: MySQL rechaza un segundo "Rack".
			throw new ConflictoException("Ya existe una zona llamada " + nombre.trim());
		}
	}

	public List<Zona> listar() {
		return dao.listar();
	}

	public Zona buscar(long id) {
		// Aquí el Optional vacío del DAO se convierte en un error: "no existe" → 404.
		return dao.buscar(id)
				.orElseThrow(() -> new NoEncontradoException("No existe la zona " + id));
	}

	public Zona actualizar(long id, String nombre) {
		buscar(id); // si no existe, lanza 404 antes de intentar nada
		try {
			dao.actualizar(id, nombre.trim());
		} catch (DuplicateKeyException e) {
			throw new ConflictoException("Ya existe una zona llamada " + nombre.trim());
		}
		return new Zona(id, nombre.trim());
	}

	public void borrar(long id) {
		buscar(id);
		try {
			dao.borrar(id);
		} catch (DataIntegrityViolationException e) {
			// La clave ajena de producto.zona_id impide borrar una zona que se está usando.
			throw new ConflictoException("La zona " + id + " tiene productos y no se puede borrar");
		}
	}
}
