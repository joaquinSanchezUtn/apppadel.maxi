package ar.com.padel.repositorio;

import ar.com.padel.dominio.Complejo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplejoRepository extends JpaRepository<Complejo, Long> {
}
