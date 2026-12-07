package com.cocina.inventario_api.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cocina.inventario_api.dao.CompraDao;
import com.cocina.inventario_api.dao.ProductoDao;
import com.cocina.inventario_api.dao.ProveedorDao;
import com.cocina.inventario_api.model.Compra;
import com.cocina.inventario_api.model.LineaCompra;

/** Reglas de negocio de las compras. Mismo patrón que RecuentoService. */
@Service
public class CompraService {

	private final CompraDao dao;
	private final ProveedorDao proveedorDao;
	private final ProductoDao productoDao;

	public CompraService(CompraDao dao, ProveedorDao proveedorDao, ProductoDao productoDao) {
		this.dao = dao;
		this.proveedorDao = proveedorDao;
		this.productoDao = productoDao;
	}

	/** Guarda el albarán entero o nada (ver RecuentoService.crear). */
	@Transactional
	public Compra crear(Compra datos) {
		if (proveedorDao.buscar(datos.proveedorId()).isEmpty()) {
			throw new DatosInvalidosException("No existe el proveedor " + datos.proveedorId());
		}
		try {
			return dao.insertar(datos);
		} catch (DataIntegrityViolationException e) {
			throw new DatosInvalidosException(productoQueNoExiste(datos.lineas()));
		}
	}

	public List<Compra> listar() {
		return dao.listar();
	}

	public Compra buscar(long id) {
		return dao.buscar(id)
				.orElseThrow(() -> new NoEncontradoException("No existe la compra " + id));
	}

	private String productoQueNoExiste(List<LineaCompra> lineas) {
		return lineas.stream()
				.map(LineaCompra::productoId)
				.filter(id -> productoDao.buscar(id).isEmpty())
				.findFirst()
				.map(id -> "No existe el producto " + id)
				.orElse("Alguna línea de la compra no es válida");
	}
}
