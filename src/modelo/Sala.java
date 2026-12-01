package modelo;

import excecao.ArgumentoInvalidoException;

public class Sala {
	private final TipoSala tipo;
	private TipoSala tipoRevelado;

	public Sala(TipoSala tipo) {
		if (tipo == null || tipo == TipoSala.CHEFE) {
			throw new ArgumentoInvalidoException("Uma sala de exploração deve ter um tipo válido diferente de chefe.");
		}
		this.tipo = tipo;
	}

	public TipoSala getTipo() {
		return tipoRevelado == null ? tipo : tipoRevelado;
	}

	public TipoSala revelarTipo() {
		if (tipo == TipoSala.MISTERIOSA && tipoRevelado == null) {
			tipoRevelado = tipo.revelarSala();
		}
		return getTipo();
	}
}
