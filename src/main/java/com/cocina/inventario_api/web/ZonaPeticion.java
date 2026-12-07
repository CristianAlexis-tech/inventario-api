package com.cocina.inventario_api.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Lo que el cliente envía para crear o cambiar una zona (sin id: el id lo pone la base de datos).
 * Las anotaciones se comprueban con @Valid en el controlador; si fallan → 400.
 */
public record ZonaPeticion(
		@NotBlank(message = "el nombre es obligatorio")
		@Size(max = 80, message = "el nombre admite como mucho 80 caracteres")
		String nombre) {
}
