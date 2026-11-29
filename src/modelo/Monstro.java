package modelo;

public class Monstro extends Criatura {
	private boolean chefe;

	public Monstro(String nome, int vidaMaxima, int vida, int ataque, int defesa) {
		this(nome, vidaMaxima, vida, ataque, defesa, false);
	}

	public Monstro(String nome, int vidaMaxima, int vida, int ataque, int defesa, boolean chefe) {
		super(nome, vidaMaxima, vida, ataque, defesa);
		this.chefe = chefe;
	}

	public Monstro(int id, String nome, int vidaMaxima, int vida, int ataque, int defesa) {
		this(id, nome, vidaMaxima, vida, ataque, defesa, false);
	}

	public Monstro(int id, String nome, int vidaMaxima, int vida, int ataque, int defesa, boolean chefe) {
		super(nome, vidaMaxima, vida, ataque, defesa);
		setId(id);
		this.chefe = chefe;
	}

	public boolean isChefe() {
		return chefe;
	}

	public void setChefe(boolean chefe) {
		this.chefe = chefe;
	}

	@Override
	public int calcularAtaque() {
		return getAtaque();
	}

	@Override
	public int calcularDefesa() {
		return getDefesa();
	}
}