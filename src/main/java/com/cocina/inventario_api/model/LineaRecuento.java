package com.cocina.inventario_api.model;

import java.math.BigDecimal;

/** Una línea de la hoja de inventario: de este producto, he contado esta cantidad. */
public record LineaRecuento(long productoId, BigDecimal cantidad) {
}
