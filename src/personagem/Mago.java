package personagem;

import excecao.ArgumentoInvalidoException;
import excecao.EstadoIlegalException;
import modelo.Criatura;
import modelo.Inventario;
import item.TipoArma;

public class Mago extends Personagem {
	private int manaMaxima;
	private int mana;

	public Mago(String nome, int vidaMaxima, int vida, int ataque, int defesa, int manaMaxima, int mana, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
		if (manaMaxima < 1 || mana < 0 || mana > manaMaxima) {
			throw new ArgumentoInvalidoException("Mana deve estar entre zero e o limite máximo positivo.");
		}
		this.manaMaxima = manaMaxima;
		this.mana = mana;
	}

	public Mago(String nome) {
		super(nome, 40, 40, 3, 0);
		this.manaMaxima = 30;
		this.mana = 30;
	}

	@Override
	public boolean aceitaArma(TipoArma tipoArma) {
		return TipoPersonagem.MAGO.aceitarArma(tipoArma);
	}

	@Override
	public int calcularAtaque(){
		if(this.mana < 5){
			throw new EstadoIlegalException("Mana insuficiente para atacar o alvo.");
		}

		this.mana -= 5;
		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		return this.getAtaque() + bonus;
	}

	@Override
	public void aoSubirNivel(){
		this.manaMaxima += 5;
		this.mana = this.manaMaxima;
	}

	@Override
	public void aoIniciarTurno(){
		this.mana = Math.min(this.mana + 3, this.manaMaxima);
	}

	@Override 
	public String nomeHabilidadeEspecial(){
		return "Colapso Arcano";
	}

	@Override
	public String descricaoHabilidadeEspecial(){
		return "Custo(Pontos de Mana): 10, causa o dobro de dano.";
	}

	@Override
	public int usarHabilidadeEspecial(Criatura alvo){
		if (alvo == null) {
			throw new ArgumentoInvalidoException("O alvo não pode ser nulo.");
		}
		if(this.mana < 10){
			throw new EstadoIlegalException("Mana insuficiente para utilizar o ataque especial.");
		}

		this.mana -= 10;
		int bonus = (getArmaEquipada() != null) ? getArmaEquipada().getDano() : 0;
		int dano = this.getAtaque() + bonus;

		return alvo.receberAtaque((dano * 2) + (getNivel() / 2));
	}

	@Override
	public String statusPoder(){
		return "Mana: " + mana + "/" + manaMaxima;
	}

	@Override
	public void reiniciarPoder(){
		this.mana = this.manaMaxima;
	}
}
