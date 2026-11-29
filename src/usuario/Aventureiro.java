package usuario;

import excecao.ArgumentoInvalidoException;
import persistencia.ArquivoUsuarios;

public class Aventureiro extends Usuario {
	private int pontuacaMaxima;
	private int partidasJogadas;

	public Aventureiro(int id, String login, String senha, int pontuacaMaxima, int partidasJogadas) {
		super(id, login, senha);
		if (pontuacaMaxima < 0 || partidasJogadas < 0) {
			throw new ArgumentoInvalidoException("Pontuação e partidas jogadas não podem ser negativas.");
		}
		this.pontuacaMaxima = pontuacaMaxima;
		this.partidasJogadas = partidasJogadas;
	}

	public Aventureiro(String login, String senha) {
		super(login, senha);
		this.pontuacaMaxima = 0;
		this.partidasJogadas = 0;
	}

	public static Aventureiro registrarAventureiro(ArquivoUsuarios arquivoUsuarios, String login, String senha) {
		Aventureiro aventureiro = new Aventureiro(login, senha);
		arquivoUsuarios.adicionar(aventureiro);
		return aventureiro;
	}

	public void atualizarEstatisticas(int pontuacao) {
		if (pontuacao < 0) {
			throw new ArgumentoInvalidoException("A pontuação não pode ser negativa.");
		}
		partidasJogadas = Math.incrementExact(partidasJogadas);
		pontuacaMaxima = Math.max(pontuacaMaxima, pontuacao);
	}

	public int getPontuacaMaxima() {
		return pontuacaMaxima;
	}

	public int getPartidasJogadas() {
		return partidasJogadas;
	}

	@Override
	public Perfil getPerfil() {
		return Perfil.AVENTUREIRO;
	}
}
