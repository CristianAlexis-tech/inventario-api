package com.cocina.inventario_api.service;

/**
 * La petición es correcta, pero choca con lo que ya hay guardado
 * (por ejemplo, borrar una zona que tiene productos). ManejadorErrores la convierte en un 409.
 */
public class ConflictoException extends RuntimeException {
	public ConflictoException(String mensaje) {
		super(mensaje);
	}
}
