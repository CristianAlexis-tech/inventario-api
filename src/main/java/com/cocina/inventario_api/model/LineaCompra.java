package com.cocina.inventario_api.model;

import java.math.BigDecimal;

/** Una línea del albarán: de este producto, esta cantidad, a este precio por unidad. */
public record LineaCompra(long productoId, BigDecimal cantidad, BigDecimal costeUnitario) {
}
