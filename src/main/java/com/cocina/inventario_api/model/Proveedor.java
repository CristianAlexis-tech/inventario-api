package com.cocina.inventario_api.model;

/** A quién se le compran los productos. El contacto es opcional (puede ser null). */
public record Proveedor(long id, String nombre, String contacto) {
}
