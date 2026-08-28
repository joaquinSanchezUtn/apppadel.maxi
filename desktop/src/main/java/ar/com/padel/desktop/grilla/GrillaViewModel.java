package ar.com.padel.desktop.grilla;

import ar.com.padel.desktop.grilla.modelo.EstadoTurnoPublico;
import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Estado y comportamiento de la pantalla 2 (grilla), sin nada de JavaFX en la lógica de negocio:
 * las {@code Property} solo envuelven records inmutables para que la vista pueda bindear. Mismos
 * nombres y las mismas 8 reglas que {@code useGrilla}/{@code EstadoGrilla} de packages/core (spec
 * del arquitecto, Paso 1, B4).
 *
 * <p>El {@link Executor} de fondo y el {@code Consumer<Runnable>} que publica en el hilo de UI se
 * inyectan: en producción son un hilo virtual y {@code Platform::runLater}; en los tests, {@code
 * Runnable::run} para los dos, así no hace falta JavaFX ni TestFX.
 */
public class GrillaViewModel {

	private final String slug;
	private final GrillaApi api;
	private final Executor ejecutorFondo;
	private final Consumer<Runnable> publicarEnUi;
	private final Consumer<TurnoGrilla> alElegirTurno;

	private final SimpleObjectProperty<EstadoGrilla> estado;
	private final SimpleObjectProperty<DerivadosGrilla> derivados;
	private final SimpleBooleanProperty cargando;
	private final ObservableList<TurnoGrilla> turnosVisibles = FXCollections.observableArrayList();

	/** Última fecha pedida por el usuario; permite descartar respuestas fuera de orden (regla 3). */
	private volatile String fechaSolicitada;

	public GrillaViewModel(String slug, GrillaApi api, Executor ejecutorFondo, Consumer<Runnable> publicarEnUi,
			Consumer<TurnoGrilla> alElegirTurno) {
		this.slug = slug;
		this.api = api;
		this.ejecutorFondo = ejecutorFondo;
		this.publicarEnUi = publicarEnUi;
		this.alElegirTurno = alElegirTurno;
		this.estado = new SimpleObjectProperty<>(EstadoGrilla.inicial(slug));
		this.cargando = new SimpleBooleanProperty(false);
		this.derivados = new SimpleObjectProperty<>(DerivadosGrilla.vacio());
		this.estado.addListener((observable, anterior, nuevo) -> sincronizarConEstado(nuevo));
		cargar(null); // regla 1: primera carga sin fecha, toma rango.minima del backend
	}

	public ReadOnlyObjectProperty<EstadoGrilla> estadoProperty() {
		return estado;
	}

	public EstadoGrilla getEstado() {
		return estado.get();
	}

	public ReadOnlyObjectProperty<DerivadosGrilla> derivadosProperty() {
		return derivados;
	}

	public DerivadosGrilla getDerivados() {
		return derivados.get();
	}

	public ReadOnlyBooleanProperty cargandoProperty() {
		return cargando;
	}

	public ObservableList<TurnoGrilla> getTurnosVisibles() {
		return turnosVisibles;
	}

	// ---- Acciones (mismos cuatro métodos que AccionesGrilla, más puedeElegir) ----

	/** Regla 3: limpia el error, prende {@code cargando} y mantiene visible la grilla anterior. */
	public void seleccionarFecha(String fecha) {
		cargar(fecha);
	}

	/** Regla 4: filtra {@code turnosVisibles} en memoria, nunca pega a la red. */
	public void seleccionarCancha(Long canchaId) {
		EstadoGrilla actual = estado.get();
		estado.set(new EstadoGrilla(
				actual.slug(), actual.fecha(), canchaId, actual.cargando(), actual.error(), actual.grilla()));
	}

	public void recargar() {
		cargar(estado.get().fecha());
	}

	/** Regla 6/7: solo dispara la navegación inyectada si el turno es accionable. */
	public void elegirTurno(Long turnoId) {
		GrillaResponse grilla = estado.get().grilla();
		if (grilla == null) {
			return;
		}
		grilla.turnos().stream()
				.filter(t -> t.id().equals(turnoId))
				.findFirst()
				.filter(this::puedeElegir)
				.ifPresent(alElegirTurno);
	}

	/** Regla 6: solo LIBRE es accionable (ni OCUPADO con esMia, ni BLOQUEADO, ni PASADO). */
	public boolean puedeElegir(TurnoGrilla turno) {
		return turno.estado() == EstadoTurnoPublico.LIBRE;
	}

	// ---- Carga ----

	private void cargar(String fecha) {
		fechaSolicitada = fecha;
		EstadoGrilla actual = estado.get();
		estado.set(new EstadoGrilla(
				actual.slug(), actual.fecha(), actual.canchaSeleccionada(), true, null, actual.grilla()));
		ejecutorFondo.execute(() -> {
			try {
				GrillaResponse respuesta = api.obtenerGrilla(slug, fecha);
				publicarEnUi.accept(() -> aplicarRespuesta(respuesta));
			} catch (GrillaApiException excepcion) {
				publicarEnUi.accept(() -> aplicarError(excepcion));
			}
		});
	}

	private void aplicarRespuesta(GrillaResponse respuesta) {
		String fechaRespuesta = respuesta.fecha().toString();
		String pedida = fechaSolicitada;
		if (pedida != null && !pedida.isEmpty() && !pedida.equals(fechaRespuesta)) {
			return; // regla 3: la fecha ya no es la seleccionada, se descarta
		}
		EstadoGrilla actual = estado.get();
		Long canchaValidada = validarCanchaSeleccionada(actual.canchaSeleccionada(), respuesta); // regla 5
		estado.set(new EstadoGrilla(actual.slug(), fechaRespuesta, canchaValidada, false, null, respuesta));
		fechaSolicitada = fechaRespuesta;
	}

	private void aplicarError(GrillaApiException error) {
		EstadoGrilla actual = estado.get();
		estado.set(new EstadoGrilla(actual.slug(), actual.fecha(), actual.canchaSeleccionada(), false,
				new ErrorGrilla(error.tipo(), error.getMessage()), actual.grilla()));
	}

	/** Regla 5: si la cancha seleccionada no existe en la nueva grilla, se cae a "todas". */
	private static Long validarCanchaSeleccionada(Long canchaSeleccionada, GrillaResponse respuesta) {
		if (canchaSeleccionada == null) {
			return null;
		}
		boolean existe = respuesta.canchas().stream().anyMatch(c -> c.id().equals(canchaSeleccionada));
		return existe ? canchaSeleccionada : null;
	}

	private void sincronizarConEstado(EstadoGrilla nuevo) {
		cargando.set(nuevo.cargando());
		DerivadosGrilla calculados = DerivadosGrilla.calcular(nuevo);
		derivados.set(calculados);
		turnosVisibles.setAll(calculados.turnosVisibles());
	}
}
