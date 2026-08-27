package ar.com.padel.repositorio;

import ar.com.padel.dominio.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
}
