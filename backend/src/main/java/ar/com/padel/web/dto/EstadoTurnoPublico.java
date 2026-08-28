package ar.com.padel.web.dto;

/**
 * Estado de un turno tal como lo ve el jugador en la grilla. No es 1 a 1 con
 * {@link ar.com.padel.dominio.EstadoTurno}: PASADO no existe en la base (se calcula contra la
 * hora actual) y pisa a cualquier otro estado, porque un turno que ya empezó no es reservable
 * sin importar si estaba LIBRE, RESERVADO o BLOQUEADO.
 */
public enum EstadoTurnoPublico {
	LIBRE,
	OCUPADO,
	BLOQUEADO,
	PASADO
}
