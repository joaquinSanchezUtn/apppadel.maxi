package ar.com.padel.repositorio;

import ar.com.padel.dominio.PrecioFranja;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrecioFranjaRepository extends JpaRepository<PrecioFranja, Long> {

	List<PrecioFranja> findByCanchaId(Long canchaId);
}
