package com.cocina.inventario_api.model;

import java.time.LocalDate;
import java.util.List;

/** Un albarán completo: cabecera (fecha y proveedor) y sus líneas. */
public record Compra(long id, LocalDate fecha, long proveedorId, List<LineaCompra> lineas) {
}
