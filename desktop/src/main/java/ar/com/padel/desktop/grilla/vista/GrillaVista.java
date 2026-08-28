package ar.com.padel.desktop.grilla.vista;

import ar.com.padel.desktop.grilla.DerivadosGrilla;
import ar.com.padel.desktop.grilla.EstadoGrilla;
import ar.com.padel.desktop.grilla.ErrorGrilla;
import ar.com.padel.desktop.grilla.FormateoGrilla;
import ar.com.padel.desktop.grilla.GrillaApiException;
import ar.com.padel.desktop.grilla.GrillaApiHttp;
import ar.com.padel.desktop.grilla.GrillaViewModel;
import ar.com.padel.desktop.grilla.modelo.CanchaGrilla;
import ar.com.padel.desktop.grilla.modelo.GrillaResponse;
import ar.com.padel.desktop.grilla.modelo.RangoFechas;
import ar.com.padel.desktop.grilla.modelo.TurnoGrilla;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Pantalla 2 (grilla) en escritorio: matriz canchas × horarios (DISENO.md §7). Todas las reglas
 * de negocio viven en {@link GrillaViewModel}; esta vista solo pinta y traduce clics.
 */
public class GrillaVista extends BorderPane {

	private final GrillaViewModel viewModel;
	private final Runnable onVolver;
	private final Runnable onAlternarTema;

	private final Label tituloComplejo = new Label();
	private final Label subtituloComplejo = new Label();
	private final Label etiquetaFecha = new Label();
	private final Label cargandoIndicador = new Label("Cargando…");
	private final Label textoError = new Label();
	private final Button botonReintentar = new Button("Reintentar");
	private final HBox bloqueError = new HBox(12);
	private final Label textoVacio = new Label();
	private final TiraDiasVista tiraDias;
	private final GridPane matriz = new GridPane();
	private final Button botonReservar = new Button();
	private final VBox pantallaInexistente = construirPantallaInexistente();

	/** Selección local de la matriz: no vive en el ViewModel (paridad con la web, sección 6). */
	private TurnoGrilla turnoResaltado;

	public GrillaVista(String slug, String apiBaseUrl, Runnable onVolver, Runnable onAlternarTema) {
		this.onVolver = onVolver;
		this.onAlternarTema = onAlternarTema;
		this.viewModel = new GrillaViewModel(
				slug,
				new GrillaApiHttp(apiBaseUrl),
				Executors.newVirtualThreadPerTaskExecutor(),
				Platform::runLater,
				this::abrirDialogoProximamente);
		this.tiraDias = new TiraDiasVista(dia -> viewModel.seleccionarFecha(dia.fecha().toString()));

		getStyleClass().add("root");
		setPadding(new Insets(16));
		setTop(construirBarraSuperior());
		setCenter(construirCentro());

		viewModel.estadoProperty().addListener((observable, anterior, nuevo) -> repintar());
		repintar();
	}

	private HBox construirBarraSuperior() {
		tituloComplejo.getStyleClass().add("titulo-complejo");
		subtituloComplejo.getStyleClass().add("subtitulo-complejo");
		VBox encabezadoTexto = new VBox(2, tituloComplejo, subtituloComplejo);

		Button botonVolver = new Button("‹ Complejos");
		botonVolver.getStyleClass().add("boton-secundario");
		botonVolver.setOnAction(evento -> onVolver.run());

		Button botonAnterior = new Button("‹");
		Button botonSiguiente = new Button("›");
		botonAnterior.getStyleClass().add("boton-icono");
		botonSiguiente.getStyleClass().add("boton-icono");
		botonAnterior.setOnAction(evento -> moverFecha(-1));
		botonSiguiente.setOnAction(evento -> moverFecha(1));
		etiquetaFecha.getStyleClass().add("pill-fecha-etiqueta");
		HBox pillFecha = new HBox(8, botonAnterior, etiquetaFecha, botonSiguiente);
		pillFecha.setAlignment(Pos.CENTER);
		pillFecha.getStyleClass().add("pill-fecha");

		Button botonTema = new Button("Tema");
		botonTema.getStyleClass().add("boton-secundario");
		botonTema.setOnAction(evento -> onAlternarTema.run());

		HBox barra = new HBox(16, encabezadoTexto, espaciador(), pillFecha, espaciador(), botonVolver, botonTema);
		barra.setAlignment(Pos.CENTER_LEFT);
		barra.getStyleClass().add("barra-superior");
		return barra;
	}

	private ScrollPane construirCentro() {
		cargandoIndicador.getStyleClass().add("texto-secundario");

		textoError.getStyleClass().add("texto-error");
		botonReintentar.getStyleClass().add("boton-secundario");
		botonReintentar.setOnAction(evento -> viewModel.recargar());
		bloqueError.getChildren().addAll(textoError, botonReintentar);
		bloqueError.setAlignment(Pos.CENTER_LEFT);
		bloqueError.setVisible(false);
		bloqueError.setManaged(false);

		textoVacio.getStyleClass().add("texto-secundario");
		textoVacio.setVisible(false);
		textoVacio.setManaged(false);

		matriz.getStyleClass().add("matriz");
		matriz.setHgap(6);
		matriz.setVgap(6);

		botonReservar.getStyleClass().add("boton-primario");
		botonReservar.setVisible(false);
		botonReservar.setManaged(false);
		botonReservar.setOnAction(evento -> {
			if (turnoResaltado != null) {
				viewModel.elegirTurno(turnoResaltado.id());
			}
		});
		HBox filaBotonReservar = new HBox(botonReservar);
		filaBotonReservar.setAlignment(Pos.CENTER_RIGHT);

		VBox contenido = new VBox(12, cargandoIndicador, bloqueError, tiraDias, textoVacio, matriz, filaBotonReservar);
		contenido.setPadding(new Insets(16, 0, 0, 0));

		VBox raiz = new VBox(contenido, pantallaInexistente);
		ScrollPane scroll = new ScrollPane(raiz);
		scroll.setFitToWidth(true);
		return scroll;
	}

	private VBox construirPantallaInexistente() {
		Label mensaje = new Label("No encontramos ese complejo");
		mensaje.getStyleClass().add("titulo-complejo");
		Button volver = new Button("Volver a inicio");
		volver.getStyleClass().add("boton-secundario");
		volver.setOnAction(evento -> onVolver.run());
		VBox pantalla = new VBox(16, mensaje, volver);
		pantalla.setAlignment(Pos.CENTER);
		pantalla.setPadding(new Insets(48));
		pantalla.setVisible(false);
		pantalla.setManaged(false);
		return pantalla;
	}

	private Region espaciador() {
		Region region = new Region();
		HBox.setHgrow(region, Priority.ALWAYS);
		return region;
	}

	private void moverFecha(int delta) {
		EstadoGrilla estado = viewModel.getEstado();
		if (estado.fecha() == null) {
			return;
		}
		LocalDate nueva = LocalDate.parse(estado.fecha()).plusDays(delta);
		GrillaResponse grilla = estado.grilla();
		if (grilla != null) {
			RangoFechas rango = grilla.rango();
			if (nueva.isBefore(rango.minima()) || nueva.isAfter(rango.maxima())) {
				return;
			}
		}
		viewModel.seleccionarFecha(nueva.toString());
	}

	private void repintar() {
		EstadoGrilla estado = viewModel.getEstado();
		DerivadosGrilla derivados = viewModel.getDerivados();
		GrillaResponse grilla = estado.grilla();

		boolean inexistente = estado.error() != null && estado.error().tipo() == GrillaApiException.Tipo.INEXISTENTE;
		mostrar(pantallaInexistente, inexistente);
		if (inexistente) {
			return;
		}

		cargandoIndicador.setVisible(estado.cargando());
		cargandoIndicador.setManaged(estado.cargando());

		boolean hayError = estado.error() != null;
		mostrar(bloqueError, hayError);
		if (hayError) {
			ErrorGrilla error = estado.error();
			textoError.setText(error.mensaje());
			botonReintentar.setVisible(error.tipo() == GrillaApiException.Tipo.RED);
			botonReintentar.setManaged(error.tipo() == GrillaApiException.Tipo.RED);
		}

		tiraDias.actualizar(derivados.dias());

		if (grilla != null) {
			tituloComplejo.setText(grilla.complejo().nombre());
			subtituloComplejo.setText(grilla.complejo().zona() + " · " + grilla.canchas().size() + " canchas");
			etiquetaFecha.setText(etiquetaFechaActual(estado, derivados));
		}

		boolean vacio = grilla != null && !hayError && !derivados.hayTurnos();
		mostrar(textoVacio, vacio);
		if (vacio) {
			textoVacio.setText(derivados.mensajeVacio());
		}

		boolean mostrarMatriz = grilla != null && !hayError && derivados.hayTurnos();
		mostrar(matriz, mostrarMatriz);
		if (mostrarMatriz) {
			reconstruirMatriz(derivados);
		}

		actualizarBotonReservar();
	}

	private static void mostrar(javafx.scene.Node nodo, boolean visible) {
		nodo.setVisible(visible);
		nodo.setManaged(visible);
	}

	private String etiquetaFechaActual(EstadoGrilla estado, DerivadosGrilla derivados) {
		return derivados.dias().stream()
				.filter(dia -> dia.fecha().toString().equals(estado.fecha()))
				.findFirst()
				.map(dia -> dia.etiquetaDia().equals("Hoy") || dia.etiquetaDia().equals("Mañana")
						? dia.etiquetaDia()
						: dia.fecha().toString())
				.orElse(estado.fecha() == null ? "" : estado.fecha());
	}

	private void reconstruirMatriz(DerivadosGrilla derivados) {
		matriz.getChildren().clear();

		List<CanchaGrilla> canchas = derivados.canchas();
		List<String> horas = derivados.turnosVisibles().stream()
				.map(TurnoGrilla::horaInicio)
				.distinct()
				.sorted()
				.toList();

		for (int columna = 0; columna < canchas.size(); columna++) {
			CanchaGrilla cancha = canchas.get(columna);
			Label encabezado = new Label(cancha.nombre() + (cancha.techada() ? " 🏠" : ""));
			encabezado.getStyleClass().add("encabezado-cancha");
			matriz.add(encabezado, columna + 1, 0);
		}

		Map<String, TurnoGrilla> porClave = new HashMap<>();
		for (TurnoGrilla turno : derivados.turnosVisibles()) {
			porClave.put(turno.horaInicio() + "|" + turno.canchaId(), turno);
		}

		for (int fila = 0; fila < horas.size(); fila++) {
			String hora = horas.get(fila);
			Label etiquetaHora = new Label(hora);
			etiquetaHora.getStyleClass().add("hora-matriz");
			matriz.add(etiquetaHora, 0, fila + 1);
			for (int columna = 0; columna < canchas.size(); columna++) {
				Long canchaId = canchas.get(columna).id();
				TurnoGrilla turno = porClave.get(hora + "|" + canchaId);
				if (turno != null) {
					boolean seleccionada = turno.equals(turnoResaltado);
					matriz.add(new TurnoCeldaVista(turno, seleccionada, this::alClicCelda), columna + 1, fila + 1);
				}
			}
		}
	}

	/** Toggle de selección local (regla 6 aplicada en la vista: solo LIBRE se puede marcar). */
	private void alClicCelda(TurnoGrilla turno) {
		if (!viewModel.puedeElegir(turno)) {
			return;
		}
		turnoResaltado = turno.equals(turnoResaltado) ? null : turno;
		repintar();
	}

	private void actualizarBotonReservar() {
		if (turnoResaltado == null) {
			botonReservar.setVisible(false);
			botonReservar.setManaged(false);
			return;
		}
		CanchaGrilla cancha = buscarCancha(turnoResaltado.canchaId());
		String nombreCancha = cancha != null ? cancha.nombre() : "Cancha";
		botonReservar.setText("Reservar " + nombreCancha + " · " + turnoResaltado.horaInicio() + " · "
				+ FormateoGrilla.formatearPrecio(turnoResaltado.precio()));
		botonReservar.setVisible(true);
		botonReservar.setManaged(true);
	}

	/** Conserva la selección: cerrar el diálogo no toca {@code turnoResaltado}. */
	private void abrirDialogoProximamente(TurnoGrilla turno) {
		CanchaGrilla cancha = buscarCancha(turno.canchaId());
		String nombreCancha = cancha != null ? cancha.nombre() : "Cancha";
		String rango = FormateoGrilla.formatearRangoHorario(turno.horaInicio(), turno.horaFin(), turno.cruzaMedianoche());
		String precio = FormateoGrilla.formatearPrecio(turno.precio());
		DialogoProximamente.mostrar(
				getScene() != null ? getScene().getWindow() : null, nombreCancha, turno.inicio().toLocalDate(), rango,
				precio);
	}

	private CanchaGrilla buscarCancha(Long canchaId) {
		GrillaResponse grilla = viewModel.getEstado().grilla();
		if (grilla == null) {
			return null;
		}
		return grilla.canchas().stream().filter(c -> c.id().equals(canchaId)).findFirst().orElse(null);
	}
}
