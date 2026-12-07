package com.cocina.inventario_api.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cocina.inventario_api.dao.ProductoDao;
import com.cocina.inventario_api.dao.RecuentoDao;
import com.cocina.inventario_api.model.LineaRecuento;
import com.cocina.inventario_api.model.Recuento;

/** Reglas de negocio de los recuentos (hojas de inventario). */
@Service
public class RecuentoService {

	private final RecuentoDao dao;
	private final ProductoDao productoDao;

	public RecuentoService(RecuentoDao dao, ProductoDao productoDao) {
		this.dao = dao;
		this.productoDao = productoDao;
	}

	/**
	 * Guarda la hoja entera o nada.
	 *
	 * @Transactional hace que Spring abra una transacción al entrar en el método y:
	 * - si el método termina bien, hace COMMIT (todo queda guardado);
	 * - si sale una excepción (RuntimeException), hace ROLLBACK (se deshace todo,
	 *   también la cabecera que ya se había insertado).
	 */
	@Transactional
	public Recuento crear(Recuento datos) {
		comprobarSinRepetidos(datos.lineas());
		try {
			return dao.insertar(datos);
		} catch (DataIntegrityViolationException e) {
			// Alguna línea apunta a un producto que no existe: MySQL ha rechazado la clave ajena.
			// Al lanzar nuestra excepción, @Transactional deshace también la cabecera.
			throw new DatosInvalidosException(productoQueNoExiste(datos.lineas()));
		}
	}

	public List<Recuento> listar() {
		return dao.listar();
	}

	public Recuento buscar(long id) {
		return dao.buscar(id)
				.orElseThrow(() -> new NoEncontradoException("No existe el recuento " + id));
	}

	/** El mismo producto dos veces en una hoja no tiene sentido: ¿cuál de las dos cantidades vale? */
	private static void comprobarSinRepetidos(List<LineaRecuento> lineas) {
		Set<Long> vistos = new HashSet<>();
		for (LineaRecuento linea : lineas) {
			if (!vistos.add(linea.productoId())) { // add devuelve false si ya estaba
				throw new DatosInvalidosException("El producto " + linea.productoId() + " aparece más de una vez");
			}
		}
	}

	/** Busca cuál de los productos de la hoja no existe, para dar un mensaje concreto. */
	private String productoQueNoExiste(List<LineaRecuento> lineas) {
		return lineas.stream()
				.map(LineaRecuento::productoId)
				.filter(id -> productoDao.buscar(id).isEmpty())
				.findFirst()
				.map(id -> "No existe el producto " + id)
				.orElse("Alguna línea del recuento no es válida");
	}
}
