package com.caiodalnegro.pousada;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Sobe um PostgreSQL descartável para os testes, isolado do banco de desenvolvimento.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	// @ServiceConnection configura URL, usuário e senha do datasource automaticamente.
	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		// Mesma versão usada no docker-compose.yml.
		return new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));
	}

}
