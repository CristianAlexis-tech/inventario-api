package com.cocina.inventario_api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ArranqueTest extends BaseIntegracionTest {

	@Test
	void elContextoArrancaYFlywayCreaLasTablas() {
		Integer tablas = jdbc.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables "
						+ "WHERE table_schema = DATABASE() AND table_name = 'producto'",
				Integer.class);
		assertThat(tablas).isEqualTo(1);
	}
}
