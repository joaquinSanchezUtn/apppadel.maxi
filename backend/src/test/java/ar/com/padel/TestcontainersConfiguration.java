package ar.com.padel;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

// Público: los tests de integración de otros paquetes (servicio, web) la importan con @Import.
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	// Fijo en 8.4 (no "latest"): las columnas generadas y el índice único con NULL son parte
	// de lo que se está probando, así que la versión de MySQL no puede ser una variable suelta.
	@Bean
	@ServiceConnection
	MySQLContainer mysqlContainer() {
		return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
	}

}
