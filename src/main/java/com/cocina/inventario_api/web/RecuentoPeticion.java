package com.cocina.inventario_api.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.cocina.inventario_api.model.LineaRecuento;
import com.cocina.inventario_api.model.Recuento;
import com.cocina.inventario_api.model.TipoRecuento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Lo que envía el móvil al terminar de contar. Ejemplo:
 * {"fecha":"2026-11-30","tipo":"MENSUAL","lineas":[{"productoId":1,"cantidad":2.5}]}
 */
public record RecuentoPeticion(
		@NotNull(message = "la fecha es obligatoria")
		LocalDate fecha,

		@NotNull(message = "el tipo es obligatorio (MENSUAL o RAPIDO)")
		TipoRecuento tipo,

		// @Valid aquí hace que también se validen las reglas de DENTRO de cada línea.
		@NotEmpty(message = "el recuento tiene que tener al menos una línea")
		List<@Valid Linea> lineas) {

	public record Linea(
			@NotNull(message = "el producto es obligatorio")
			Long productoId,

			@NotNull(message = "la cantidad es obligatoria")
			@DecimalMin(value = "0", message = "la cantidad no puede ser negativa")
			@Digits(integer = 9, fraction = 3, message = "la cantidad admite como mucho 3 decimales")
			BigDecimal cantidad) {
	}

	public Recuento aRecuento() {
		List<LineaRecuento> lineasModelo = lineas.stream()
				.map(l -> new LineaRecuento(l.productoId(), l.cantidad()))
				.toList();
		return new Recuento(0, fecha, tipo, lineasModelo);
	}
}
