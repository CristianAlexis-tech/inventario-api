package com.cocina.inventario_api.model;

import java.util.List;

/** Lo que habría que pedirle a un proveedor. */
public record PedidoProveedor(long proveedorId, String proveedor, List<SugerenciaPedido> lineas) {
}
