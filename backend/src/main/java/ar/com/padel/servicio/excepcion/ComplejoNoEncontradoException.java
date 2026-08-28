package ar.com.padel.servicio.excepcion;

/** No existe un complejo activo con el slug pedido. Se traduce a 404. */
public class ComplejoNoEncontradoException extends RuntimeException {

	private final String slug;

	public ComplejoNoEncontradoException(String slug) {
		super("No existe un complejo con slug '" + slug + "'");
		this.slug = slug;
	}

	public String getSlug() {
		return slug;
	}
}
