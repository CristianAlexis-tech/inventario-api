package com.cocina.inventario_api.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cocina.inventario_api.model.Producto;
import com.cocina.inventario_api.model.Unidad;

/** Acceso a la tabla producto. Mismo patrón que ZonaDao, con más columnas. */
@Repository
public class ProductoDao {

	private static final String COLUMNAS = "id, nombre, unidad, zona_id, proveedor_id, stock_minimo";

	private static final RowMapper<Producto> FILA_A_PRODUCTO = (rs, numFila) -> new Producto(
			rs.getLong("id"),
			rs.getString("nombre"),
			Unidad.valueOf(rs.getString("unidad")),   // el texto "KG" de la tabla pasa a ser Unidad.KG
			rs.getLong("zona_id"),
			rs.getLong("proveedor_id"),
			rs.getBigDecimal("stock_minimo"));        // getBigDecimal, nunca getDouble: no se pierde precisión

	private final JdbcTemplate jdbc;

	public ProductoDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Guarda el producto (se ignora su id) y lo devuelve con el id que ha generado MySQL. */
	public Producto insertar(Producto p) {
		KeyHolder claves = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO producto (nombre, unidad, zona_id, proveedor_id, stock_minimo) VALUES (?, ?, ?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, p.nombre());
			ps.setString(2, p.unidad().name()); // Unidad.KG se guarda como el texto "KG"
			ps.setLong(3, p.zonaId());
			ps.setLong(4, p.proveedorId());
			ps.setBigDecimal(5, p.stockMinimo());
			return ps;
		}, claves);
		return new Producto(claves.getKey().longValue(), p.nombre(), p.unidad(), p.zonaId(), p.proveedorId(), p.stockMinimo());
	}

	public List<Producto> listar() {
		return jdbc.query("SELECT " + COLUMNAS + " FROM producto ORDER BY nombre", FILA_A_PRODUCTO);
	}

	public Optional<Producto> buscar(long id) {
		return jdbc.query("SELECT " + COLUMNAS + " FROM producto WHERE id = ?", FILA_A_PRODUCTO, id)
				.stream()
				.findFirst();
	}

	/** Actualiza el producto con el id de p. Devuelve true si existía. */
	public boolean actualizar(Producto p) {
		return jdbc.update(
				"UPDATE producto SET nombre = ?, unidad = ?, zona_id = ?, proveedor_id = ?, stock_minimo = ? WHERE id = ?",
				p.nombre(), p.unidad().name(), p.zonaId(), p.proveedorId(), p.stockMinimo(), p.id()) == 1;
	}

	public boolean borrar(long id) {
		return jdbc.update("DELETE FROM producto WHERE id = ?", id) == 1;
	}
}
