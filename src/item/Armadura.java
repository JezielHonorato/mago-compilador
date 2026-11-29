package item;

import excecao.EquipamentoInvalidoException;
import excecao.ArgumentoInvalidoException;
import personagem.Personagem;

public class Armadura extends Item {
	private final int defesa;
	private final int nivelRequerido;

	public Armadura(String nome, int valor, Raridade raridade, int defesa, int nivelRequerido) {
		super(nome, valor, raridade);
		if (defesa < 0 || nivelRequerido < 1) {
			throw new ArgumentoInvalidoException("Defesa e nível requerido da armadura devem ser válidos.");
		}
		if (defesa > getRaridade().getPoderMaximo()) {
			this.defesa = getRaridade().getPoderMaximo();
		} else {
			this.defesa = defesa;
		}
		this.nivelRequerido = nivelRequerido;
	}

	public Armadura(String nome, int valor, int defesa, int nivelRequerido) {
		this(nome, valor, Raridade.determinarPorPoder(defesa), defesa, nivelRequerido);
	}

	public int getDefesa() {
		return defesa;
	}

	public int getNivelRequerido() {
		return nivelRequerido;
	}

	@Override
	public String usar(Personagem personagem) {
		if (personagem == null) {
			throw new ArgumentoInvalidoException("O personagem não pode ser nulo.");
		}
		if (!personagem.equipar(this)) {
			throw new EquipamentoInvalidoException("Nível insuficiente para vestir " + getNome()
					+ " (requer nível " + nivelRequerido + ").");
		}
		return "Você vestiu " + this.getNome() + " [" + getRaridade() + "].";
	}

	@Override
	public String descricao() {
		return getNome() + " [" + getRaridade() + "] (" + getTipo() + "), " + defesa + " (Defesa), "
				+ nivelRequerido + " (Nível Necessário), " + getValor() + " (Valor em Ouro).";
	}
}
