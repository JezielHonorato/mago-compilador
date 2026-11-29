package personagem;
import excecao.ArgumentoInvalidoException;
import excecao.EstadoIlegalException;
import modelo.Criatura;
import modelo.Inventario;
import item.TipoArma;

import java.util.Random;

public class Ladino extends Personagem {
	private static final int comboMaximo = 5;
	private int combo;
	private final Random dado = new Random();

	public Ladino(String nome, int vidaMaxima, int vida, int ataque, int defesa, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
		this.combo = 0;
	}

	public Ladino(String nome) {
		super(nome, 45, 45, 4, 1);
		this.combo = 0;
	}

	@Override
	public boolean aceitaArma(TipoArma tipoArma) {
		return TipoPersonagem.LADINO.aceitarArma(tipoArma);
	}

	@Override
	public int calcularAtaque(){
		if(getEnergia() < 3){
			throw new EstadoIlegalException("Energia insuficiente para atacar o alvo.");
		}

		boolean critico = dado.nextInt(100) < 25;

		setEnergia(getEnergia() - 3);
		this.combo = Math.min(combo + 1, comboMaximo);

		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		return critico ? (this.getAtaque() + bonus) * 2 : this.getAtaque() + bonus;
	}

	@Override
	public void aoSubirNivel(){
		setEnergiaMaxima(getEnergiaMaxima() + 2);
	}

	@Override
	public void aoIniciarTurno(){
		setEnergia(Math.min(getEnergia() + 2, getEnergiaMaxima()));
	}
 
	@Override 
	public String nomeHabilidadeEspecial(){
		return "Sentença Silenciosa";
	}

	@Override
	public String descricaoHabilidadeEspecial(){
		return "Custo(Pontos de Combo): 2, causa o dobro de dano.";
	}

	@Override
	public int usarHabilidadeEspecial(Criatura alvo){
		if (alvo == null) {
			throw new ArgumentoInvalidoException("O alvo não pode ser nulo.");
		}
		if(this.combo < 2){
			throw new EstadoIlegalException("Nível de Combo insuficiente para utilizar o ataque especial.");
		}
		if(getEnergia() < 3){
			throw new EstadoIlegalException("Energia insuficiente para executar o ataque especial.");
		}

		boolean critico = dado.nextInt(100) < 25;

		this.combo -= 2;
		setEnergia(getEnergia() - 3);

		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		int dano = critico ? (this.getAtaque() + bonus) * 2 : this.getAtaque() + bonus;


		return alvo.receberAtaque(dano * 2);
	}

	@Override
	public String statusPoder(){
		return "Nível do Combo: " + this.combo + "/" + comboMaximo + ".";
	}

	@Override
	public void reiniciarPoder(){
		this.combo = 0;
	}
}
