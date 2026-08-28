package ar.com.padel.desktop.grilla;

/** Igual a {@code ErrorGrilla} de packages/core: el tipo, no el mensaje, decide la pantalla. */
public record ErrorGrilla(GrillaApiException.Tipo tipo, String mensaje) {
}
