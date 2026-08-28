package ar.com.padel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad de los Pasos 0 y 1.
 *
 * Todavía no hay login (eso es el Paso 2), así que la regla es simple: lo público es /health,
 * la documentación OpenAPI y la grilla de un complejo (PLAN.md sección 6: "la grilla se ve sin
 * login"); todo lo demás requiere autenticación (devuelve 401, no redirige a un formulario).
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
					"/swagger-ui.html",
					"/complejos/*/grilla"
				).permitAll()
				.anyRequest().authenticated()
			)
			// httpBasic responde 401 con WWW-Authenticate en vez de redirigir a un login HTML.
			.httpBasic(Customizer.withDefaults());
		return http.build();
	}
}
