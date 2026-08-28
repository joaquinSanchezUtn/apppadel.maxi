package ar.com.padel.desktop.grilla.modelo;

/**
 * Estado público de un turno tal como lo ve el jugador (nunca RESERVADO: eso es un detalle
 * interno del backend). Igual al enum {@code EstadoTurnoPublico} de la API y al tipo homónimo
 * de {@code packages/core} — spec del arquitecto, Paso 1 (B2).
 */
public enum EstadoTurnoPublico {
	LIBRE,
	OCUPADO,
	BLOQUEADO,
	PASADO
}
