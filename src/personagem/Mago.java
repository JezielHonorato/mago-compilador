package personagem;

import modelo.Criatura;
import modelo.Inventario;

public class Mago extends Personagem {

	public Mago(String nome, int vidaMaxima, int vida, int ataque, int defesa, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
	}

	public Mago(String nome) {
		super(nome, 40, 40, 3, 0);
	}

	@Override 
	public String nomeHabilidadeEspecial(){
		return null;
	}

	@Override
	public String descricaoHabilidadeEspecial(){
		return null;
	}

	@Override
	public int usarHabilidadeEspecial(Criatura alvo){
		return 0;
	}

	@Override
	public String statusPoder(){
		return null;
	}

	@Override
	public void reiniciarPoder(){}
}
