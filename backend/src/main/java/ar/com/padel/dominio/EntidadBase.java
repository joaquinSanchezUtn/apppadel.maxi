package ar.com.padel.dominio;

import jakarta.persistence.MappedSuperclass;

/**
 * Base común para las entidades: equals/hashCode por id, con guardia de null
 * (dos entidades nuevas -sin persistir- nunca son "iguales" entre sí, salvo que sean el mismo objeto).
 */
@MappedSuperclass
public abstract class EntidadBase {

	public abstract Long getId();

	@Override
	public boolean equals(Object otro) {
		if (this == otro) {
			return true;
		}
		if (!(otro instanceof EntidadBase otraEntidad)) {
			return false;
		}
		return getId() != null && getId().equals(otraEntidad.getId());
	}

	@Override
	public int hashCode() {
		// Constante por clase: si dependiera del id, el hash cambiaría al persistir
		// y rompería colecciones (Set, HashMap) que ya tenían la entidad antes del insert.
		return getClass().hashCode();
	}
}
