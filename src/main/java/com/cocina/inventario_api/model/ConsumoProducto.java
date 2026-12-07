package com.cocina.inventario_api.model;

import java.math.BigDecimal;

/** Una fila del informe: lo que había, lo que entró, lo que queda y lo que se gastó. */
public record ConsumoProducto(long productoId, String nombre, BigDecimal inicial, BigDecimal compras,
		BigDecimal fin, BigDecimal consumo) {
}
