package com.cocina.inventario_api.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lo que el cliente envía para crear o cambiar un proveedor. El contacto es opcional. */
public record ProveedorPeticion(
		@NotBlank(message = "el nombre es obligatorio")
		@Size(max = 120, message = "el nombre admite como mucho 120 caracteres")
		String nombre,

		@Size(max = 200, message = "el contacto admite como mucho 200 caracteres")
		String contacto) {
}
