package com.cocina.inventario_api.model;

/**
 * En qué se cuenta un producto. Es un enum y no un String libre para que
 * nadie pueda escribir "Kg", "kilos" o "CAJAS": solo existen estos tres valores.
 */
public enum Unidad {
	KG, LITRO, UNIDAD
}
