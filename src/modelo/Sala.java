package modelo;


public class Sala {
	private final TipoSala tipo;

	public Sala(TipoSala tipo) {
		this.tipo = tipo;
	}

	public TipoSala getTipo() {
		return tipo;
	}
}
