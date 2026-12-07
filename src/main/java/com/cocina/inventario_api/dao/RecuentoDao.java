package com.cocina.inventario_api.dao;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cocina.inventario_api.model.LineaRecuento;
import com.cocina.inventario_api.model.Recuento;
import com.cocina.inventario_api.model.TipoRecuento;

/**
 * Acceso a las tablas recuento (cabecera) y linea_recuento (líneas).
 * Un Recuento del modelo se reparte entre las dos tablas al guardar
 * y se vuelve a montar al leer.
 */
@Repository
public class RecuentoDao {

	/** Una cabecera leída de la tabla, todavía sin sus líneas. */
	private record Cabecera(long id, Date fecha, String tipo) {
	}

	/** Una línea leída de la tabla, sabiendo a qué recuento pertenece. */
	private record FilaLinea(long recuentoId, LineaRecuento linea) {
	}

	private final JdbcTemplate jdbc;

	public RecuentoDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/**
	 * Guarda la cabecera y después todas las líneas. Este método NO abre la transacción:
	 * eso lo hace el servicio, que es quien sabe que las dos cosas van juntas.
	 */
	public Recuento insertar(Recuento r) {
		KeyHolder claves = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO recuento (fecha, tipo) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
			ps.setDate(1, Date.valueOf(r.fecha()));
			ps.setString(2, r.tipo().name());
			return ps;
		}, claves);
		long id = claves.getKey().longValue();

		// batchUpdate manda todas las líneas a MySQL de una vez, en vez de un INSERT por viaje.
		jdbc.batchUpdate(
				"INSERT INTO linea_recuento (recuento_id, producto_id, cantidad) VALUES (?, ?, ?)",
				r.lineas(),
				r.lineas().size(),
				(ps, linea) -> {
					ps.setLong(1, id);
					ps.setLong(2, linea.productoId());
					ps.setBigDecimal(3, linea.cantidad());
				});

		return new Recuento(id, r.fecha(), r.tipo(), r.lineas());
	}

	public Optional<Recuento> buscar(long id) {
		List<Cabecera> cabeceras = jdbc.query(
				"SELECT id, fecha, tipo FROM recuento WHERE id = ?", (rs, n) -> leerCabecera(rs), id);
		if (cabeceras.isEmpty()) {
			return Optional.empty();
		}
		List<LineaRecuento> lineas = jdbc.query(
				"SELECT producto_id, cantidad FROM linea_recuento WHERE recuento_id = ? ORDER BY producto_id",
				(rs, n) -> new LineaRecuento(rs.getLong("producto_id"), rs.getBigDecimal("cantidad")),
				id);
		return Optional.of(montar(cabeceras.get(0), lineas));
	}

	/**
	 * Todos los recuentos, el más reciente primero, cada uno con sus líneas.
	 * Se hacen solo DOS consultas (cabeceras y todas las líneas) y se reparten en Java.
	 * La alternativa ingenua, una consulta de líneas por cada recuento, haría 1 + N viajes
	 * a la base de datos (el famoso "problema N+1").
	 */
	public List<Recuento> listar() {
		List<Cabecera> cabeceras = jdbc.query(
				"SELECT id, fecha, tipo FROM recuento ORDER BY fecha DESC, id DESC", (rs, n) -> leerCabecera(rs));

		Map<Long, List<LineaRecuento>> lineasPorRecuento = jdbc.query(
						"SELECT recuento_id, producto_id, cantidad FROM linea_recuento ORDER BY producto_id",
						(rs, n) -> new FilaLinea(rs.getLong("recuento_id"),
								new LineaRecuento(rs.getLong("producto_id"), rs.getBigDecimal("cantidad"))))
				.stream()
				.collect(Collectors.groupingBy(FilaLinea::recuentoId,
						Collectors.mapping(FilaLinea::linea, Collectors.toList())));

		List<Recuento> resultado = new ArrayList<>();
		for (Cabecera c : cabeceras) {
			resultado.add(montar(c, lineasPorRecuento.getOrDefault(c.id(), List.of())));
		}
		return resultado;
	}

	/** El último recuento MENSUAL con fecha anterior a hastaExcl (sin incluirla). */
	public Optional<Recuento> ultimoMensualAntesDe(LocalDate hastaExcl) {
		return jdbc.query(
						"SELECT id FROM recuento WHERE tipo = 'MENSUAL' AND fecha < ? ORDER BY fecha DESC, id DESC LIMIT 1",
						(rs, n) -> rs.getLong("id"), Date.valueOf(hastaExcl))
				.stream()
				.findFirst()
				.flatMap(this::buscar);
	}

	/**
	 * La última cantidad contada de cada producto hasta una fecha, en recuentos de cualquier tipo.
	 * Se recorren las líneas de la más antigua a la más reciente y cada una pisa a la anterior,
	 * así un recuento rápido que solo cuenta el pollo no pone a cero el resto de productos.
	 */
	public Map<Long, BigDecimal> ultimasCantidadesHasta(LocalDate fecha) {
		Map<Long, BigDecimal> cantidades = new HashMap<>();
		jdbc.query("""
				SELECT lr.producto_id, lr.cantidad
				FROM linea_recuento lr JOIN recuento r ON r.id = lr.recuento_id
				WHERE r.fecha <= ?
				ORDER BY r.fecha, r.id""",
				(RowCallbackHandler) rs -> cantidades.put(rs.getLong("producto_id"), rs.getBigDecimal("cantidad")),
				Date.valueOf(fecha));
		return cantidades;
	}

	private static Cabecera leerCabecera(ResultSet rs) throws SQLException {
		return new Cabecera(rs.getLong("id"), rs.getDate("fecha"), rs.getString("tipo"));
	}

	private static Recuento montar(Cabecera c, List<LineaRecuento> lineas) {
		return new Recuento(c.id(), c.fecha().toLocalDate(), TipoRecuento.valueOf(c.tipo()), lineas);
	}
}
