package ar.com.padel.web;

import ar.com.padel.servicio.GrillaService;
import ar.com.padel.web.dto.GrillaResponse;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Pantalla 2 del plan: grilla de un complejo (canchas x horarios). Pública, sin login
 * (PLAN.md sección 6: "la grilla se ve sin login"), ver SeguridadConfig.
 */
@RestController
public class GrillaController {

	private final GrillaService grillaService;

	public GrillaController(GrillaService grillaService) {
		this.grillaService = grillaService;
	}

	@GetMapping("/complejos/{slug}/grilla")
	public GrillaResponse grilla(@PathVariable String slug,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
		return grillaService.obtenerGrilla(slug, fecha);
	}
}
