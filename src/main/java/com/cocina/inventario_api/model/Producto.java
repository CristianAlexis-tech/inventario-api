package com.cocina.inventario_api.model;

import java.math.BigDecimal;

/**
 * Un producto del inventario. zonaId y proveedorId apuntan a otras tablas (claves ajenas).
 * stockMinimo es BigDecimal porque guarda decimales exactos (0.250 kg), cosa que double no hace.
 * Un id 0 significa "todavía no está guardado": el id de verdad lo da MySQL al insertar.
 */
public record Producto(long id, String nombre, Unidad unidad, long zonaId, long proveedorId, BigDecimal stockMinimo) {
}
