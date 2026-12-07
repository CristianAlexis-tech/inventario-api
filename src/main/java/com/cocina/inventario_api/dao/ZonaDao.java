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

import com.cocina.inventario_api.model.Zona;

/**
 * Acceso a la tabla zona. Solo SQL: aquí no hay reglas de negocio.
 * Si algo falla en la base de datos, la excepción sube tal cual al servicio,
 * que es quien decide qué significa.
 */
@Repository
public class ZonaDao {

	/** Convierte una fila del ResultSet en un objeto Zona. Se usa en todos los SELECT. */
	private static final RowMapper<Zona> FILA_A_ZONA =
			(rs, numFila) -> new Zona(rs.getLong("id"), rs.getString("nombre"));

	private final JdbcTemplate jdbc;

	/** Spring nos pasa el JdbcTemplate ya configurado con la conexión (inyección por constructor). */
	public ZonaDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Zona insertar(String nombre) {
		// El id lo genera MySQL (AUTO_INCREMENT). KeyHolder sirve para recuperarlo después del INSERT.
		KeyHolder claves = new GeneratedKeyHolder();
		jdbc.update(conexion -> {
			PreparedStatement ps = conexion.prepareStatement(
					"INSERT INTO zona (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, nombre);
			return ps;
		}, claves);
		return new Zona(claves.getKey().longValue(), nombre);
	}

	public List<Zona> listar() {
		return jdbc.query("SELECT id, nombre FROM zona ORDER BY nombre", FILA_A_ZONA);
	}

	/** Optional: puede que no exista. El DAO no decide si eso es un error; lo decide el servicio. */
	public Optional<Zona> buscar(long id) {
		return jdbc.query("SELECT id, nombre FROM zona WHERE id = ?", FILA_A_ZONA, id)
				.stream()
				.findFirst();
	}

	/** Devuelve true si había una fila con ese id. */
	public boolean actualizar(long id, String nombre) {
		return jdbc.update("UPDATE zona SET nombre = ? WHERE id = ?", nombre, id) == 1;
	}

	/** Devuelve true si había una fila con ese id. */
	public boolean borrar(long id) {
		return jdbc.update("DELETE FROM zona WHERE id = ?", id) == 1;
	}
}
