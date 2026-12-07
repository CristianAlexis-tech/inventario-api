package com.cocina.inventario_api.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cocina.inventario_api.model.Compra;
import com.cocina.inventario_api.model.LineaCompra;

/** Acceso a las tablas compra (cabecera) y linea_compra (líneas). Mismo patrón que RecuentoDao. */
@Repository
public class CompraDao {

	private record Cabecera(long id, LocalDate fecha, long proveedorId) {
	}

	private record FilaLinea(long compraId, LineaCompra linea) {
	}

	private static final RowMapper<Cabecera> FILA_A_CABECERA = (rs, n) ->
			new Cabecera(rs.getLong("id"), rs.getDate("fecha").toLocalDate(), rs.getLong("proveedor_id"));

	private static final RowMapper<LineaCompra> FILA_A_LINEA = (rs, n) ->
			new LineaCompra(rs.getLong("producto_id"), rs.getBigDecimal("cantidad"), rs.getBigDecimal("coste_unitario"));

	private final JdbcTemplate jdbc;

	public CompraDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Guarda cabecera y líneas. La transacción la abre el servicio. */
	public Compra insertar(Compra c) {
		KeyHolder claves = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO compra (fecha, proveedor_id) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
			ps.setDate(1, Date.valueOf(c.fecha()));
			ps.setLong(2, c.proveedorId());
			return ps;
		}, claves);
		long id = claves.getKey().longValue();

		jdbc.batchUpdate(
				"INSERT INTO linea_compra (compra_id, producto_id, cantidad, coste_unitario) VALUES (?, ?, ?, ?)",
				c.lineas(), c.lineas().size(),
				(ps, linea) -> {
					ps.setLong(1, id);
					ps.setLong(2, linea.productoId());
					ps.setBigDecimal(3, linea.cantidad());
					ps.setBigDecimal(4, linea.costeUnitario());
				});
		return new Compra(id, c.fecha(), c.proveedorId(), c.lineas());
	}

	public Optional<Compra> buscar(long id) {
		List<Cabecera> cabeceras = jdbc.query("SELECT id, fecha, proveedor_id FROM compra WHERE id = ?", FILA_A_CABECERA, id);
		if (cabeceras.isEmpty()) {
			return Optional.empty();
		}
		List<LineaCompra> lineas = jdbc.query(
				"SELECT producto_id, cantidad, coste_unitario FROM linea_compra WHERE compra_id = ? ORDER BY id",
				FILA_A_LINEA, id);
		return Optional.of(montar(cabeceras.get(0), lineas));
	}

	/** Todas las compras, la más reciente primero. Dos consultas, sin N+1. */
	public List<Compra> listar() {
		List<Cabecera> cabeceras = jdbc.query(
				"SELECT id, fecha, proveedor_id FROM compra ORDER BY fecha DESC, id DESC", FILA_A_CABECERA);
		Map<Long, List<LineaCompra>> lineasPorCompra = jdbc.query(
						"SELECT compra_id, producto_id, cantidad, coste_unitario FROM linea_compra ORDER BY id",
						(rs, n) -> new FilaLinea(rs.getLong("compra_id"), FILA_A_LINEA.mapRow(rs, n)))
				.stream()
				.collect(Collectors.groupingBy(FilaLinea::compraId,
						Collectors.mapping(FilaLinea::linea, Collectors.toList())));

		List<Compra> resultado = new ArrayList<>();
		for (Cabecera c : cabeceras) {
			resultado.add(montar(c, lineasPorCompra.getOrDefault(c.id(), List.of())));
		}
		return resultado;
	}

	/** Líneas de las compras con fecha en (desde, hasta]: posterior a desde y hasta "hasta" incluida. */
	public List<LineaCompra> lineasEntre(LocalDate desdeExcl, LocalDate hastaIncl) {
		return jdbc.query("""
				SELECT lc.producto_id, lc.cantidad, lc.coste_unitario
				FROM linea_compra lc JOIN compra c ON c.id = lc.compra_id
				WHERE c.fecha > ? AND c.fecha <= ?""",
				FILA_A_LINEA, Date.valueOf(desdeExcl), Date.valueOf(hastaIncl));
	}

	/** Líneas de las compras hechas dentro del mes natural. */
	public List<LineaCompra> lineasDelMes(YearMonth mes) {
		return jdbc.query("""
				SELECT lc.producto_id, lc.cantidad, lc.coste_unitario
				FROM linea_compra lc JOIN compra c ON c.id = lc.compra_id
				WHERE c.fecha >= ? AND c.fecha < ?""",
				FILA_A_LINEA, Date.valueOf(mes.atDay(1)), Date.valueOf(mes.plusMonths(1).atDay(1)));
	}

	private static Compra montar(Cabecera c, List<LineaCompra> lineas) {
		return new Compra(c.id(), c.fecha(), c.proveedorId(), lineas);
	}
}
