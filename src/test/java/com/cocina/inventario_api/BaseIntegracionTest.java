package com.cocina.inventario_api;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Base de todos los tests de integración: arranca la aplicación completa
 * contra un MySQL real que levanta Testcontainers (necesita Docker Desktop abierto).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public abstract class BaseIntegracionTest {
}
