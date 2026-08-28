package ar.com.padel.desktop.grilla.modelo;

/** {@code libres} nunca cuenta turnos pasados, aunque en la base sigan LIBRE. */
public record ResumenGrilla(int total, int libres) {
}
