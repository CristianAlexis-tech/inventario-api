package com.cocina.inventario_api.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.cocina.inventario_api.dao.ProveedorDao;
import com.cocina.inventario_api.model.Proveedor;

/** Reglas de negocio de los proveedores. Mismo patrón que ZonaService. */
@Service
public class ProveedorService {

	private final ProveedorDao dao;

	public ProveedorService(ProveedorDao dao) {
		this.dao = dao;
	}

	public Proveedor crear(String nombre, String contacto) {
		return dao.insertar(nombre.trim(), limpiar(contacto));
	}

	public List<Proveedor> listar() {
		return dao.listar();
	}

	public Proveedor buscar(long id) {
		return dao.buscar(id)
				.orElseThrow(() -> new NoEncontradoException("No existe el proveedor " + id));
	}

	public Proveedor actualizar(long id, String nombre, String contacto) {
		buscar(id);
		dao.actualizar(id, nombre.trim(), limpiar(contacto));
		return new Proveedor(id, nombre.trim(), limpiar(contacto));
	}

	public void borrar(long id) {
		buscar(id);
		try {
			dao.borrar(id);
		} catch (DataIntegrityViolationException e) {
			// Productos y compras apuntan al proveedor con claves ajenas.
			throw new ConflictoException("El proveedor " + id + " tiene productos o compras y no se puede borrar");
		}
	}

	/** Un contacto en blanco se guarda como NULL, no como "". */
	private static String limpiar(String contacto) {
		return (contacto == null || contacto.isBlank()) ? null : contacto.trim();
	}
}
