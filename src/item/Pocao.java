package item;

import excecao.ArgumentoInvalidoException;
import personagem.Personagem;

public class Pocao extends Item {
	private final int cura;

	public Pocao(String nome, int valor, Raridade raridade, int cura) {
		super(nome, valor, raridade);
		if (cura < 1) {
			throw new ArgumentoInvalidoException("A cura da poção deve ser maior que zero.");
		}
		if (cura > getRaridade().getPoderMaximo()) {
			this.cura = getRaridade().getPoderMaximo();
		} else {
			this.cura = cura;
		}
	}

	public Pocao(String nome, int valor, int cura) {
		this(nome, valor, Raridade.determinarPorPoder(cura), cura);
	}

	public int getCura() {
		return cura;
	}

	@Override
	public String usar(Personagem personagem) {
		if (personagem == null) {
			throw new ArgumentoInvalidoException("O personagem não pode ser nulo.");
		}
		if (personagem.getVida() >= personagem.getVidaMaxima()) {
			return "Sua vida já está cheia! " + getNome() + " não foi consumida.";
		}

		int curou = personagem.curar(this.getCura());
		personagem.getInventario().removerItem(this);
		return "Você bebeu " + getNome() + " [" + getRaridade() + "] e recuperou " + curou + " pontos de vida.";
	}

	@Override
	public String descricao() {
		return getNome() + " [" + getRaridade() + "] (" + getTipo() + "), " + cura + " (Pontos de Cura), "
				+ getValor() + " (Valor em Ouro).";
	}
}
