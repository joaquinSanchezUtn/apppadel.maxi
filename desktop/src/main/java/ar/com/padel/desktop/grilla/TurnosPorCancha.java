package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.CanchaGrilla;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.util.List;

/** Agrupación de turnos por cancha, lista para pintar una columna de la matriz. */
public record TurnosPorCancha(CanchaGrilla cancha, List<TurnoGrilla> turnos) {
}
