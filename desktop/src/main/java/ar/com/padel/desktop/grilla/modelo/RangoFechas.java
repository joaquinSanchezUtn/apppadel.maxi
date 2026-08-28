package ar.com.padel.desktop.grilla.modelo;

import java.time.LocalDate;

/** minima = hoy (según el reloj del backend); maxima = hoy + diasAnticipacion del complejo. */
public record RangoFechas(LocalDate minima, LocalDate maxima) {
}
