package com.cocina.inventario_api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cocina.inventario_api.dao.ProductoDao;
import com.cocina.inventario_api.dao.ProveedorDao;
import com.cocina.inventario_api.dao.RecuentoDao;
import com.cocina.inventario_api.model.PedidoProveedor;
import com.cocina.inventario_api.model.Producto;
import com.cocina.inventario_api.model.SugerenciaPedido;

/**
 * Pedido sugerido: para cada producto, lo que falta hasta mínimo × factor,
 * agrupado por proveedor. El factor da margen (1.3 = pedir un 30 % por encima del mínimo).
 */
@Service
public class PedidoService {

	private final RecuentoDao recuentoDao;
	private final ProductoDao productoDao;
	private final ProveedorDao proveedorDao;

	public PedidoService(RecuentoDao recuentoDao, ProductoDao productoDao, ProveedorDao proveedorDao) {
		this.recuentoDao = recuentoDao;
		this.productoDao = productoDao;
		this.proveedorDao = proveedorDao;
	}

	public List<PedidoProveedor> sugerir(BigDecimal factor) {
		if (factor.signum() <= 0) {
			throw new DatosInvalidosException("El factor tiene que ser mayor que 0");
		}
		// Stock actual = última cantidad contada de cada producto (en cualquier tipo de recuento).
		Map<Long, BigDecimal> stock = recuentoDao.ultimasCantidadesHasta(LocalDate.now());

		Map<Long, List<SugerenciaPedido>> porProveedor = new HashMap<>();
		for (Producto p : productoDao.listar()) { // ya vienen ordenados por nombre
			boolean sinRecuento = !stock.containsKey(p.id());
			BigDecimal actual = stock.getOrDefault(p.id(), BigDecimal.ZERO);
			BigDecimal cantidad = Calculos.cantidadSugerida(p.stockMinimo(), factor, actual);
			if (cantidad.signum() > 0) { // si ya está cubierto, no sale
				porProveedor.computeIfAbsent(p.proveedorId(), k -> new ArrayList<>())
						.add(new SugerenciaPedido(p.id(), p.nombre(), actual, sinRecuento, cantidad));
			}
		}

		return proveedorDao.listar().stream() // ordenados por nombre
				.filter(pr -> porProveedor.containsKey(pr.id()))
				.map(pr -> new PedidoProveedor(pr.id(), pr.nombre(), porProveedor.get(pr.id())))
				.toList();
	}
}
