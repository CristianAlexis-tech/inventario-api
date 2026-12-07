package com.cocina.inventario_api.model;

/**
 * MENSUAL: el recuento completo de fin de mes, el que se usa para calcular el consumo.
 * RAPIDO: un recuento suelto entre medias (por ejemplo, antes de hacer un pedido).
 */
public enum TipoRecuento {
	MENSUAL, RAPIDO
}
