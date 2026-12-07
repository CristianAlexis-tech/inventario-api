package com.cocina.inventario_api.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cocina.inventario_api.model.LineaCompra;

/**
 * Tests unitarios de las fórmulas: sin Spring ni base de datos, solo matemáticas.
 * Por eso son instantáneos.
 */
class CalculosTest {

	private static BigDecimal n(String valor) {
		return new BigDecimal(valor);
	}

	@Test
	void consumoEsInicialMasComprasMenosFin() {
		assertThat(Calculos.consumo(n("10"), n("5"), n("3"))).isEqualByComparingTo("12");
	}

	@Test
	void consumoPuedeSerNegativoYSeDevuelveTalCual() {
		// Un consumo negativo indica un error al contar; no se esconde.
		assertThat(Calculos.consumo(n("1"), n("0"), n("3"))).isEqualByComparingTo("-2");
	}

	@Test
	void gastoSumaCantidadPorCoste() {
		List<LineaCompra> lineas = List.of(
				new LineaCompra(1, n("2"), n("1.5")),
				new LineaCompra(2, n("1"), n("3")));
		assertThat(Calculos.gasto(lineas)).isEqualByComparingTo("6.0");
	}

	@Test
	void cantidadSugerida() {
		// 10 × 1.3 − 4 = 9
		assertThat(Calculos.cantidadSugerida(n("10"), n("1.3"), n("4"))).isEqualByComparingTo("9");
	}

	@Test
	void noSugiereNegativos() {
		// 10 × 1 − 15 = −5 → no se pide nada
		assertThat(Calculos.cantidadSugerida(n("10"), n("1.0"), n("15"))).isEqualByComparingTo("0");
	}
}
