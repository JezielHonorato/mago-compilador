package modelo;

import excecao.ArgumentoInvalidoException;

public abstract class Entidade {
	private int id;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		if (id < 0) {
			throw new ArgumentoInvalidoException("O identificador não pode ser negativo.");
		}
		this.id = id;
	}
}
