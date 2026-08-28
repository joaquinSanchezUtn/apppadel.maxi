package ar.com.padel.repositorio;

import ar.com.padel.dominio.Bloqueo;
import ar.com.padel.dominio.TipoBloqueo;
import java.time.DayOfWeek;
import org.springframework.data.jpa.repository.JpaRepository;

/** La edición de bloqueos (crear/borrar desde el panel) es Paso 6; acá solo lo usa el seed de dev. */
public interface BloqueoRepository extends JpaRepository<Bloqueo, Long> {

	boolean existsByCanchaIdAndTipo(Long canchaId, TipoBloqueo tipo);

	boolean existsByCanchaIdAndTipoAndDiaSemana(Long canchaId, TipoBloqueo tipo, DayOfWeek diaSemana);
}
