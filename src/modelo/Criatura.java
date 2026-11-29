package modelo;

import excecao.ArgumentoInvalidoException;
import excecao.EstadoIlegalException;

public abstract class Criatura extends Entidade {
	private final String nome;
	private int vidaMaxima;
	private int vida;
	private int ataque;
	private int defesa;

	public Criatura(String nome, int vidaMaxima, int vida, int ataque, int defesa) {
		if (nome == null || nome.isBlank() || nome.contains("|")) {
			throw new ArgumentoInvalidoException("O nome da criatura é obrigatório e não pode conter '|'.");
		}
		if (vidaMaxima < 10 || vida < 0 || vida > vidaMaxima || ataque < 1 || defesa < 0) {
			throw new ArgumentoInvalidoException("Atributos inválidos para a criatura.");
		}
		this.nome = nome.trim();
		this.vidaMaxima = vidaMaxima;
		this.vida = vida;
		this.ataque = ataque;
		this.defesa = defesa;
	}

	public boolean estaVivo() {
		return vida > 0;
	}

	public String getNome() {
		return nome;
	}

	public int getVidaMaxima() {
		return vidaMaxima;
	}

	public int getVida() {
		return vida;
	}

	public int getAtaque() {
		return ataque;
	}

	public int getDefesa() {
		return defesa;
	}

	public void setVidaMaxima(int vidaMaxima) {
		if (vidaMaxima < 10) {
			throw new ArgumentoInvalidoException("A vida máxima deve ser de pelo menos 10.");
		}
		this.vidaMaxima = vidaMaxima;
		this.vida = Math.min(this.vida, vidaMaxima);
	}

	public void setDefesa(int defesa) {
		if (defesa < 0) {
			throw new ArgumentoInvalidoException("A defesa não pode ser negativa.");
		}
		this.defesa = defesa;
	}

	public void setAtaque(int ataque) {
		if (ataque < 1) {
			throw new ArgumentoInvalidoException("O ataque deve ser maior que zero.");
		}
		this.ataque = ataque;
	}

	public void setVida(int vida) {
		if (vida < 0 || vida > vidaMaxima) {
			throw new ArgumentoInvalidoException("A vida deve estar entre zero e a vida máxima.");
		}
		this.vida = vida;
	}

	public abstract int calcularAtaque();

	public abstract int calcularDefesa();

	public final int receberAtaque(int poder, double penetracao) {
		if (!estaVivo()) {
			throw new EstadoIlegalException("Uma criatura derrotada não pode receber novos ataques.");
		}
		if (poder < 0 || !Double.isFinite(penetracao) || penetracao < 0 || penetracao > 1) {
			throw new ArgumentoInvalidoException("Poder ou penetração de ataque inválidos.");
		}
		int def = (int) Math.round(calcularDefesa() * (1.0 - penetracao));
		int dano = Math.max(1, poder - def);
		dano = absorverDano(dano);
		vida = Math.max(0, vida - dano);
		aoReceberDano();
		return dano;
	}

	public int receberAtaque(int poder) {
		return receberAtaque(poder, 0.0);
	}

	public int curar(int quantidade) {
		if (quantidade < 0) {
			throw new ArgumentoInvalidoException("A cura não pode ser negativa.");
		}
		int antes = vida;
		vida += Math.min(quantidade, vidaMaxima - vida);
		return vida - antes;
	}

	public int sofrerDanoAmbiental(int quantidade) {
		if (quantidade < 0) {
			throw new ArgumentoInvalidoException("O dano ambiental não pode ser negativo.");
		}
		if (vida == 0) {
			return 0;
		}
		int perda = Math.min(quantidade, vida - 1);
		vida -= perda;

		return perda;
	}

	protected int absorverDano(int dano) {
		return dano;
	}

	protected void aoReceberDano() {
	}

	protected void aumentarAtributos(int vida, int atk, int def) {
		if (vida < 0 || atk < 0 || def < 0) {
			throw new ArgumentoInvalidoException("Atributos ganhos não podem ser negativos.");
		}
		int novaVidaMaxima = Math.addExact(vidaMaxima, vida);
		int novoAtaque = Math.addExact(ataque, atk);
		int novaDefesa = Math.addExact(defesa, def);
		vidaMaxima = novaVidaMaxima;
		ataque = novoAtaque;
		defesa = novaDefesa;
	}
}
