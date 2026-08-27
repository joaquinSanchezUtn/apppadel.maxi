package ar.com.padel;

import ar.com.padel.config.PadelProperties;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(PadelProperties.class)
public class BackendApplication {

	static {
		// hibernate.jdbc.time_zone=UTC (ver application.yml) también afecta el binding de
		// columnas TIME/DATE, no solo Instant: si la JVM corre en otra zona, hora_apertura/
		// hora_cierre se desplazan al guardar. Fijar la zona por defecto de la JVM en UTC
		// elimina esa ambigüedad para todos los tipos temporales.
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
