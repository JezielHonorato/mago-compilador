package personagem;
import excecao.EstadoIlegalException;
import modelo.Inventario;
import modelo.Criatura;

public class Guerreiro extends Personagem {
	private int furia;
	private static final int furia_max = 5;

	public Guerreiro(String nome, int vidaMaxima, int vida, int ataque, int defesa, int furia, Inventario inventario) {
		super(nome, vidaMaxima, vida, ataque, defesa, inventario);
        this.furia = Math.clamp(furia, 0, furia_max);
	}

	public Guerreiro(String nome) {
		super(nome, 60, 60, 5, 2);
		this.furia = 0;
	}

	public int getFuria() {return furia;}

	@Override
	protected void aoReceberDano() {
		this.furia = Math.min(furia + 1, furia_max);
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
	public int usarHabilidadeEspecial(Criatura criatura) {
		if(furia < 3){
			throw new EstadoIlegalException("Fúria insuficiente para executar o ataque especial.");
		}

		furia -= 3;
		return criatura.receberAtaque(calcularAtaque() * 2);
	}

	@Override
	public String statusPoder() {
		return "Fúria: " + this.furia + "/" + furia_max + ".";
	}

	@Override
	public void reiniciarPoder() {
		this.furia = 0;
	}
}