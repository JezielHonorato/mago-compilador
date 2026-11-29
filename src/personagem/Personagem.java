package personagem;

import excecao.ArgumentoInvalidoException;
import excecao.GuildaException;
import excecao.ItemNaoEncontradoException;
import item.Arma;
import item.Armadura;
import item.Item;
import item.TipoArma;
import modelo.Criatura;
import modelo.Inventario;

public abstract class Personagem extends Criatura {

	private int nivel;
	private int experiencia;
	private int ouro;
	private int energia;
	private int energiaMaxima;
	private Inventario inventario;
	private Arma armaEquipada;
	private Armadura armaduraEquipada;

	public Personagem(String nome, int vidaMaxima, int vida, int ataque, int defesa, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa);
		this.nivel = 1;
		this.experiencia = 0;
		this.ouro = 0;
		this.energiaMaxima = 10;
		this.energia = this.energiaMaxima;
		this.inventario = (inventario != null) ? inventario : new Inventario();
	}

	public Personagem(String nome, int vidaMaxima, int vida, int ataque, int defesa) {
		this(nome, vidaMaxima, vida, ataque, defesa, new Inventario());
	}

	public static Personagem criar(TipoPersonagem classe, String nome) {
		return switch (classe) {
			case GUERREIRO -> new Guerreiro(nome);
			case MAGO -> new Mago(nome);
			case LADINO -> new Ladino(nome);
		};
	}

	@Override
	public int calcularDefesa() {
		int bonus = (armaduraEquipada != null) ? armaduraEquipada.getDefesa() : 0;
		return this.getDefesa() + bonus;
	}

	public abstract void aoIniciarTurno();
	public abstract boolean aceitaArma(TipoArma tipoArma);

	public int atacar(Criatura alvo) {
		if (alvo == null || !alvo.estaVivo()) {
			throw new ArgumentoInvalidoException("O alvo deve ser uma criatura viva.");
		}
		return alvo.receberAtaque(this.calcularAtaque());
	}

	public abstract String nomeHabilidadeEspecial();

	public abstract String descricaoHabilidadeEspecial();

	public abstract int usarHabilidadeEspecial(Criatura alvo);

	public abstract String statusPoder();

	public abstract void reiniciarPoder();

	public String acharItem(Item item) {
		try {
			String resultado = this.inventario.adicionarItem(item);
			return "Você encontrou [" + item.getRaridade() + "] " + item.getNome() + "! " + resultado;
		} catch (ArgumentoInvalidoException e) {
			return e.getMessage();
		}
	}

	public String usarItem(Item item) {
		try {
			if (item == null || !inventario.contem(item)) {
				throw new ItemNaoEncontradoException("Item não encontrado no inventário.");
			}
			return item.usar(this);
		} catch (GuildaException e) {
			return e.getMessage();
		}
	}

	public boolean equipar(Arma arma) {
		if (arma == null || !aceitaArma(arma.getTipoArma()) || this.nivel < arma.getNivelRequerido()) {
			return false;
		}
		this.armaEquipada = arma;
		return true;
	}

	public boolean equipar(Armadura armadura) {
		if (armadura == null || this.nivel < armadura.getNivelRequerido()) {
			return false;
		}
		this.armaduraEquipada = armadura;
		return true;
	}

	public boolean consumirEnergia(int custo) {
		if (custo < 0) {
			throw new ArgumentoInvalidoException("O custo de energia não pode ser negativo.");
		}
		if (custo > this.energia) {
			return false;
		}
		this.energia -= custo;
		return true;
	}

	public void recuperarEnergia(int quantidade) {
		if (quantidade < 0) {
			throw new ArgumentoInvalidoException("A recuperação de energia não pode ser negativa.");
		}
		this.energia += Math.min(quantidade, this.energiaMaxima - this.energia);
	}

	public void ganharExperiencia(int xp) {
		if (xp < 0) {
			throw new ArgumentoInvalidoException("A experiência não pode ser negativa.");
		}
		long experienciaTotal = (long) this.experiencia + xp;
		while (experienciaTotal >= (long) this.nivel * 100) {
			experienciaTotal -= (long) this.nivel * 100;
			this.nivel = Math.incrementExact(this.nivel);
			this.aumentarAtributos(10, 2, 1);
			aoSubirNivel();
			this.setVida(this.getVidaMaxima());
			this.energiaMaxima = Math.incrementExact(this.energiaMaxima);
			this.energia = this.energiaMaxima;
		}
		this.experiencia = Math.toIntExact(experienciaTotal);
	}

	public void aoSubirNivel() {}

	public void adicionarOuro(int quantidade) {
		if (quantidade < 0) {
			throw new ArgumentoInvalidoException("A quantidade de ouro não pode ser negativa.");
		}
		if (quantidade > Integer.MAX_VALUE - this.ouro) {
			throw new ArgumentoInvalidoException("A quantidade de ouro excede o limite suportado.");
		}
		this.ouro += quantidade;
	}

	public boolean gastarOuro(int quantidade) {
		if (quantidade < 0) {
			throw new ArgumentoInvalidoException("A quantidade de ouro não pode ser negativa.");
		}
		if (quantidade > this.ouro) {
			return false;
		}
		this.ouro -= quantidade;
		return true;
	}

	public int getNivel() {
		return nivel;
	}

	public int getExperiencia() {
		return experiencia;
	}

	public int getExperienciaNecessariaProximoNivel() {
		return Math.multiplyExact(nivel, 100);
	}

	public int getOuro() {
		return ouro;
	}

	public int getEnergia() {
		return energia;
	}

	public int getEnergiaMaxima() {
		return energiaMaxima;
	}

	public void setEnergia(int energia) {
		if (energia < 0 || energia > energiaMaxima) {
			throw new ArgumentoInvalidoException("Energia fora dos limites permitidos.");
		}
		this.energia = energia;
	}

	public void setEnergiaMaxima(int energiaMaxima) {
		if (energiaMaxima < 1) {
			throw new ArgumentoInvalidoException("A energia máxima deve ser maior que zero.");
		}
		this.energiaMaxima = energiaMaxima;
		this.energia = Math.min(this.energia, energiaMaxima);
	}

	public Inventario getInventario() {
		return inventario;
	}

	public Arma getArmaEquipada() {
		return armaEquipada;
	}

	public Armadura getArmaduraEquipada() {
		return armaduraEquipada;
	}
}
