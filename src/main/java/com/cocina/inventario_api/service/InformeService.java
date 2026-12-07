package com.cocina.inventario_api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.cocina.inventario_api.dao.CompraDao;
import com.cocina.inventario_api.dao.ProductoDao;
import com.cocina.inventario_api.dao.RecuentoDao;
import com.cocina.inventario_api.model.ConsumoProducto;
import com.cocina.inventario_api.model.InformeConsumo;
import com.cocina.inventario_api.model.LineaCompra;
import com.cocina.inventario_api.model.LineaRecuento;
import com.cocina.inventario_api.model.Recuento;

/**
 * Informe de consumo de un mes. Reglas:
 * - recuento FINAL: el último MENSUAL con fecha dentro del mes;
 * - recuento INICIAL: el último MENSUAL anterior al día 1 del mes;
 * - compras del consumo: las de fecha posterior al inicial y hasta el final (incluido);
 * - gasto: compras dentro del mes natural (y lo mismo para el mes anterior);
 * - un producto que no aparece en un recuento cuenta como 0 en él.
 */
@Service
public class InformeService {

	private final RecuentoDao recuentoDao;
	private final CompraDao compraDao;
	private final ProductoDao productoDao;

	public InformeService(RecuentoDao recuentoDao, CompraDao compraDao, ProductoDao productoDao) {
		this.recuentoDao = recuentoDao;
		this.compraDao = compraDao;
		this.productoDao = productoDao;
	}

	public InformeConsumo consumoDelMes(YearMonth mes) {
		LocalDate inicioMes = mes.atDay(1);
		LocalDate inicioMesSiguiente = mes.plusMonths(1).atDay(1);

		BigDecimal gasto = Calculos.gasto(compraDao.lineasDelMes(mes));
		BigDecimal gastoMesAnterior = Calculos.gasto(compraDao.lineasDelMes(mes.minusMonths(1)));

		Optional<Recuento> fin = recuentoDao.ultimoMensualAntesDe(inicioMesSiguiente)
				.filter(r -> !r.fecha().isBefore(inicioMes)); // tiene que ser de este mes
		Optional<Recuento> inicial = recuentoDao.ultimoMensualAntesDe(inicioMes);

		if (fin.isEmpty() || inicial.isEmpty()) {
			// Sin los dos recuentos no se puede calcular el consumo. No es un error: se dice con hayDatos=false.
			return new InformeConsumo(mes, false, List.of(), gasto, gastoMesAnterior);
		}

		Map<Long, BigDecimal> cantidadInicial = porProducto(inicial.get());
		Map<Long, BigDecimal> cantidadFin = porProducto(fin.get());
		Map<Long, BigDecimal> comprado = compraDao.lineasEntre(inicial.get().fecha(), fin.get().fecha()).stream()
				.collect(Collectors.groupingBy(LineaCompra::productoId,
						Collectors.reducing(BigDecimal.ZERO, LineaCompra::cantidad, BigDecimal::add)));

		List<ConsumoProducto> lineas = productoDao.listar().stream()
				.filter(p -> cantidadInicial.containsKey(p.id()) || cantidadFin.containsKey(p.id())
						|| comprado.containsKey(p.id()))
				.map(p -> {
					BigDecimal i = cantidadInicial.getOrDefault(p.id(), BigDecimal.ZERO);
					BigDecimal c = comprado.getOrDefault(p.id(), BigDecimal.ZERO);
					BigDecimal f = cantidadFin.getOrDefault(p.id(), BigDecimal.ZERO);
					return new ConsumoProducto(p.id(), p.nombre(), i, c, f, Calculos.consumo(i, c, f));
				})
				.toList();

		return new InformeConsumo(mes, true, lineas, gasto, gastoMesAnterior);
	}

	private static Map<Long, BigDecimal> porProducto(Recuento r) {
		return r.lineas().stream()
				.collect(Collectors.toMap(LineaRecuento::productoId, LineaRecuento::cantidad));
	}
}
