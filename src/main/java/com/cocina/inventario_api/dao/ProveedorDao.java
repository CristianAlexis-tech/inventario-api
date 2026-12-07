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

import com.cocina.inventario_api.model.Proveedor;

/** Acceso a la tabla proveedor. Mismo patrón que ZonaDao. */
@Repository
public class ProveedorDao {

	private static final RowMapper<Proveedor> FILA_A_PROVEEDOR =
			(rs, numFila) -> new Proveedor(rs.getLong("id"), rs.getString("nombre"), rs.getString("contacto"));

	private final JdbcTemplate jdbc;

	public ProveedorDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Proveedor insertar(String nombre, String contacto) {
		KeyHolder claves = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO proveedor (nombre, contacto) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, nombre);
			ps.setString(2, contacto); // si contacto es null, se guarda NULL
			return ps;
		}, claves);
		return new Proveedor(claves.getKey().longValue(), nombre, contacto);
	}

	public List<Proveedor> listar() {
		return jdbc.query("SELECT id, nombre, contacto FROM proveedor ORDER BY nombre", FILA_A_PROVEEDOR);
	}

	public Optional<Proveedor> buscar(long id) {
		return jdbc.query("SELECT id, nombre, contacto FROM proveedor WHERE id = ?", FILA_A_PROVEEDOR, id)
				.stream()
				.findFirst();
	}

	public boolean actualizar(long id, String nombre, String contacto) {
		return jdbc.update("UPDATE proveedor SET nombre = ?, contacto = ? WHERE id = ?", nombre, contacto, id) == 1;
	}

	public boolean borrar(long id) {
		return jdbc.update("DELETE FROM proveedor WHERE id = ?", id) == 1;
	}
}
