package personagem;
import excecao.ArgumentoInvalidoException;
import excecao.EstadoIlegalException;
import modelo.Inventario;
import modelo.Criatura;
import item.TipoArma;

public class Guerreiro extends Personagem {
	private static final int furiaMaxima = 5;
	private int furia;

	public Guerreiro(String nome, int vidaMaxima, int vida, int ataque, int defesa, int furia, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
		if (furia < 0 || furia > furiaMaxima) {
			throw new ArgumentoInvalidoException("A fúria deve estar entre zero e o limite máximo.");
		}
		this.furia = furia;
	}

	public Guerreiro(String nome) {
		super(nome, 60, 60, 5, 2);
		this.furia = 0;
	}

	public int getFuria() {return furia;}

	@Override
	public boolean aceitaArma(TipoArma tipoArma) {
		return TipoPersonagem.GUERREIRO.aceitarArma(tipoArma);
	}

	@Override
	public int calcularAtaque() {
		if(getEnergia() < 3){
			throw new EstadoIlegalException("Energia insuficiente para atacar o alvo.");
		}
		setEnergia(getEnergia() - 3);
		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		return this.getAtaque() + bonus;
	}

	@Override
	public void aoSubirNivel(){
		setEnergiaMaxima(getEnergiaMaxima() + 2);
	}

	@Override
	public void aoIniciarTurno() {
		setEnergia(Math.min(getEnergia() + 2, getEnergiaMaxima()));
	}

	@Override
	protected void aoReceberDano() {
		this.furia = Math.min(furia + 1, furiaMaxima);
	}

	@Override
	public String nomeHabilidadeEspecial() {
		return "Ruptura Selvagem";
	}

	@Override
	public String descricaoHabilidadeEspecial() {
		return "Custo(Pontos de Fúria): 3, Causa o Dobro de Dano.";
	}

	@Override
	public int usarHabilidadeEspecial(Criatura alvo) {
		if (alvo == null) {
			throw new ArgumentoInvalidoException("O alvo não pode ser nulo.");
		}
		if(furia < 3){
			throw new EstadoIlegalException("Fúria insuficiente para executar o ataque especial.");
		}
		if(getEnergia() < 3){
			throw new EstadoIlegalException("Energia insuficiente para executar o ataque especial.");
		}

		furia -= 3;
		setEnergia(getEnergia() - 3);

		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		int dano = this.getAtaque() + bonus;

		return alvo.receberAtaque(dano * 2);
	}

	@Override
	public String statusPoder() {
		return "Fúria: " + this.furia + "/" + furiaMaxima + ".";
	}

	@Override
	public void reiniciarPoder() {
		this.furia = 0;
	}
}