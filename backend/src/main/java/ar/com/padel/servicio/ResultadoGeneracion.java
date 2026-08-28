package ar.com.padel.servicio;

/** Resultado de una corrida de {@link GeneradorTurnosService#generar}. */
public record ResultadoGeneracion(int creados, int salteados) {
}
