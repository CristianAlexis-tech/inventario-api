package com.cocina.inventario_api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.cocina.inventario_api.model.LineaCompra;

/**
 * Las fórmulas del negocio, sin base de datos ni Spring: funciones puras
 * (mismos datos de entrada → mismo resultado). Por eso se prueban con tests unitarios.
 */
public final class Calculos {

	private Calculos() {
		// Solo métodos estáticos: no se crean objetos de esta clase.
	}

	/**
	 * Lo que se ha gastado de un producto: lo que había + lo que entró − lo que queda.
	 * Puede salir negativo si se contó mal; se devuelve tal cual para que se vea.
	 */
	public static BigDecimal consumo(BigDecimal inicial, BigDecimal compras, BigDecimal fin) {
		return inicial.add(compras).subtract(fin);
	}

	/** Dinero gastado: suma de cantidad × coste unitario de cada línea. */
	public static BigDecimal gasto(List<LineaCompra> lineas) {
		return lineas.stream()
				.map(l -> l.cantidad().multiply(l.costeUnitario()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/**
	 * Cuánto pedir: lo que falta para llegar a mínimo × factor. Nunca negativo.
	 * Se redondea hacia arriba a 3 decimales: mejor pedir un gramo de más que de menos.
	 */
	public static BigDecimal cantidadSugerida(BigDecimal minimo, BigDecimal factor, BigDecimal stock) {
		return minimo.multiply(factor).subtract(stock).max(BigDecimal.ZERO).setScale(3, RoundingMode.UP);
	}
}
