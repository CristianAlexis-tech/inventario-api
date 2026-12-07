package com.cocina.inventario_api.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Una hoja de inventario completa: la cabecera (fecha y tipo) y sus líneas.
 * En la base de datos son dos tablas (recuento y linea_recuento); aquí van juntas.
 */
public record Recuento(long id, LocalDate fecha, TipoRecuento tipo, List<LineaRecuento> lineas) {
}
