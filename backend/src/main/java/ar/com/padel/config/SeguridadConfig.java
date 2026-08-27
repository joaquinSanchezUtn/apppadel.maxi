package ar.com.padel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad del Paso 0.
 *
 * En este paso todavía no hay login (eso es el Paso 2), así que la regla es simple:
 * lo público es /health y la documentación OpenAPI, todo lo demás requiere autenticación
 * (devuelve 401, no redirige a un formulario de login).
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

	@Bean
	SecurityFilterChain cadenaFiltros(HttpSecurity http) throws Exception {
		http
			// API sin sesión de navegador: no hace falta protección CSRF basada en cookies.
			.csrf(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(autorizacion -> autorizacion
				.requestMatchers(
					"/health",
					"/v3/api-docs/**",
					"/swagger-ui/**",
					"/swagger-ui.html"
				).permitAll()
				.anyRequest().authenticated()
			)
			// httpBasic responde 401 con WWW-Authenticate en vez de redirigir a un login HTML.
			.httpBasic(Customizer.withDefaults());
		return http.build();
	}
}
