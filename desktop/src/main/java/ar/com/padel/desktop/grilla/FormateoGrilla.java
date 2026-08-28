package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.RangoFechas;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Funciones puras de formateo, sin {@code Intl} ni {@code NumberFormat} (motivo: React Native en
 * Android recorta ICU). Algoritmo idéntico al de {@code packages/core/src/grilla/formato.ts} —
 * mismos nombres, mismos casos de test en los dos lenguajes (spec del arquitecto B4).
 */
public final class FormateoGrilla {

	private static final String[] DIAS_ABREVIADOS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};

	private FormateoGrilla() {
	}

	/**
	 * Redondea a 2 decimales (HALF_UP); si los decimales son 0 se omiten; agrupa la parte entera
	 * cada 3 dígitos con {@code .}; separador decimal {@code ,}; prefijo {@code $} sin espacio.
	 * {@code 34000 -> "$34.000"}; {@code 28500.5 -> "$28.500,50"}; {@code 0 -> "$0"}.
	 */
	public static String formatearPrecio(BigDecimal numero) {
		BigDecimal redondeado = numero.setScale(2, RoundingMode.HALF_UP).abs();
		String signo = numero.signum() < 0 ? "-" : "";
		long parteEntera = redondeado.longValue();
		BigDecimal soloDecimales = redondeado.subtract(BigDecimal.valueOf(parteEntera));
		boolean sinDecimales = soloDecimales.compareTo(BigDecimal.ZERO) == 0;
		String enteraTexto = agruparMiles(parteEntera);
		if (sinDecimales) {
			return signo + "$" + enteraTexto;
		}
		int decimales = soloDecimales.movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValue();
		return signo + "$" + enteraTexto + "," + String.format("%02d", decimales);
	}

	private static String agruparMiles(long valor) {
		String digitos = Long.toString(valor);
		StringBuilder resultado = new StringBuilder();
		int contador = 0;
		for (int i = digitos.length() - 1; i >= 0; i--) {
			resultado.append(digitos.charAt(i));
			contador++;
			if (contador % 3 == 0 && i != 0) {
				resultado.append('.');
			}
		}
		return resultado.reverse().toString();
	}

	/** {@code "2026-08-27T23:00:00" -> "23:00"}. Sin zonas ni parseo, solo substring. */
	public static String formatearHora(String iso) {
		return iso.substring(11, 16);
	}

	/** {@code "23:00 – 00:30 +1"} (el {@code +1} solo si {@code cruzaMedianoche}). */
	public static String formatearRangoHorario(String horaInicio, String horaFin, boolean cruzaMedianoche) {
		String rango = horaInicio + " – " + horaFin;
		return cruzaMedianoche ? rango + " +1" : rango;
	}

	/** {@code Libre | Ocupado | Tu reserva | Bloqueado | Pasado}. {@code esMia} no pisa PASADO. */
	public static String etiquetaEstado(EstadoTurnoPublico estado, boolean esMia) {
		if (estado == EstadoTurnoPublico.OCUPADO && esMia) {
			return "Tu reserva";
		}
		return switch (estado) {
			case LIBRE -> "Libre";
			case OCUPADO -> "Ocupado";
			case BLOQUEADO -> "Bloqueado";
			case PASADO -> "Pasado";
		};
	}

	/**
	 * {@code dias = [minima .. min(maxima, minima+6)]}: como mucho 7 chips, menos si el complejo
	 * tiene una anticipación corta. {@code etiquetaDia} es "Hoy" para {@code minima}, "Mañana"
	 * para {@code minima+1} y el día abreviado en español para el resto.
	 */
	public static List<DiaTira> construirTiraDias(RangoFechas rango, LocalDate fechaSeleccionada) {
		LocalDate minima = rango.minima();
		LocalDate maxima = rango.maxima();
		LocalDate maximaDeLaTira = minima.plusDays(6);
		LocalDate limite = maxima.isBefore(maximaDeLaTira) ? maxima : maximaDeLaTira;

		List<DiaTira> dias = new ArrayList<>();
		for (LocalDate fecha = minima; !fecha.isAfter(limite); fecha = fecha.plusDays(1)) {
			boolean habilitado = !fecha.isBefore(minima) && !fecha.isAfter(maxima);
			boolean seleccionado = fecha.equals(fechaSeleccionada);
			dias.add(new DiaTira(fecha, etiquetaDia(fecha, minima), etiquetaNumero(fecha), seleccionado, habilitado));
		}
		return dias;
	}

	private static String etiquetaDia(LocalDate fecha, LocalDate minima) {
		if (fecha.equals(minima)) {
			return "Hoy";
		}
		if (fecha.equals(minima.plusDays(1))) {
			return "Mañana";
		}
		return DIAS_ABREVIADOS[fecha.getDayOfWeek().getValue() - 1];
	}

	private static String etiquetaNumero(LocalDate fecha) {
		return String.valueOf(fecha.getDayOfMonth());
	}
}
