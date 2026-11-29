package item;

import excecao.EquipamentoInvalidoException;
import excecao.ArgumentoInvalidoException;
import personagem.Personagem;

public class Arma extends Item {
	private final int dano;
	private final int nivelRequerido;
	private final TipoArma tipoArma;

	public Arma(String nome, int valor, Raridade raridade, TipoArma tipoArma, int dano, int nivelRequerido) {
		super(nome, valor, raridade);
		if (tipoArma == null || dano < 1 || nivelRequerido < 1) {
			throw new ArgumentoInvalidoException("Tipo, dano e nível requerido da arma devem ser válidos.");
		}
		this.tipoArma = tipoArma;
		if (dano > getRaridade().getPoderMaximo()) {
			this.dano = getRaridade().getPoderMaximo();
		} else {
			this.dano = dano;
		}
		this.nivelRequerido = nivelRequerido;
	}

	public Arma(String nome, int valor, TipoArma tipoArma, int dano, int nivelRequerido) {
		this(nome, valor, Raridade.determinarPorPoder(dano), tipoArma, dano, nivelRequerido);
	}

	public int getDano() {
		return dano;
	}

	public int getNivelRequerido() {
		return nivelRequerido;
	}

	public TipoArma getTipoArma() {
		return tipoArma;
	}

	@Override
	public String usar(Personagem personagem) {
		if (personagem == null) {
			throw new ArgumentoInvalidoException("O personagem não pode ser nulo.");
		}
		if (!personagem.equipar(this)) {
			throw new EquipamentoInvalidoException("Classe incompatível ou nível insuficiente para equipar "
					+ getNome() + " (requer nível " + nivelRequerido + ").");
		}
		return "Você empunhou " + getNome() + " [" + getRaridade() + "].";
	}

	@Override
	public String descricao() {
		return getNome() + " [" + getRaridade() + "] (" + tipoArma + "), " + dano + " (Dano), "
				+ nivelRequerido + " (Nível Necessário), " + getValor() + " (Valor em Ouro).";
	}
}
