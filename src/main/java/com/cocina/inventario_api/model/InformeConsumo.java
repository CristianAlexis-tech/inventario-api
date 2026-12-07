package com.cocina.inventario_api.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Informe de un mes. hayDatos es false si falta el recuento mensual inicial o el final:
 * en ese caso no se puede calcular el consumo, pero el gasto sí.
 */
public record InformeConsumo(YearMonth mes, boolean hayDatos, List<ConsumoProducto> lineas,
		BigDecimal gasto, BigDecimal gastoMesAnterior) {
}
