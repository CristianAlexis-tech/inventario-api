package com.cocina.inventario_api.web;

import java.math.BigDecimal;

import com.cocina.inventario_api.model.Producto;
import com.cocina.inventario_api.model.Unidad;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Lo que el cliente envía para crear o cambiar un producto.
 * Aquí van las reglas de FORMATO (falta un dato, número negativo, demasiados decimales).
 * Las reglas de NEGOCIO (que la zona exista) van en ProductoService.
 */
public record ProductoPeticion(
		@NotBlank(message = "el nombre es obligatorio")
		@Size(max = 120, message = "el nombre admite como mucho 120 caracteres")
		String nombre,

		@NotNull(message = "la unidad es obligatoria (KG, LITRO o UNIDAD)")
		Unidad unidad,

		@NotNull(message = "la zona es obligatoria")
		Long zonaId,

		@NotNull(message = "el proveedor es obligatorio")
		Long proveedorId,

		@NotNull(message = "el stock mínimo es obligatorio")
		@DecimalMin(value = "0", message = "el stock mínimo no puede ser negativo")
		@Digits(integer = 9, fraction = 3, message = "el stock mínimo admite como mucho 3 decimales")
		BigDecimal stockMinimo) {

	/** Convierte la petición en un Producto del modelo con el id indicado (0 si aún no existe). */
	public Producto aProducto(long id) {
		return new Producto(id, nombre, unidad, zonaId, proveedorId, stockMinimo);
	}
}
