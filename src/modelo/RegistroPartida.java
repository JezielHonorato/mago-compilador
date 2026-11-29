package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import excecao.ArgumentoInvalidoException;
import personagem.Personagem;
import usuario.Aventureiro;

public class RegistroPartida extends Entidade {
	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final int aventureiroId;
	private final String aventureiroLogin;
	private final String nomePersonagem;
	private final String classePersonagem;
	private final int nivel;
	private final int andarAlcancado;
	private final int vidaFinal;
	private final int vidaMaxima;
	private final int ataque;
	private final int defesa;
	private final int quantidadeItens;
	private final int ouro;
	private final int pontuacao;
	private final String resultado;
	private final String dataHoraInicio;
	private final String dataHoraFim;

	public RegistroPartida(int id, int aventureiroId, String aventureiroLogin, String nomePersonagem,
			String classePersonagem, int nivel, int andarAlcancado, int vidaFinal, int vidaMaxima,
			int ataque, int defesa, int quantidadeItens, int ouro, int pontuacao, String resultado,
			String dataHoraInicio, String dataHoraFim) {
		if (id > 0) {
			setId(id);
		}
		if (aventureiroLogin == null || aventureiroLogin.isBlank() || nomePersonagem == null || nomePersonagem.isBlank()) {
			throw new ArgumentoInvalidoException("Login do aventureiro e nome do personagem são obrigatórios.");
		}
		this.aventureiroId = aventureiroId;
		this.aventureiroLogin = aventureiroLogin.trim();
		this.nomePersonagem = nomePersonagem.trim();
		this.classePersonagem = classePersonagem != null ? classePersonagem.trim() : "Desconhecida";
		this.nivel = Math.max(1, nivel);
		this.andarAlcancado = Math.max(1, andarAlcancado);
		this.vidaFinal = Math.max(0, vidaFinal);
		this.vidaMaxima = Math.max(1, vidaMaxima);
		this.ataque = Math.max(0, ataque);
		this.defesa = Math.max(0, defesa);
		this.quantidadeItens = Math.max(0, quantidadeItens);
		this.ouro = Math.max(0, ouro);
		this.pontuacao = Math.max(0, pontuacao);
		this.resultado = resultado != null ? resultado.trim() : "Encerrada";
		this.dataHoraInicio = dataHoraInicio != null ? dataHoraInicio : "";
		this.dataHoraFim = dataHoraFim != null ? dataHoraFim : "";
	}

	public static RegistroPartida criarDePartida(Partida partida, String resultado) {
		Aventureiro jogador = partida.getJogador();
		Personagem p = partida.getPersonagem();
		int qtdItens = p.getInventario().getItens().size();
		int pontuacao = calcularPontuacao(partida.getAndar(), p.getNivel(), p.getOuro(), qtdItens);
		String inicio = partida.getInicio().format(FORMATO_DATA);
		String fim = LocalDateTime.now().format(FORMATO_DATA);

		return new RegistroPartida(
				0,
				jogador.getId(),
				jogador.getLogin(),
				p.getNome(),
				p.getClass().getSimpleName(),
				p.getNivel(),
				partida.getAndar(),
				p.getVida(),
				p.getVidaMaxima(),
				p.getAtaque(),
				p.getDefesa(),
				qtdItens,
				p.getOuro(),
				pontuacao,
				resultado,
				inicio,
				fim
		);
	}

	public static int calcularPontuacao(int andar, int nivel, int ouro, int quantidadeItens) {
		return (andar * 100) + (nivel * 50) + ouro + (quantidadeItens * 10);
	}

	public int getAventureiroId() { return aventureiroId; }
	public String getAventureiroLogin() { return aventureiroLogin; }
	public String getNomePersonagem() { return nomePersonagem; }
	public String getClassePersonagem() { return classePersonagem; }
	public int getNivel() { return nivel; }
	public int getAndarAlcancado() { return andarAlcancado; }
	public int getVidaFinal() { return vidaFinal; }
	public int getVidaMaxima() { return vidaMaxima; }
	public int getAtaque() { return ataque; }
	public int getDefesa() { return defesa; }
	public int getQuantidadeItens() { return quantidadeItens; }
	public int getOuro() { return ouro; }
	public int getPontuacao() { return pontuacao; }
	public String getResultado() { return resultado; }
	public String getDataHoraInicio() { return dataHoraInicio; }
	public String getDataHoraFim() { return dataHoraFim; }
}