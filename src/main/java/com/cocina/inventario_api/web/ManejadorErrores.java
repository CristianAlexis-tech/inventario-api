package com.cocina.inventario_api.web;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.cocina.inventario_api.service.ConflictoException;
import com.cocina.inventario_api.service.DatosInvalidosException;
import com.cocina.inventario_api.service.NoEncontradoException;

/**
 * Atrapa las excepciones que salen de cualquier controlador y las convierte
 * en una respuesta HTTP con su código y un JSON estándar (ProblemDetail, RFC 9457):
 * {"status":404, "title":"Not Found", "detail":"No existe la zona 9999", ...}
 * Así los controladores y servicios no tienen que saber nada de códigos HTTP.
 */
@RestControllerAdvice
public class ManejadorErrores {

	@ExceptionHandler(NoEncontradoException.class)
	public ProblemDetail noEncontrado(NoEncontradoException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(ConflictoException.class)
	public ProblemDetail conflicto(ConflictoException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler(DatosInvalidosException.class)
	public ProblemDetail datosInvalidos(DatosInvalidosException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	/** Falla un @NotBlank, @Size... de una petición con @Valid. Juntamos todos los mensajes. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail validacion(MethodArgumentNotValidException e) {
		String detalle = e.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining("; "));
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
	}

	/**
	 * El JSON no se puede ni leer: está mal escrito o trae un valor imposible de convertir
	 * (por ejemplo la unidad "CAJAS", que no está en el enum Unidad).
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ProblemDetail jsonIlegible(HttpMessageNotReadableException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"El cuerpo de la petición no es válido: revisa el formato del JSON y los valores (unidad: KG, LITRO o UNIDAD)");
	}

	/** Un parámetro de la URL no se puede convertir (por ejemplo ?mes=noviembre en vez de ?mes=2026-11). */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"El parámetro '" + e.getName() + "' no tiene un valor válido: " + e.getValue());
	}
}
