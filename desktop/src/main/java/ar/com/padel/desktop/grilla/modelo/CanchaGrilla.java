package ar.com.padel.desktop.grilla.modelo;

/** Una cancha activa del complejo, con la cantidad de turnos {@code LIBRE} del día pedido. */
public record CanchaGrilla(Long id, String nombre, boolean techada, int libres) {
}
