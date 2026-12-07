package com.cocina.inventario_api.service;

/**
 * Los datos enviados no cumplen una regla de negocio (por ejemplo, un producto
 * con una zona que no existe). ManejadorErrores la convierte en un 400.
 */
public class DatosInvalidosException extends RuntimeException {
	public DatosInvalidosException(String mensaje) {
		super(mensaje);
	}
}
