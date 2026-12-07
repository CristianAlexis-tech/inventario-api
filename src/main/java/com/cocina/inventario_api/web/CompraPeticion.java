package com.cocina.inventario_api.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.cocina.inventario_api.model.Compra;
import com.cocina.inventario_api.model.LineaCompra;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** Lo que se envía al registrar un albarán. */
public record CompraPeticion(
		@NotNull(message = "la fecha es obligatoria")
		LocalDate fecha,

		@NotNull(message = "el proveedor es obligatorio")
		Long proveedorId,

		@NotEmpty(message = "la compra tiene que tener al menos una línea")
		List<@Valid Linea> lineas) {

	public record Linea(
			@NotNull(message = "el producto es obligatorio")
			Long productoId,

			@NotNull(message = "la cantidad es obligatoria")
			@DecimalMin(value = "0", inclusive = false, message = "la cantidad tiene que ser mayor que 0")
			@Digits(integer = 9, fraction = 3, message = "la cantidad admite como mucho 3 decimales")
			BigDecimal cantidad,

			@NotNull(message = "el coste unitario es obligatorio")
			@DecimalMin(value = "0", message = "el coste no puede ser negativo")
			@Digits(integer = 8, fraction = 4, message = "el coste admite como mucho 4 decimales")
			BigDecimal costeUnitario) {
	}

	public Compra aCompra() {
		List<LineaCompra> lineasModelo = lineas.stream()
				.map(l -> new LineaCompra(l.productoId(), l.cantidad(), l.costeUnitario()))
				.toList();
		return new Compra(0, fecha, proveedorId, lineasModelo);
	}
}
