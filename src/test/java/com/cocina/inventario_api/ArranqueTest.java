package com.cocina.inventario_api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class ArranqueTest extends BaseIntegracionTest {

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void elContextoArrancaYFlywayCreaLasTablas() {
		Integer tablas = jdbc.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables "
						+ "WHERE table_schema = DATABASE() AND table_name = 'producto'",
				Integer.class);
		assertThat(tablas).isEqualTo(1);
	}
}
