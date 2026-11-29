package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import personagem.Personagem;
import usuario.Aventureiro;

public class Partida {
	private final Aventureiro jogador;
	private final Personagem personagem;
	private final LocalDateTime inicio = LocalDateTime.now();
	private final List<Sala> salasDisponiveis = new ArrayList<>();
	private int andar = 1;
    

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
}