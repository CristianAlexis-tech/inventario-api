package com.cocina.inventario_api.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.cocina.inventario_api.dao.ProductoDao;
import com.cocina.inventario_api.dao.ProveedorDao;
import com.cocina.inventario_api.dao.ZonaDao;
import com.cocina.inventario_api.model.Producto;

/**
 * Reglas de negocio de los productos. La norma nueva respecto a zonas y proveedores:
 * la zona y el proveedor del producto tienen que existir.
 */
@Service
public class ProductoService {

	private final ProductoDao dao;
	private final ZonaDao zonaDao;
	private final ProveedorDao proveedorDao;

	/** El servicio usa tres DAO: el suyo y los de las tablas a las que apunta. */
	public ProductoService(ProductoDao dao, ZonaDao zonaDao, ProveedorDao proveedorDao) {
		this.dao = dao;
		this.zonaDao = zonaDao;
		this.proveedorDao = proveedorDao;
	}

	public Producto crear(Producto datos) {
		comprobarReferencias(datos);
		return dao.insertar(limpiarNombre(datos));
	}

	public List<Producto> listar() {
		return dao.listar();
	}

	public Producto buscar(long id) {
		return dao.buscar(id)
				.orElseThrow(() -> new NoEncontradoException("No existe el producto " + id));
	}

	public Producto actualizar(long id, Producto datos) {
		buscar(id); // 404 si el producto no existe
		comprobarReferencias(datos);
		Producto actualizado = limpiarNombre(new Producto(
				id, datos.nombre(), datos.unidad(), datos.zonaId(), datos.proveedorId(), datos.stockMinimo()));
		dao.actualizar(actualizado);
		return actualizado;
	}

	public void borrar(long id) {
		buscar(id);
		try {
			dao.borrar(id);
		} catch (DataIntegrityViolationException e) {
			// Recuentos y compras apuntan al producto con claves ajenas.
			throw new ConflictoException("El producto " + id + " aparece en recuentos o compras y no se puede borrar");
		}
	}

	/**
	 * Comprobamos nosotros que la zona y el proveedor existen, en vez de dejar que MySQL
	 * rechace la clave ajena: así el cliente recibe un 400 con un mensaje claro y no un 500.
	 * Es 400 (y no 404) porque /api/productos sí existe: lo que está mal es un dato del cuerpo.
	 */
	private void comprobarReferencias(Producto p) {
		if (zonaDao.buscar(p.zonaId()).isEmpty()) {
			throw new DatosInvalidosException("No existe la zona " + p.zonaId());
		}
		if (proveedorDao.buscar(p.proveedorId()).isEmpty()) {
			throw new DatosInvalidosException("No existe el proveedor " + p.proveedorId());
		}
	}

	private static Producto limpiarNombre(Producto p) {
		return new Producto(p.id(), p.nombre().trim(), p.unidad(), p.zonaId(), p.proveedorId(), p.stockMinimo());
	}
}
