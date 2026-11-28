package personagem;
import modelo.Criatura;
import modelo.Inventario;

public class Ladino extends Personagem {

	public Ladino(String nome, int vidaMaxima, int vida, int ataque, int defesa, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
	}

	public Ladino(String nome) {
		super(nome, 45, 45, 4, 1);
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
