package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import personagem.Personagem;
import usuario.Aventureiro;

public class Partida {
	private final Aventureiro jogador;
	private final Personagem personagem;
	private final LocalDateTime inicio = LocalDateTime.now();
	private final List<Sala> salasDisponiveis = new ArrayList<>();
	private Sala salaAtual;
	private int andar = 1;
	private int ouro = 0;

	public Partida(Aventureiro jogador, Personagem personagem) {
		this.jogador = jogador;
		this.personagem = personagem;
	}

	public void avancarAndar() {
		andar++;
	}

	public void definirSalas(List<Sala> salas) {
		salasDisponiveis.clear();
		salasDisponiveis.addAll(salas);
	}

	public Aventureiro getJogador() {
		return jogador;
	}

	public Personagem getPersonagem() {
		return personagem;
	}

	public int getAndar() {
		return andar;
	}

	public List<Sala> getSalasDisponiveis() {
		return salasDisponiveis;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public int getOuro() {
		return ouro;
	}

	public void setOuro(int ouro) {
		this.ouro = ouro;
	}

	public Sala getSalaAtual() {
		return salaAtual;
	}

	public void setSalaAtual(Sala salaAtual) {
		this.salaAtual = salaAtual;
	}

	public void prepararAndar() {
		List<Sala> salas = new ArrayList<>();

		List<TipoSala> candidatas = new ArrayList<>(List.of(TipoSala.COMBATE, TipoSala.COMBATE, TipoSala.LOJA,
				TipoSala.DESCANSO, TipoSala.TESOURO, TipoSala.MISTERIOSA, TipoSala.CHEFE));
		Collections.shuffle(candidatas);

		for (TipoSala tipo : candidatas) {
			salas.add(new Sala(tipo));
		}

		this.definirSalas(salas);
	}

	private String descansar() {
		int cura = this.personagem.curar(personagem.getVidaMaxima() * 40 / 100);
		String msg = "Você descansa junto à fogueira e recupera " + cura + " de vida ( HP atual: "
				+ personagem.getVida() + "/" + personagem.getVidaMaxima() + ").";
		// Add chance de ter armaldilha, seria legal, um dia faco;
		this.concluirSala();
		return msg;
	}

	private void concluirSala() {
		this.salasDisponiveis.remove(this.getSalaAtual());
		this.setSalaAtual(null);
	}
}
