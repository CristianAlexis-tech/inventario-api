package com.cocina.inventario_api.service;

/** Lo que se pide no existe. ManejadorErrores la convierte en un 404. */
public class NoEncontradoException extends RuntimeException {
	public NoEncontradoException(String mensaje) {
		super(mensaje);
	}
}
