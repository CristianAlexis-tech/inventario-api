package com.cocina.inventario_api.model;

import java.math.BigDecimal;

/** Una línea del pedido sugerido. sinRecuento = true si el producto nunca se ha contado. */
public record SugerenciaPedido(long productoId, String nombre, BigDecimal stockActual, boolean sinRecuento,
		BigDecimal cantidadSugerida) {
}
