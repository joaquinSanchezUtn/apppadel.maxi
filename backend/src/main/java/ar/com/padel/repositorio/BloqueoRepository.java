package ar.com.padel.repositorio;

import ar.com.padel.dominio.Bloqueo;
import org.springframework.data.jpa.repository.JpaRepository;

/** No se usa todavía en el Paso 0 (aplicar bloqueos a turnos es Paso 6). */
public interface BloqueoRepository extends JpaRepository<Bloqueo, Long> {
}
